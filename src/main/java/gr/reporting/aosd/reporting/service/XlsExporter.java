package gr.reporting.aosd.reporting.service;

import gr.reporting.aosd.reporting.controller.response.FileDataResponse;
import java.util.List;
import java.util.Map;

public interface XlsExporter {

    FileDataResponse export(
            final byte[] templateFileNameBytes,
            final Map<String, List<Map<String, Object>>> xlsParameters,
            final String fileExtension,
            final boolean shouldMark,
            final String templateName
    );
}
