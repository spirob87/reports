package gr.reporting.aosd.reporting.service;

import gr.reporting.aosd.reporting.controller.request.DocReportCriteria;
import gr.reporting.aosd.reporting.controller.request.SimpleReportCriteria;
import gr.reporting.aosd.reporting.controller.response.FileDataResponse;

public interface DataReportExporter {

    FileDataResponse applyReportType(final long reportId, final SimpleReportCriteria reportCriteria);

    FileDataResponse applyReportType(final long id, final DocReportCriteria reportCriteria);

}
