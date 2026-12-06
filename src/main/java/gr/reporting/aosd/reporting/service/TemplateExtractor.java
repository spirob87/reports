package gr.reporting.aosd.reporting.service;

import java.util.List;
import java.util.Map;

interface TemplateExtractor {

    byte[] prepareTemplate(final byte[] templateFileNameBytes, final Map<String, List<Map<String, Object>>> xlsParameters);

}
