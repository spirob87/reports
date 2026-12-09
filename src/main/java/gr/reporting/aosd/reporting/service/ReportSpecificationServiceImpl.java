package gr.reporting.aosd.reporting.service;

import static gr.reporting.aosd.reporting.entities.OperationType.BETWEEN;
import static gr.reporting.aosd.reporting.entities.OperationType.EQUAL;
import static gr.reporting.aosd.reporting.entities.OperationType.GREATER_THAN;
import static gr.reporting.aosd.reporting.entities.OperationType.GREATER_THAN_EQUAL;
import static gr.reporting.aosd.reporting.entities.OperationType.IN;
import static gr.reporting.aosd.reporting.entities.OperationType.IS;
import static gr.reporting.aosd.reporting.entities.OperationType.IS_NOT;
import static gr.reporting.aosd.reporting.entities.OperationType.LESS_THAN;
import static gr.reporting.aosd.reporting.entities.OperationType.LESS_THAN_EQUAL;
import static gr.reporting.aosd.reporting.entities.OperationType.LIKE_ENDS;
import static gr.reporting.aosd.reporting.entities.OperationType.LIKE_NO_START_NO_END;
import static gr.reporting.aosd.reporting.entities.OperationType.LIKE_STARTS;
import static gr.reporting.aosd.reporting.entities.OperationType.LIKE_STARTS_ENDS;
import static gr.reporting.aosd.reporting.entities.OperationType.NOT_BETWEEN;
import static gr.reporting.aosd.reporting.entities.OperationType.NOT_EQUAL;
import static gr.reporting.aosd.reporting.entities.OperationType.NOT_IN;
import static gr.reporting.aosd.reporting.entities.OperationType.NOT_LIKE_ENDS;
import static gr.reporting.aosd.reporting.entities.OperationType.NOT_LIKE_NO_START_NO_END;
import static gr.reporting.aosd.reporting.entities.OperationType.NOT_LIKE_STARTS;
import static gr.reporting.aosd.reporting.entities.OperationType.NOT_LIKE_STARTS_ENDS;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.INSUFFICIENT_CRITERIA_DEFINED;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.SPECIFIED_OPERATION_TYPE_NOT_PROPER;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.WRONG_CRITERIA_SPECIFIED;
import static java.lang.String.valueOf;
import static java.text.MessageFormat.format;
import static java.util.Arrays.stream;
import static java.util.Optional.ofNullable;
import static java.util.stream.Collectors.joining;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

import gr.reporting.aosd.reporting.controller.request.CriteriaField;
import gr.reporting.aosd.reporting.controller.request.DbCriteria;
import gr.reporting.aosd.reporting.entities.CriteriaFieldDefinition;
import gr.reporting.aosd.reporting.entities.ReportDataDetails;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import gr.reporting.aosd.reporting.repository.CriteriaFieldDefinitionRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reason why we cannot use Criteria Api along with native queries is evident in the below link
 * <p>
 * https://stackoverflow.com/questions/73125702/what-to-do-if-i-need-to-use-in-spring-boot-criteria-builder-or-jpa-specification
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportSpecificationServiceImpl implements ReportSpecificationService {

    private static final String NOT_LIKE_1 = " {0} not like {1} ";
    private static final String LIKE_1 = " {0} like {1} ";
    private final CriteriaFieldDefinitionRepository criteriaFieldDefinitionRepository;

    private static final String DELIMITER = ", ";
    private static final String S_AND_S = " %s and %s ";

    @Transactional
    public String createSpecifications(final List<DbCriteria> dbCriteriaList, final ReportDataDetails reportDataDetails, final String sqlQuery) {

        if (dbCriteriaList == null || dbCriteriaList.isEmpty()) {
            return sqlQuery;
        }

        String sqlQueryUpdated = sqlQuery;
        for (DbCriteria dbCriteria : dbCriteriaList) {

            List<CriteriaFieldDefinition> criteriaFieldDefinitions = criteriaFieldDefinitionRepository.findAllByReportDataDetailsId(reportDataDetails.getId());
            boolean criteriaFound = false;
            for (CriteriaFieldDefinition criteriaFieldDefinition : criteriaFieldDefinitions) {
                dbCriteria = ofNullable(dbCriteria).orElseThrow(() -> new ReportingException(INTERNAL_SERVER_ERROR, WRONG_CRITERIA_SPECIFIED));

                if (dbCriteria.getCriteriaField().getColumnName().equals(criteriaFieldDefinition.getNamedParameter()) &&
                    dbCriteria.getOperationType().equals(criteriaFieldDefinition.getOperationType())
                ) {
                    criteriaFound = true;
                    sqlQueryUpdated = getQueryString(sqlQueryUpdated, dbCriteria, criteriaFieldDefinition);
                    break;
                }
            }
            if (!criteriaFound) {
                log.error(INSUFFICIENT_CRITERIA_DEFINED.getError(dbCriteria.getCriteriaField().dbCallName()));
                throw new ReportingException(INTERNAL_SERVER_ERROR, INSUFFICIENT_CRITERIA_DEFINED, dbCriteria.getCriteriaField().dbCallName());
            }
        }
        return sqlQueryUpdated;
    }

    private String getQueryString(final String sqlQueryUpdated, final DbCriteria dbCriteria, final CriteriaFieldDefinition criteriaFieldDefinition) {
        if (dbCriteria.getCriteriaField().getValue() == null) {
            return String.format(S_AND_S, sqlQueryUpdated, createSpecificationForNullValues(dbCriteria));
        } else if (dbCriteria.getCriteriaField().getValue().getClass().isAssignableFrom(criteriaFieldDefinition.getClassTypeValue().getCls())) {
            return String.format(S_AND_S, sqlQueryUpdated, createSpecificationNotNullCases(dbCriteria));
        } else {
            log.error(SPECIFIED_OPERATION_TYPE_NOT_PROPER.getError(dbCriteria.getOperationType(),
                dbCriteria.getCriteriaField().dbCallName()));
            throw new ReportingException(INTERNAL_SERVER_ERROR,
                SPECIFIED_OPERATION_TYPE_NOT_PROPER, dbCriteria.getOperationType(),
                dbCriteria.getCriteriaField().dbCallName());
        }
    }

    private String createSpecificationNotNullCases(final DbCriteria dbCriteria) {
        if (isDbCriteriaProper(dbCriteria)) {
            log.error(SPECIFIED_OPERATION_TYPE_NOT_PROPER.getError(dbCriteria.getOperationType(),
                    dbCriteria.getCriteriaField().dbCallName()));
            throw new ReportingException(INTERNAL_SERVER_ERROR, SPECIFIED_OPERATION_TYPE_NOT_PROPER,
                    dbCriteria.getOperationType(), dbCriteria.getCriteriaField().dbCallName());
        }

        if (IN.equals(dbCriteria.getOperationType())) {
            return getInSpecification(dbCriteria.getCriteriaField());
        } else if (NOT_IN.equals(dbCriteria.getOperationType())) {
            return getNotInSpecification(dbCriteria.getCriteriaField());
        } else if (BETWEEN.equals(dbCriteria.getOperationType())) {
            return getBetweenSpecification(dbCriteria.getCriteriaField());
        } else if (NOT_BETWEEN.equals(dbCriteria.getOperationType())) {
            return getNotBetweenSpecification(dbCriteria.getCriteriaField());
        } else if (GREATER_THAN.equals(dbCriteria.getOperationType())) {
            return getGreaterThanSpecification(dbCriteria.getCriteriaField());
        } else if (GREATER_THAN_EQUAL.equals(dbCriteria.getOperationType())) {
            return getGreaterThanEqualSpecification(dbCriteria.getCriteriaField());
        } else if (LESS_THAN.equals(dbCriteria.getOperationType())) {
            return getLessThanSpecification(dbCriteria.getCriteriaField());
        } else if (LESS_THAN_EQUAL.equals(dbCriteria.getOperationType())) {
            return getLessThanEqualsSpecification(dbCriteria.getCriteriaField());
        } else if (NOT_EQUAL.equals(dbCriteria.getOperationType())) {
            return getNotEqualsSpecification(dbCriteria.getCriteriaField());
        } else if (EQUAL.equals(dbCriteria.getOperationType())) {
            return getEqualsSpecification(dbCriteria.getCriteriaField());
        } else if (LIKE_STARTS.equals(dbCriteria.getOperationType())) {
            return getLikeStartsWithSpecification(dbCriteria.getCriteriaField());
        } else if (LIKE_ENDS.equals(dbCriteria.getOperationType())) {
            return getLikeEndsWithSpecification(dbCriteria.getCriteriaField());
        } else if (LIKE_NO_START_NO_END.equals(dbCriteria.getOperationType())) {
            return getLikeNotStartsWithAndNotEndsWithSpecification(dbCriteria.getCriteriaField());
        } else if (LIKE_STARTS_ENDS.equals(dbCriteria.getOperationType())) {
            return getLikeStartsWithAndEndsWithSpecification(dbCriteria.getCriteriaField());
        } else if (NOT_LIKE_STARTS.equals(dbCriteria.getOperationType())) {
            return getNotLikeStartsWithSpecification(dbCriteria.getCriteriaField());
        } else if (NOT_LIKE_ENDS.equals(dbCriteria.getOperationType())) {
            return getNotLikeEndsWithSpecification(dbCriteria.getCriteriaField());
        } else if (NOT_LIKE_NO_START_NO_END.equals(dbCriteria.getOperationType())) {
            return getNotLikeNotStartsWithAndNotEndsWithSpecification(dbCriteria.getCriteriaField());
        } else if (NOT_LIKE_STARTS_ENDS.equals(dbCriteria.getOperationType())) {
            return getNotLikeStartsWithAndEndsWithSpecification(dbCriteria.getCriteriaField());
        } else {
            log.error(SPECIFIED_OPERATION_TYPE_NOT_PROPER.getError(dbCriteria.getOperationType(),
                    dbCriteria.getCriteriaField().dbCallName()));
            throw new ReportingException(INTERNAL_SERVER_ERROR, SPECIFIED_OPERATION_TYPE_NOT_PROPER,
                    dbCriteria.getOperationType(), dbCriteria.getCriteriaField().dbCallName());
        }
    }

    private boolean isDbCriteriaProper(final DbCriteria dbCriteria) {
        return (((IN.equals(dbCriteria.getOperationType()) || NOT_IN.equals(dbCriteria.getOperationType())) &&
                !dbCriteria.getCriteriaField().getValue().getClass().isAssignableFrom(ArrayList.class)) ||
                ((BETWEEN.equals(dbCriteria.getOperationType()) || NOT_BETWEEN.equals(dbCriteria.getOperationType())) &&
                        (!dbCriteria.getCriteriaField().getValue().getClass().isAssignableFrom(ArrayList.class) ||
                                (dbCriteria.getCriteriaField().getValue().getClass().isAssignableFrom(ArrayList.class) &&
                                        (getCriteriaValue(dbCriteria.getCriteriaField())).size() != 2)
                        )) || (IS.equals(dbCriteria.getOperationType()) || IS_NOT.equals(dbCriteria.getOperationType()))
        );
    }

    private String createSpecificationForNullValues(final DbCriteria dbCriteria) {
        if (IS.equals(dbCriteria.getOperationType())) {
            return getIsNullSpecification(dbCriteria.getCriteriaField());
        } else if (IS_NOT.equals(dbCriteria.getOperationType())) {
            return getIsNotNullSpecification(dbCriteria.getCriteriaField());
        } else if (IN.equals(dbCriteria.getOperationType())) {
            return getInSpecification(dbCriteria.getCriteriaField());
        } else if (NOT_IN.equals(dbCriteria.getOperationType())) {
            return getNotInSpecification(dbCriteria.getCriteriaField());
        } else {
            log.error(SPECIFIED_OPERATION_TYPE_NOT_PROPER.getError(dbCriteria.getOperationType(),
                    dbCriteria.getCriteriaField().dbCallName()));
            throw new ReportingException(INTERNAL_SERVER_ERROR, SPECIFIED_OPERATION_TYPE_NOT_PROPER,
                    dbCriteria.getOperationType(), dbCriteria.getCriteriaField().dbCallName());
        }
    }

    private String getIsNullSpecification(final CriteriaField criteriaField) {
        log.info("Initialized is null expression for {}", criteriaField.dbCallName());
        return format(" {0} is null ", criteriaField.dbCallName());
    }

    private String getIsNotNullSpecification(final CriteriaField criteriaField) {
        log.info("Initialized is not null expression for {}", criteriaField.dbCallName());
        return format(" {0} is not null ", criteriaField.dbCallName());
    }

    private String getBetweenSpecification(final CriteriaField criteriaField) {
        ArrayList<Object> list = (getCriteriaValue(criteriaField));
        Object firstValue = list.get(0);
        Object secondValue = list.get(1);

        log.info("Initialized is between expression for {} and values: {}, {}", criteriaField.dbCallName(), firstValue, secondValue);
        return format(" {0} between ''{1}'' and ''{2}'' ", criteriaField.dbCallName(), firstValue, secondValue);
    }

    private String getNotBetweenSpecification(final CriteriaField criteriaField) {
        ArrayList<Object> list = (getCriteriaValue(criteriaField));
        Object firstValue = list.get(0);
        Object secondValue = list.get(1);

        log.info("Initialized is not between expression for {} and values: {}, {}", criteriaField.dbCallName(), firstValue, secondValue);
        return format(" {0} not between ''{1}'' and ''{2}'' ", criteriaField.dbCallName(), firstValue, secondValue);
    }

    private String getInSpecification(final CriteriaField criteriaField) {
        return getInOrNotInSpecification(criteriaField, false);
    }

    private String getNotInSpecification(final CriteriaField criteriaField) {
        return getInOrNotInSpecification(criteriaField, true);
    }

    private String getLikeEndsWithSpecification(final CriteriaField criteriaField) {
        log.info("Initialized like ends with expression for {} like the value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? LIKE_1 : " {0} like ''%{1}'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getLikeStartsWithSpecification(final CriteriaField criteriaField) {
        log.info("Initialized like starts with expression for {} like the value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? LIKE_1 : " {0} like ''{1}%'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getLikeStartsWithAndEndsWithSpecification(final CriteriaField criteriaField) {
        log.info("Initialized like starts with and ends with expression for {} like the value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? LIKE_1 : " {0} like ''%{1}%'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getLikeNotStartsWithAndNotEndsWithSpecification(final CriteriaField criteriaField) {
        log.info("Initialized like without starts and without ends with expression for {} like the value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? LIKE_1 : " {0} like ''{1}'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getNotLikeEndsWithSpecification(final CriteriaField criteriaField) {
        log.info("Initialized not like Ends With expression for {} not like the value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? NOT_LIKE_1 : " {0} not like ''%{1}'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getNotLikeStartsWithSpecification(final CriteriaField criteriaField) {
        log.info("Initialized not like Starts With expression for {} not like the value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? NOT_LIKE_1 : " {0} not like ''{1}%'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getNotLikeStartsWithAndEndsWithSpecification(final CriteriaField criteriaField) {
        log.info("Initialized not like Starts With and Ends With expression for {} not like the value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? NOT_LIKE_1 : " {0} not like ''%{1}%'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getNotLikeNotStartsWithAndNotEndsWithSpecification(final CriteriaField criteriaField) {
        log.info("Initialized not like without Starts With and Without Ends With expression for {} not like the value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? NOT_LIKE_1 : " {0} not like ''{1}'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getEqualsSpecification(final CriteriaField criteriaField) {
        log.info("Initialized equals expression for {} equals the value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? " {0} = {1} " : " {0} = ''{1}'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getNotEqualsSpecification(final CriteriaField criteriaField) {
        log.info("Initialized not equals expression for {} not equals the value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? " {0} <> {1} " : " {0} <> ''{1}'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getGreaterThanSpecification(final CriteriaField criteriaField) {
        log.info("Initialized greater than expression for {} > value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? " {0} > {1} " : " {0} > ''{1}'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getGreaterThanEqualSpecification(final CriteriaField criteriaField) {
        log.info("Initialized greater than equals expression for {} >= value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? " {0} >= {1} " : " {0} >= ''{1}'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getLessThanSpecification(final CriteriaField criteriaField) {
        log.info("Initialized less than expression for {} < value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? " {0} < {1} " : " {0} < ''{1}'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private String getLessThanEqualsSpecification(final CriteriaField criteriaField) {
        log.info("Initialized less than equals expression for {} <= value: {}", criteriaField.dbCallName(), criteriaField.getValue());
        return format(isNotStringOrIsAllNull(criteriaField) ? " {0} <= {1} " : " {0} <= ''{1}'' ", criteriaField.dbCallName(), criteriaField.getValue());
    }

    private boolean isNotStringOrIsAllNull(final CriteriaField criteriaField) {
        boolean isNotStringOrIsAllNull = false;
        if (criteriaField.getValue() != null && !criteriaField.getValue().getClass().isAssignableFrom(String.class)) {
            isNotStringOrIsAllNull = true;
        }
        return isNotStringOrIsAllNull;
    }

    private String getInOrNotInSpecification(final CriteriaField criteriaField, final boolean isNot) {
        ArrayList<Object> list = getCriteriaValue(criteriaField);
        Object[] objects = new Object[list.size()];
        objects = list.toArray(objects);
        boolean finalIsNotStringOrIsAllNull = isNotStringOrIsAllNull(list);
        String stringArrayValue = stream(objects).map(value -> format(finalIsNotStringOrIsAllNull ? "{0}" : "''{0}''", valueOf(value))).collect(joining(DELIMITER));

        log.info("Initialized{} in expression for {} with values: {}", isNot ? " not" : "", criteriaField.dbCallName(), stringArrayValue);
        return format(" {0}{1} in ({2}) ", criteriaField.dbCallName(), isNot ? " not" : "", stringArrayValue);
    }

    private ArrayList<Object> getCriteriaValue(final CriteriaField criteriaField) {
        //TODO rethink
        if (criteriaField.getValue() instanceof List<?>) {
            return new ArrayList<>((List<?>) criteriaField.getValue());
        }
        throw new IllegalArgumentException("IN criteria value must be a list");
    }

    private boolean isNotStringOrIsAllNull(final ArrayList<Object> list) {
        boolean isNotStringOrIsAllNull = false;
        if (list.stream().allMatch(Objects::isNull) || list.stream().anyMatch(o -> o != null && !o.getClass().isAssignableFrom(String.class))) {
            isNotStringOrIsAllNull = true;
        }
        return isNotStringOrIsAllNull;
    }

}