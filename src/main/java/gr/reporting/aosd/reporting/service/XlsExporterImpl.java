package gr.reporting.aosd.reporting.service;

import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.EXCEL_PROBLEM_EXPORT;
import static gr.reporting.aosd.reporting.utils.FileUtils.writeFile;
import static java.lang.String.format;
import static java.util.Optional.ofNullable;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

import gr.reporting.aosd.reporting.controller.response.FileDataResponse;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jxls.common.Context;
import org.jxls.util.JxlsHelper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class XlsExporterImpl implements XlsExporter {

    private static final String TILDA = "`";
    private static final String HEADER = "_header";
    private static final String DATA = "_data";

    private final TemplateExtractor templateExtractor;
    private final OwnCloudUploader ownCloudUploader;
    private final JxlsHelper jxlsHelper;

    /**
     * The exported {@link byte[] byte array} report
     *
     * @param templateFileNameBytes the {@link byte[] byte array} of the template file
     * @param xlsParameters         the map of the parameters from the xlsparameter to the {@link
     *                              List list} of all the {@link Map rows} returned from the
     *                              database. Each row represents the map of rows from the {@link
     *                              String column name} to the {@link Object value of the column}
     * @return the file represented as {@link byte[] byte array}
     */
    public FileDataResponse export(
            final byte[] templateFileNameBytes,
            final Map<String, List<Map<String, Object>>> xlsParameters,
            final String fileExtension,
            final boolean shouldUpload,
            final String templateName
    ) {
        try (
                InputStream is = new ByteArrayInputStream(
                        templateExtractor.prepareTemplate(templateFileNameBytes, xlsParameters));
                ByteArrayOutputStream os = new ByteArrayOutputStream()
        ) {
            Context context = new Context();
            xlsParameters.forEach((reportParameter, reportParameterValue) -> {
                String[] reportParameterParts = reportParameter.split(TILDA);
                ofNullable(reportParameterValue).filter(maps -> !maps.isEmpty())
                        .ifPresentOrElse(maps -> {
                            List<String> headerNames = new ArrayList<>(
                                    maps.get(0).keySet());
                            context.putVar(format("%s%s", reportParameterParts[0], HEADER),
                                    headerNames);
                            context.putVar(format("%s%s", reportParameterParts[0], DATA),
                                    createGridData(headerNames, maps));
                        }, () -> {
                            context.putVar(format("%s%s", reportParameterParts[0], HEADER), null);
                            context.putVar(format("%s%s", reportParameterParts[0], DATA), null);
                        });
            });

            jxlsHelper.setEvaluateFormulas(true).processTemplate(is, os, context);
            Path tempFile = writeFile(fileExtension, os);

            if (shouldUpload) {
                ownCloudUploader.uploadFileToOwnCloud(tempFile.toAbsolutePath().toString());
            }

            return FileDataResponse.builder()
                    .fileName(tempFile.getFileName().toString())
                    .absolutePath(tempFile.toAbsolutePath().toString())
                    .blobData(os.toByteArray())
                    .build();
        } catch (IOException ioException) {
            log.error(EXCEL_PROBLEM_EXPORT.getError(), ioException);
            throw new ReportingException(INTERNAL_SERVER_ERROR, EXCEL_PROBLEM_EXPORT, ioException);
        }
    }

    private List<List<Object>> createGridData(final List<String> headers,
            final List<Map<String, Object>> rows) {
        List<List<Object>> data = new ArrayList<>();
        rows.forEach(row -> {
            List<Object> dataRow = new ArrayList<>();
            headers.forEach(header -> dataRow.add(row.get(header)));
            data.add(dataRow);
        });
        return data;
    }
}
