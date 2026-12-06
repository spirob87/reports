package gr.reporting.aosd.reporting.service;

import gr.reporting.aosd.reporting.controller.request.DbInput;
import gr.reporting.aosd.reporting.controller.request.SimpleReportCriteria;
import gr.reporting.aosd.reporting.entities.DocumentReportType;
import gr.reporting.aosd.reporting.entities.ReportDataDetails;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface DataGenerator {

    DocumentReportType getDocumentReportType(long id);

    List<Map<String, Object>> getData(final long reportId, final SimpleReportCriteria reportCriteria);

    List<Map<String, Object>> queryWithData(
            final long reportTypeId,
            final ReportDataDetails reportDataDetails,
            final DbInput dbNamedParameterValues);

    Map<String, List<Map<String, Object>>> queryWithData(
            final long id,
            final Set<String> reportParameterNames,
            final Map<String, DbInput> namedParameterValues);
}
