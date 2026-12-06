package gr.reporting.aosd.reporting.service;

import gr.reporting.aosd.reporting.controller.request.DocumentReportTypeRequest;
import gr.reporting.aosd.reporting.controller.request.SimpleReportTypeRequest;
import gr.reporting.aosd.reporting.controller.response.DocumentReportTypeResponse;
import gr.reporting.aosd.reporting.controller.response.SimpleReportTypeResponse;
import gr.reporting.aosd.reporting.entities.DocumentReportType;
import java.util.List;

public interface ReportTypeService {

    List<SimpleReportTypeResponse> findSimpleReportDataDetails();

    List<DocumentReportType> findReportTypeByName(final String name);

    List<DocumentReportTypeResponse> findDocumentReportTypes();

    DocumentReportTypeRequest createOrUpdateReportType(final DocumentReportTypeRequest reportType);

    SimpleReportTypeRequest createOrUpdateReportType(final SimpleReportTypeRequest reportType);

    void deleteReportType(final long id, final boolean isDocument);
}
