package gr.reporting.aosd.reporting.service;

import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.EXCEL_ERROR_HEADER;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.EXCEPTION_READING_WRITING_FILE;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.INDEX_QUERY_RESULT_COLUMN_OUT_OF_BOUNDS;
import static java.io.File.createTempFile;
import static java.lang.String.format;
import static java.lang.String.valueOf;
import static java.nio.file.Files.readAllBytes;
import static java.time.Instant.ofEpochMilli;
import static java.time.ZoneId.systemDefault;
import static java.util.UUID.randomUUID;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

import gr.reporting.aosd.reporting.controller.response.FileDataResponse;
import gr.reporting.aosd.reporting.error.handling.ErrorMessage;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.dhatim.fastexcel.Workbook;
import org.dhatim.fastexcel.Worksheet;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcelReportServiceImpl implements ExcelReportService {

    private static final String YYYY_MM_DD = "yyyy-MM-dd";
    private static final String YYYY_MM_DD_H_MM_SS = "yyyy-MM-dd H:mm:ss";

    @Override
    public FileDataResponse writeReport(final long reportTypeId, final List<Map<String, Object>> reportResult) {
        log.info("Writing Report...");

        FileDataResponse tempFile = null;
        if (!reportResult.isEmpty()) {
            tempFile = createExcelFile(reportTypeId, reportResult);
        }

        return tempFile;
    }

    private FileDataResponse createExcelFile(final long reportTypeId, final List<Map<String, Object>> reportResult) {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            Workbook wb = new Workbook(os, "MyApplication", "1.0");
            Worksheet ws = wb.newWorksheet("Data");
            List<String> reportHeaders = new ArrayList<>(reportResult.get(0).keySet());
            writeHeaders(ws, reportHeaders);
            for (int row = 0; row < reportResult.size(); row++) {
                Map<String, Object> reportDataRow = reportResult.get(row);
                if (row == 0 && reportDataRow.size() != reportHeaders.size()) {
                    throw new ReportingException(INTERNAL_SERVER_ERROR, EXCEL_ERROR_HEADER);
                }
                int column = 0;
                for (Map.Entry<String, Object> entry : reportDataRow.entrySet()) {
                    if (column == reportDataRow.keySet().size()) {
                        log.error(INDEX_QUERY_RESULT_COLUMN_OUT_OF_BOUNDS
                                .getError(row, reportTypeId, column));
                        throw new ReportingException(INTERNAL_SERVER_ERROR,
                                INDEX_QUERY_RESULT_COLUMN_OUT_OF_BOUNDS);
                    }
                    writeValue(ws, entry.getValue(), row + 1, column);
                    column++;
                }
            }
            wb.finish();

            File tempFile = createTempFile(randomUUID().toString().replace('-', '_'),
                    format("%d.xlsx", new Date().toInstant().toEpochMilli()), null);

            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(os.toByteArray());
            }

            return FileDataResponse.builder()
                    .fileName(tempFile.getName())
                    .absolutePath(tempFile.getAbsolutePath())
                    .blobData(readAllBytes(tempFile.toPath()))
                    .build();
        } catch (IOException e) {
            log.error(EXCEPTION_READING_WRITING_FILE.getError(), e);
            throw new ReportingException(INTERNAL_SERVER_ERROR, EXCEPTION_READING_WRITING_FILE, e);
        }
    }

    private void writeHeaders(final Worksheet ws, final List<String> reportHeaders) {
        for (int headerColumn = 0; headerColumn < reportHeaders.size(); headerColumn++) {
            ws.value(0, headerColumn, reportHeaders.get(headerColumn));
        }
    }

    private void writeValue(final Worksheet ws, final Object value, final int row,
            final int column) {
        if (value == null) {
            ws.value(row, column, Strings.EMPTY);
        } else if (value instanceof String || value instanceof Character) {
            ws.value(row, column, valueOf(value));
        } else if (value instanceof Boolean) {
            ws.value(row, column, (Boolean) value);
        } else if (value instanceof Number) {
            ws.value(row, column, (Number) value);
        } else if (value instanceof Date) {
            ws.value(row, column, ofEpochMilli(((Date) value).getTime())
                    .atZone(systemDefault())
                    .toLocalDate());
            ws.style(row, column).format(YYYY_MM_DD_H_MM_SS).set();
        } else if (value instanceof LocalDate) {
            ws.value(row, column, (LocalDate) value);
            ws.style(row, column).format(YYYY_MM_DD).set();
        } else if (value instanceof LocalDateTime) {
            ws.value(row, column, (LocalDateTime) value);
            ws.style(row, column).format(YYYY_MM_DD_H_MM_SS).set();
        } else {
            throw new ReportingException(INTERNAL_SERVER_ERROR,
                    ErrorMessage.EXCEL_DATA_TYPE_NOT_SUPPORTED, value.getClass());
        }
    }
}

