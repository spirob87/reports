package gr.reporting.aosd.reporting.controller;

import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.ERROR_CONVERTING_FILE_SIZE_RESPONSE_LONG_TO_INT;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.EXCEPTION_READING_WRITING_FILE;
import static java.lang.String.format;
import static org.springframework.http.HttpHeaders.CONTENT_DISPOSITION;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_OCTET_STREAM_VALUE;

import gr.reporting.aosd.reporting.controller.request.DocReportCriteria;
import gr.reporting.aosd.reporting.controller.request.SimpleReportCriteria;
import gr.reporting.aosd.reporting.controller.response.FileDataResponse;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import gr.reporting.aosd.reporting.service.DataReportExporter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(value = "/reports", produces = APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "reportGeneratorController", description = "Report Generator controller")
public class ReportGeneratorController {

    private static final String APPLICATION_VND_MS_EXCEL = "application/vnd.ms-excel";
    private static final String ATTACHMENT_FILENAME_S = "attachment; filename=%s";
    private final DataReportExporter dataReportExporter;

    /**
     * Retrieves specific report metadata and its content.
     */
    @PostMapping(path = "/simple/id/{id}", produces = { APPLICATION_OCTET_STREAM_VALUE, APPLICATION_JSON_VALUE })
    public void downloadSimpleReport(
            @PathVariable final long id,
            @RequestBody @Valid final SimpleReportCriteria reportCriteria,
            final HttpServletResponse response) {
        log.info("Download Report with data : {} ", reportCriteria);
        configureResponse(dataReportExporter.applyReportType(id, reportCriteria), response);
    }

    /**
     * Retrieves specific report metadata and its file content to be properly downloaded.
     */
    @PostMapping(path = "/template/{id}", produces = APPLICATION_OCTET_STREAM_VALUE)
    public void downloadDocReport(
            @PathVariable final long id,
            @RequestBody @Valid final DocReportCriteria reportCriteria,
            final HttpServletResponse response) {
        log.info("Download Report with data : {} ", reportCriteria);
        configureResponse(dataReportExporter.applyReportType(id, reportCriteria), response);
    }

    private void configureResponse(final FileDataResponse fileDataResponse, final HttpServletResponse response) {
        byte[] blobData = fileDataResponse.getBlobData();
        if (blobData == null) {
            blobData = new byte[0];
        }
        ByteArrayResource byteArrayResource = new ByteArrayResource(blobData) {
            @Override
            public String getFilename() {
                return fileDataResponse.getFileName();
            }
        };
        response.addHeader(CONTENT_DISPOSITION, format(ATTACHMENT_FILENAME_S, byteArrayResource.getFilename()));
        long fileSize = -1;
        try {
            fileSize = byteArrayResource.contentLength();
            response.setContentLength((int) fileSize);
        } catch (ArithmeticException | IllegalArgumentException exception) {
            log.error(ERROR_CONVERTING_FILE_SIZE_RESPONSE_LONG_TO_INT.getError(fileSize), exception);
            throw new ReportingException(INTERNAL_SERVER_ERROR, ERROR_CONVERTING_FILE_SIZE_RESPONSE_LONG_TO_INT, exception, fileSize);
        }
        response.setContentType(APPLICATION_VND_MS_EXCEL);
        try {
            response.getOutputStream().write(byteArrayResource.getByteArray());
        } catch (IOException ioException) {
            log.error(EXCEPTION_READING_WRITING_FILE.getError(), ioException);
            throw new ReportingException(INTERNAL_SERVER_ERROR, EXCEPTION_READING_WRITING_FILE, ioException);
        }
    }

}
