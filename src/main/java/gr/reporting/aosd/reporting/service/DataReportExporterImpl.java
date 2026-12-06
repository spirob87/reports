package gr.reporting.aosd.reporting.service;

import gr.reporting.aosd.reporting.controller.request.DocReportCriteria;
import gr.reporting.aosd.reporting.controller.request.SimpleReportCriteria;
import gr.reporting.aosd.reporting.controller.response.FileDataResponse;
import gr.reporting.aosd.reporting.entities.DocumentReportType;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static gr.reporting.aosd.reporting.entities.ReportExtension.EXCEL;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.ERROR_WHILE_DETERMINING_FILE_TYPE;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.UNKNOWN_REPORT_TYPE_TEMPLATE;
import static java.lang.String.format;
import static java.nio.file.Files.probeContentType;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toSet;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

@Service
@Slf4j
@RequiredArgsConstructor
public class DataReportExporterImpl implements DataReportExporter {

    private static final String TILDA = "`";
    private static final String[] EXCEL_TYPES = new String[] { "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel" };
    private static final String PDF_TYPE = "";

    private final DataGenerator dataGenerator;
    private final ExcelReportService excelReportService;
    private final PdfGenerator pdfGenerator;
    private final XlsExporter xlsExporter;
    private final OwnCloudUploader ownCloudUploader;

    @Override
    public FileDataResponse applyReportType(final long reportId, final SimpleReportCriteria reportCriteria) {
        log.info("Querying for report with criteria: {}", reportCriteria);
        final List<Map<String, Object>> resultData = dataGenerator.getData(reportId, reportCriteria);

        FileDataResponse tempFile = EXCEL.equals(reportCriteria.getReportExtension()) ?
                excelReportService.writeReport(reportId, resultData) : pdfGenerator.generatePDF(
                reportCriteria.getFontSize(),
                reportCriteria.isRotate(),
                reportCriteria.getPaperSheetType(),
                resultData
        );

        if (reportCriteria.isCanWriteReport()) {
            ownCloudUploader.uploadFileToOwnCloud(tempFile.getAbsolutePath());
        }
        return tempFile;
    }

    @Override
    public FileDataResponse applyReportType(final long id, final DocReportCriteria reportCriteria) {
        log.info("Querying for report with criteria: {}", reportCriteria);

        final DocumentReportType documentReportType = dataGenerator.getDocumentReportType(id);

        Set<String> reportParameters = documentReportType.getReportParameters().stream()
                .map(reportParametersItem -> format("%s%s%s", reportParametersItem.getParameter(), TILDA, reportParametersItem.getGrid()))
                .collect(toSet());

        final Map<String, List<Map<String, Object>>> resultData =
                dataGenerator.queryWithData(documentReportType.getId(), reportParameters,
                        reportCriteria.getDbParameterInputs());

        String fileType = identifyFileTypeUsingFilesProbeContentType(documentReportType.getTemplateName());
        String fileExtension;
        if (asList(EXCEL_TYPES).contains(fileType)) {
            fileExtension = getExtension(documentReportType.getTemplateName());
            return xlsExporter.export(
                    documentReportType.getData(),
                    resultData,
                    fileExtension,
                    reportCriteria.isCanWriteReport(),
                    documentReportType.getTemplateName()
            );
        } else if (PDF_TYPE.equals(fileType)) {
            //todo
            return null;
        } else {
            log.error(UNKNOWN_REPORT_TYPE_TEMPLATE.getError(fileType));
            throw new ReportingException(INTERNAL_SERVER_ERROR, UNKNOWN_REPORT_TYPE_TEMPLATE, fileType);
        }
    }

    private String identifyFileTypeUsingFilesProbeContentType(final String fileName) {
        try {
            final File file = new File(fileName);
            return probeContentType(file.toPath());
        } catch (IOException ioException) {
            log.error(ERROR_WHILE_DETERMINING_FILE_TYPE.getError(fileName), ioException);
            throw new ReportingException(INTERNAL_SERVER_ERROR, ERROR_WHILE_DETERMINING_FILE_TYPE,
                    ioException, fileName);
        }
    }

    private String getExtension(final String filename) {
        if (filename == null) {
            return null;
        } else {
            int index = indexOfExtension(filename);
            return index == -1 ? "" : filename.substring(index + 1);
        }
    }

    private int indexOfExtension(final String filename) {
        if (filename == null) {
            return -1;
        } else {
            int extensionPos = filename.lastIndexOf(46);
            int lastSeparator = indexOfLastSeparator(filename);
            return lastSeparator > extensionPos ? -1 : extensionPos;
        }
    }

    private int indexOfLastSeparator(final String filename) {
        if (filename == null) {
            return -1;
        } else {
            int lastUnixPos = filename.lastIndexOf(47);
            int lastWindowsPos = filename.lastIndexOf(92);
            return Math.max(lastUnixPos, lastWindowsPos);
        }
    }
}
