package gr.reporting.aosd.reporting.service;

import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.*;
import static java.util.Optional.ofNullable;
import static java.util.stream.Collectors.toList;
import static org.hibernate.transform.AliasToEntityMapResultTransformer.INSTANCE;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

import gr.reporting.aosd.reporting.controller.request.DbInput;
import gr.reporting.aosd.reporting.controller.request.DbNamedParameterValue;
import gr.reporting.aosd.reporting.controller.request.SimpleReportCriteria;
import gr.reporting.aosd.reporting.entities.DocumentReportType;
import gr.reporting.aosd.reporting.entities.InputType;
import gr.reporting.aosd.reporting.entities.ReportDataDetails;
import gr.reporting.aosd.reporting.entities.SimpleReportType;
import gr.reporting.aosd.reporting.error.handling.ErrorMessage;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import gr.reporting.aosd.reporting.repository.DocumentReportTypeRepository;
import gr.reporting.aosd.reporting.repository.InputTypeRepository;
import gr.reporting.aosd.reporting.repository.ReportDataDetailsRepository;
import gr.reporting.aosd.reporting.repository.SimpleReportTypeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class DataGeneratorImpl implements DataGenerator {

    private static final String TILDA = "`";

    private final ReportDataDetailsRepository reportDataDetailsRepository;
    private final DocumentReportTypeRepository documentReportTypeRepository;
    private final SimpleReportTypeRepository simpleReportTypeRepository;
    private final InputTypeRepository inputTypeRepository;
    private final ReportSpecificationService reportSpecificationService;
    @PersistenceContext
    private EntityManager entityManager;

    public DataGeneratorImpl(
            final ReportSpecificationService reportSpecificationService,
            final ReportDataDetailsRepository reportDataDetailsRepository,
            final DocumentReportTypeRepository documentReportTypeRepository,
            final SimpleReportTypeRepository simpleReportTypeRepository,
            final InputTypeRepository inputTypeRepository
    ) {
        this.reportSpecificationService = reportSpecificationService;
        this.documentReportTypeRepository = documentReportTypeRepository;
        this.reportDataDetailsRepository = reportDataDetailsRepository;
        this.simpleReportTypeRepository = simpleReportTypeRepository;
        this.inputTypeRepository = inputTypeRepository;
    }

    @Transactional
    public DocumentReportType getDocumentReportType(long id) {
        return documentReportTypeRepository
                .findById(id)
                .orElseThrow(() -> new ReportingException(INTERNAL_SERVER_ERROR, NON_EXISTENT_REPORT_TYPE, id));
    }

    @Override
    @Transactional
    public List<Map<String, Object>> getData(final long reportId, final SimpleReportCriteria reportCriteria) {
        SimpleReportType simpleReportType = simpleReportTypeRepository
                .findByReportId(reportId)
                .orElseThrow(() -> new ReportingException(INTERNAL_SERVER_ERROR, NON_EXISTENT_REPORT_TYPE, reportId));

        if (!simpleReportType.getReportExtension().equals(reportCriteria.getReportExtension())) {
            log.error(EXTENSION_REPORT_ERROR.getError());
            throw new ReportingException(INTERNAL_SERVER_ERROR, EXTENSION_REPORT_ERROR);
        }

        return queryWithData(
                simpleReportType.getId(),
                simpleReportType.getReportDataDetails(),
                reportCriteria.getDbInput()
        );
    }

    @Override
    public List<Map<String, Object>> queryWithData(
            final long reportTypeId,
            final ReportDataDetails reportDataDetails,
            final DbInput dbInput) {
        log.info("Getting data for report type with template name: {}", reportTypeId);

        validateNamedParameters(reportDataDetails.getId(), dbInput);

        String specifications = reportSpecificationService.createSpecifications(
                dbInput.getDbCriteria(),
                reportDataDetails,
                reportDataDetails.getSql()
        );

        Query query = entityManager.createNativeQuery(specifications);

        query = getQuery(reportDataDetails, dbInput.getDbNamedParameterValues(), query);
        org.hibernate.query.Query hibernateQuery = query.unwrap(org.hibernate.query.Query.class);
        hibernateQuery.setTupleTransformer(INSTANCE);
        try {
            List<?> results = hibernateQuery.getResultList();
            return results.stream()
                    .map(result -> {
                        Map<?, ?> resultMap = (Map<?, ?>) result;
                        Map<String, Object> typedResultMap = new HashMap<>();
                        resultMap.forEach((key, value) -> typedResultMap.put((String) key, value));
                        return typedResultMap;
                    })
                    .collect(toList());
        } catch (Exception exception) {
            log.error(ERROR_RUNNING_SQL_QUERY.getError(exception.getMessage()), exception);
            throw new ReportingException(INTERNAL_SERVER_ERROR, ERROR_RUNNING_SQL_QUERY, exception, exception.getMessage());
        }
    }

    @Override
    public Map<String, List<Map<String, Object>>> queryWithData(
            final long id,
            final Set<String> reportParameterNames,
            final Map<String, DbInput> namedParameterValues
    ) {
        log.info("Getting data for document report type with id: {}", id);
        Map<String, List<Map<String, Object>>> reportResultData = new HashMap<>();
        for (String reportParameterName : reportParameterNames) {
            String [] reportParameterNameParts = reportParameterName.split(TILDA);
            Optional<ReportDataDetails> reportDataDetailsOptional = reportDataDetailsRepository
                .findByIdAndParameter(id, reportParameterNameParts[0]);
            if (reportDataDetailsOptional.isPresent()) {
                ReportDataDetails reportDataDetailsItem = reportDataDetailsOptional.get();
                DbInput dbInput = namedParameterValues.get(reportParameterNameParts[0]);
                Query query = entityManager.createNativeQuery(
                        reportSpecificationService.createSpecifications(
                                dbInput != null ? dbInput.getDbCriteria() : null,
                                reportDataDetailsItem,
                                reportDataDetailsItem.getSql()
                        )
                );

                String reportParameterNameString = ofNullable(reportParameterNameParts[0]).orElseThrow(
                        () -> new ReportingException(INTERNAL_SERVER_ERROR,
                                REPORT_INPUT_PARAMETER_SHOULD_CONTAIN_VALUE, id));

                if (!namedParameterValues.containsKey(reportParameterNameString)) {
                    log.error(
                            INSUFFICIENT_REPORT_INPUT_PARAMETERS.getError(reportParameterNameString));
                    throw new ReportingException(INTERNAL_SERVER_ERROR,
                            INSUFFICIENT_REPORT_INPUT_PARAMETERS, reportParameterNameString);
                }

                query = getQuery(reportDataDetailsItem, dbInput != null ? dbInput.getDbNamedParameterValues() : null, query);
                query.unwrap(org.hibernate.query.Query.class).setTupleTransformer(INSTANCE);

                try {
                    org.hibernate.query.Query hibernateQuery = query.unwrap(org.hibernate.query.Query.class);
                    List<?> results = hibernateQuery.getResultList();
                    List<Map<String, Object>> typedResults = results.stream()
                            .map(result -> {
                                Map<?, ?> resultMap = (Map<?, ?>) result;
                                Map<String, Object> typedResultMap = new HashMap<>();
                                resultMap.forEach((key, value) -> typedResultMap.put((String) key, value));
                                return typedResultMap;
                            })
                            .collect(toList());
                    reportResultData.put(reportParameterName, typedResults);
                } catch (Exception exception) {
                    log.error(ERROR_RUNNING_SQL_QUERY.getError(exception.getMessage()), exception);
                    throw new ReportingException(INTERNAL_SERVER_ERROR, ERROR_RUNNING_SQL_QUERY, exception, exception.getMessage());
                }
            } else {
                reportResultData.put(reportParameterName, null);
            }
        }
        return reportResultData;
    }

    private void validateNamedParameters(final long reportDataDetailsId, final DbInput dbInput) {
        List<InputType> inputTypeList = inputTypeRepository.findAllByReportDataDetailsId(reportDataDetailsId);

        if (dbInput.getDbNamedParameterValues() == null && !inputTypeList.isEmpty()) {
            List<String> inputTypeParameters = inputTypeList.stream().map(inputType -> inputType.getNamedParameter()).collect(toList());
            log.error(INPUT_TYPE_PARAMETERS_NOT_DEFINED.getError(inputTypeParameters));
            throw new ReportingException(INTERNAL_SERVER_ERROR, INPUT_TYPE_PARAMETERS_NOT_DEFINED, inputTypeParameters);
        }

        if (dbInput.getDbNamedParameterValues() != null) {
            for (DbNamedParameterValue dbNamedParameterValue : dbInput.getDbNamedParameterValues()) {
                boolean foundNamedParameter = false;
                for (InputType inputType : inputTypeList) {
                    if (
                            inputType.getNamedParameter().equals(dbNamedParameterValue.getNamedParameter()) &&
                                    (
                                            dbNamedParameterValue.getValue() == null ||
                                            (dbNamedParameterValue.getValue() != null && ((Class<?>) inputType.getClassTypeValue().getCls()).isAssignableFrom(dbNamedParameterValue.getValue().getClass()))
                                    )
                    ) {
                        foundNamedParameter = true;
                        break;
                    }
                }
                if (!foundNamedParameter) {
                    log.error(INPUT_TYPE_PARAMETER_NOT_DEFINED.getError(dbNamedParameterValue.getNamedParameter()));
                    throw new ReportingException(INTERNAL_SERVER_ERROR, INPUT_TYPE_PARAMETER_NOT_DEFINED, dbNamedParameterValue.getNamedParameter());
                }
            }
        }
    }

    private Query getQuery(
            final ReportDataDetails reportDataDetails,
            final List<DbNamedParameterValue> dbNamedParameterValues,
            final Query query
    ) {
        Query updatedConfigQuery = query;
        if (dbNamedParameterValues != null && !dbNamedParameterValues.isEmpty()) {
            for (DbNamedParameterValue dbNamedParameterValue : dbNamedParameterValues) {
                List<InputType> inputTypeList = inputTypeRepository.findAllByReportDataDetailsId(reportDataDetails.getId());
                InputType inputType = inputTypeList.stream()
                        .filter(inputT -> inputT.getNamedParameter()
                                .equals(dbNamedParameterValue.getNamedParameter())).findFirst()
                        .orElseThrow(
                                () -> new ReportingException(INTERNAL_SERVER_ERROR,
                                        ErrorMessage.THE_PROVIDED_NAMED_PARAMETERS_SHOULD_BE_DEFINED));

                Class clz = inputType.getClassTypeValue().getCls();

                if (dbNamedParameterValue.getValue() != null && !dbNamedParameterValue.getValue()
                        .getClass()
                        .isAssignableFrom(clz)) {
                    log.error(ErrorMessage.DATA_TYPE_PROVIDED_FOR_NAMED_PARAMETER_IS_NOT_CORRECT
                            .getError(dbNamedParameterValue.getNamedParameter()));
                    throw new ReportingException(INTERNAL_SERVER_ERROR,
                            ErrorMessage.DATA_TYPE_PROVIDED_FOR_NAMED_PARAMETER_IS_NOT_CORRECT);
                }

                updatedConfigQuery = updatedConfigQuery
                        .setParameter(dbNamedParameterValue.getNamedParameter(),
                                dbNamedParameterValue.getValue());
            }
        }
        return updatedConfigQuery;
    }

}
