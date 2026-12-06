package gr.reporting.aosd.reporting.service;

import gr.reporting.aosd.reporting.controller.request.DbCriteria;
import gr.reporting.aosd.reporting.entities.ReportDataDetails;
import java.util.List;

public interface ReportSpecificationService {

    String createSpecifications(
            final List<DbCriteria> dbCriteriaList,
            final ReportDataDetails reportDataDetails,
            final String sqlQuery
    );
}
