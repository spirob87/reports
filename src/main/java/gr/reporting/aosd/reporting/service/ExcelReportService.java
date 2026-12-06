package gr.reporting.aosd.reporting.service;

import gr.reporting.aosd.reporting.controller.response.FileDataResponse;
import java.util.List;
import java.util.Map;

/**
 *
 */
public interface ExcelReportService {

    /**
     * Write report.
     *
     * @param reportTypeId the report type id
     * @param reportResult the report request.
     */
    FileDataResponse writeReport(final long reportTypeId, final List<Map<String, Object>> reportResult);

}
