package gr.reporting.aosd.reporting.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import gr.reporting.aosd.reporting.config.ITextPdfConfig.PageStamper;
import gr.reporting.aosd.reporting.controller.response.FileDataResponse;
import gr.reporting.aosd.reporting.entities.PaperSheetType;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import gr.reporting.aosd.reporting.service.on.off.operations.CommandLineAppStartupRunner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.itextpdf.text.BaseColor.*;
import static com.itextpdf.text.Font.NORMAL;
import static com.itextpdf.text.PageSize.*;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.*;
import static gr.reporting.aosd.reporting.utils.FileUtils.getFilePath;
import static java.lang.String.valueOf;
import static java.nio.file.Files.readAllBytes;
import static java.time.Instant.ofEpochMilli;
import static java.time.ZoneId.systemDefault;
import static java.time.format.DateTimeFormatter.ofPattern;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

/**
 * Generates document from Table object
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PdfGeneratorImpl implements PdfGenerator {

    private static final String TTF = "Roboto-Black.ttf";
    private static final String PDF = "pdf";
    private static final String YYYY_MM_DD = "yyyy-MM-dd";
    private static final String YYYY_MM_DD_H_MM_SS = "yyyy-MM-dd H:mm:ss";
    private static final String EMPTY_STRING = "";

    private final CommandLineAppStartupRunner commandLineAppStartupRunner;
    private final PageStamper pageStamper;

    public FileDataResponse generatePDF(final float fontSize, final boolean rotate, final PaperSheetType paperSheetType, final List<Map<String, Object>> data) {
        try {
            Document document = new Document(getPaperSize(rotate, paperSheetType), 10, 10, 25, 25);
            File file = getFilePath(PDF).toFile();

            FileOutputStream fileOutputStream = new FileOutputStream(file);
            PdfWriter.getInstance(document, fileOutputStream).setPageEvent(pageStamper);

            document.open();

            if (data.isEmpty()) {
                log.error(COULD_NOT_PRINT_REPORT_WITHOUT_ANY_PAGE.getError());
                throw new ReportingException(INTERNAL_SERVER_ERROR, COULD_NOT_PRINT_REPORT_WITHOUT_ANY_PAGE);
            }

            List<String> reportHeaders = new ArrayList<>(data.get(0).keySet());

            PdfPTable table = new PdfPTable(reportHeaders.size());
            addTableHeader(fontSize, reportHeaders, table);
            addRows(fontSize, data, table);

            document.add(table);
            document.close();

            return FileDataResponse.builder()
                    .fileName(file.getName())
                    .absolutePath(file.getAbsolutePath())
                    .blobData(readAllBytes(file.toPath()))
                    .build();
        } catch (IOException | DocumentException exception) {
            log.error(EXCEPTION_READING_WRITING_FILE.getError(), exception);
            throw new ReportingException(INTERNAL_SERVER_ERROR, EXCEPTION_READING_WRITING_FILE, exception);
        }
    }

    private Rectangle getPaperSize(final boolean rotate, final PaperSheetType paperSheetType) {
        if (paperSheetType.equals(PaperSheetType.A4)) {
            return rotate ? A4.rotate() : A4;
        } else if (paperSheetType.equals(PaperSheetType.A3)) {
            return rotate ? A3.rotate() : A3;
        } else if (paperSheetType.equals(PaperSheetType.A2)) {
            return rotate ? A2.rotate() : A2;
        } else if (paperSheetType.equals(PaperSheetType.A1)) {
            return rotate ? A1.rotate() : A1;
        } else {
            log.error(IMPROPER_PAPER_SHEET.getError());
            throw new ReportingException(INTERNAL_SERVER_ERROR, IMPROPER_PAPER_SHEET);
        }
    }

    private void addTableHeader(final float fontSize, final List<String> headers, final PdfPTable table) {
        BaseFont bfTimes = commandLineAppStartupRunner.getBaseFont(TTF);
        Font fontH1 = new Font(bfTimes, fontSize + 6, NORMAL);
        for (String columnTitle : headers) {
            PdfPCell header = new PdfPCell();
            header.setBackgroundColor(GRAY);
            header.setBorderWidth(2);
            header.setPhrase(new Phrase(columnTitle, fontH1));
            table.addCell(header);
        }
    }

    private void addRows(final float fontSize, final List<Map<String, Object>> data, final PdfPTable table) {
        BaseFont bfTimes = commandLineAppStartupRunner.getBaseFont(TTF);
        Font fontH1 = new Font(bfTimes, fontSize, NORMAL);
        for (Map<String, Object> entry : data) {
            for (Map.Entry<String, Object> entryItem : entry.entrySet()) {
                Object value = entryItem.getValue();
                table.addCell(getValue(value));
            }
        }

        boolean b = true;
        for(PdfPRow r: table.getRows()) {
            for(PdfPCell c: r.getCells()) {
                c.setBackgroundColor(b ? LIGHT_GRAY : WHITE);
                c.setPhrase(new Phrase(c.getPhrase().getContent(), fontH1));
            }
            b = !b;
        }
    }

   /* todo
       private void addCustomRows(final PdfPTable table) {


        PdfPCell imageCell = new PdfPCell(img);
        table.addCell(imageCell);

        PdfPCell horizontalAlignCell = new PdfPCell(new Phrase("row 2, col 2"));
        horizontalAlignCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(horizontalAlignCell);

        PdfPCell verticalAlignCell = new PdfPCell(new Phrase("row 2, col 3"));
        verticalAlignCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
        table.addCell(verticalAlignCell);
    }*/

    private String getValue(final Object value) {
        if (value == null) {
            return EMPTY_STRING;
        } else if (value instanceof String || value instanceof Character || value instanceof Boolean || value instanceof Number) {
            return valueOf(value);
        } else if (value instanceof Date) {
            LocalDate localDate = ofEpochMilli(((Date) value).getTime())
                    .atZone(systemDefault())
                    .toLocalDate();
            return localDate.format(ofPattern(YYYY_MM_DD));
        } else if (value instanceof LocalDate) {
            LocalDate localDate = (LocalDate) value;
            return localDate.format(ofPattern(YYYY_MM_DD));
        } else if (value instanceof LocalDateTime) {
            LocalDateTime localDate = (LocalDateTime) value;
            return localDate.format(ofPattern(YYYY_MM_DD_H_MM_SS));
        } else {
            throw new ReportingException(INTERNAL_SERVER_ERROR, EXCEL_DATA_TYPE_NOT_SUPPORTED,
                    value.getClass());
        }
    }
}