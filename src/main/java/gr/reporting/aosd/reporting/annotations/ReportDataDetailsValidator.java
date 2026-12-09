package gr.reporting.aosd.reporting.annotations;

import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.REPORT_EACH_SELECT_CLAUSE_SHOULD_BE_ACCOMPANIED_BY_A_FROM_CLAUSE;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.THE_PROVIDED_NAMED_PARAMETERS_SHOULD_BE_DEFINED;
import static java.lang.String.join;
import static java.lang.String.valueOf;
import static java.util.Collections.singletonList;
import static java.util.regex.Pattern.compile;
import static java.util.stream.Collectors.toSet;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

import gr.reporting.aosd.reporting.controller.request.InputTypeRequest;
import gr.reporting.aosd.reporting.controller.request.ReportDataDetailsRequest;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@NoArgsConstructor
public class ReportDataDetailsValidator implements ConstraintValidator<ReportDataDetailsConstraint, ReportDataDetailsRequest> {

    private static final String REGEX_NAMED_PARAMETERS = ":\\w+";
    private static final String SELECT_KEYWORD = "SELECT";
    private static final String FROM = "FROM";
    private static final String DELIMITER = "_";

    @Override
    public boolean isValid(final ReportDataDetailsRequest s, final ConstraintValidatorContext constraintValidatorContext) {
        s.setSql(s.getSql().replaceAll("\\s+"," ").trim());

        List<String> errorMessages = new ArrayList<>(validateReportDataDetails(s));
        errorMessages.addAll(validateSelectClauseExistsAlongWithFromClause(s.getSql()));

        if (!errorMessages.isEmpty()) {
            throw new ReportingException(BAD_REQUEST, errorMessages);
        }

        return true;
    }

    private List<String> validateReportDataDetails(final ReportDataDetailsRequest reportType) {
        List<String> errorMessages = new ArrayList<>();
        Map<String, List<String>> map = findIndicesOfNamedParameters(reportType.getSql());

        Set<String> keys = map.keySet().stream().map(s -> s.replace(":", "")).collect(toSet());
        //TODO rethink
        Set<String> inputNamedParameters = reportType.getNamedParameters().stream()
                .map(InputTypeRequest::getNamedParameter).collect(toSet());

        if (!inputNamedParameters.containsAll(keys) || !keys.containsAll(inputNamedParameters)) {
            Set<String> difference = keys.stream()
                    .filter(e -> !inputNamedParameters.contains(e))
                    .collect(toSet());
            difference.addAll(inputNamedParameters.stream()
                    .filter(e -> !keys.contains(e))
                    .collect(toSet()));
            log.error(THE_PROVIDED_NAMED_PARAMETERS_SHOULD_BE_DEFINED.getError(difference));
            errorMessages.add(THE_PROVIDED_NAMED_PARAMETERS_SHOULD_BE_DEFINED.getError(difference));
        }

        return errorMessages;
    }

    private Map<String, List<String>> findIndicesOfNamedParameters(final String sql) {
        Map<String, List<String>> groupToIndexStartIndexEnd = new LinkedHashMap<>();
        Pattern pattern = compile(REGEX_NAMED_PARAMETERS);
        Matcher matcher = pattern.matcher(sql);
        // Check all occurrences
        while (matcher.find()) {
            String group = matcher.group();
            String indiciesStartEnd = join(DELIMITER, valueOf(matcher.start()),
                    valueOf(matcher.end()));
            if (groupToIndexStartIndexEnd.containsKey(group)) {
                groupToIndexStartIndexEnd.get(group).add(indiciesStartEnd);
            } else {
                groupToIndexStartIndexEnd.put(group, singletonList(indiciesStartEnd));
            }
        }
        return groupToIndexStartIndexEnd;
    }

    /**
     * TODO test also this method separately from initial test for tokenize
     * <p>
     * It provides that in query we never make a subquery only to select a constant (subquery or
     * query without from) In general we never use a subquery or query without a from clause
     *
     * @param query the query containing always a from clause
     * @return the select clasue
     */
    private List<String> validateSelectClauseExistsAlongWithFromClause(final String query) {
        List<String> errorMessages = new ArrayList<>();
        int mainFromIndex = -1;
        int numberOfSelectIndicesBeforeMainFrom;
        int numberOfFromIndicesBeforeAndThisMainFrom;
        TreeSet<Integer> selectIndices = getAllOccurancesOf(query, SELECT_KEYWORD);
        TreeSet<Integer> fromIndices = getAllOccurancesOf(query, FROM);
        // int mainSelectIndex = selectIndices.first();
        for (int mainFromIndexTemp : fromIndices) {
            numberOfSelectIndicesBeforeMainFrom = 0;
            numberOfFromIndicesBeforeAndThisMainFrom = 1;
            for (Integer selectIndex : selectIndices) {
                if (selectIndex >= mainFromIndexTemp) {
                    break;
                }
                numberOfSelectIndicesBeforeMainFrom++;
            }

            for (Integer fromIndex : fromIndices) {
                if (fromIndex == mainFromIndexTemp) {
                    break;
                }
                numberOfFromIndicesBeforeAndThisMainFrom++;
            }

            if (numberOfSelectIndicesBeforeMainFrom == numberOfFromIndicesBeforeAndThisMainFrom) {
                mainFromIndex = mainFromIndexTemp;
                break;
            }
        }
        if (mainFromIndex == -1) {
            log.error(REPORT_EACH_SELECT_CLAUSE_SHOULD_BE_ACCOMPANIED_BY_A_FROM_CLAUSE.getError());
            errorMessages.add(REPORT_EACH_SELECT_CLAUSE_SHOULD_BE_ACCOMPANIED_BY_A_FROM_CLAUSE
                    .getError());
        }
        // query.substring(mainSelectIndex, mainFromIndex);
        return errorMessages;
    }

    private TreeSet<Integer> getAllOccurancesOf(final String word, final String clause) {
        TreeSet<Integer> occurances = new TreeSet<>();
        for (int index = word.indexOf(clause); index >= 0;
                index = word.indexOf(clause, index + 1)) {
            occurances.add(index);
        }
        if (occurances.isEmpty()) {
            for (int index = word.indexOf(clause.toLowerCase()); index >= 0;
                    index = word.indexOf(clause, index + 1)) {
                occurances.add(index);
            }
        }
        return occurances;
    }
}
