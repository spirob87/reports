package gr.reporting.aosd.reporting.annotations;

import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.DUPLICATE_REPORT_PARAMETER_DETECTED_ON_INPUT;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.ERROR_DEFINING_PARAMETER_BECAUSE_IT_CONTAINS_TILDA;
import static java.util.stream.Collectors.toList;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

import gr.reporting.aosd.reporting.controller.request.DocumentReportTypeRequest;
import gr.reporting.aosd.reporting.controller.request.ReportParametersRequest;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@NoArgsConstructor
public class DocReportTypeValidator implements
        ConstraintValidator<DocReportTypeConstraint, DocumentReportTypeRequest> {

    private static final String TILDA = "`";

    @Override
    public boolean isValid(final DocumentReportTypeRequest s,
            final ConstraintValidatorContext constraintValidatorContext) {
        List<String> errorMessages = new ArrayList<>();

        validateParametersToNotContainTilda(s, errorMessages);
        validateConstantsDifferentThanInputs(s, errorMessages);

        if (!errorMessages.isEmpty()) {
            throw new ReportingException(BAD_REQUEST, errorMessages);
        }

        return true;
    }

    private void validateParametersToNotContainTilda(final DocumentReportTypeRequest documentReportType, final List<String> errorMessages) {
        if (documentReportType.getReportParameters().getReportParameters().stream()
                .anyMatch(reportParametersRequest -> reportParametersRequest.getParameter().contains(TILDA))) {
            String errorMessage = ERROR_DEFINING_PARAMETER_BECAUSE_IT_CONTAINS_TILDA.getError(documentReportType);
            log.error(errorMessage);
            errorMessages.add(errorMessage);
        }
    }

    private void validateConstantsDifferentThanInputs(final DocumentReportTypeRequest documentReportType, final List<String> errorMessages) {
        //todo
        //List<String> names = documentReportType.getConstantParameters().stream().map(InputType::getNamedParameter).collect(toList());

        /*List<String> reportParameters = documentReportType.getReportParameters().getReportParameters().stream()
                .map(ReportParametersRequest::getParameter)
                .collect(toList());*/

        //todo
        /*if (!disjoint(names, reportParameters)) {
            String errorMessage = CONSTANT_AND_DB_REPORT_PARAMETERS_SHOULD_BE_DISJOINED.getError(names.retainAll(reportParameters), null);
            log.error(errorMessage);
            errorMessages.add(errorMessage);
        }*/

        //TODO rethink
        List<String> allReportDataDetailParameters =
                documentReportType.getReportParameters().getReportParameters()
                        .stream().map(ReportParametersRequest::getParameter)
                        .collect(toList());

        Set<String> allReportDataDetailParametersDistinct = new HashSet<>(
                allReportDataDetailParameters);

        if (allReportDataDetailParametersDistinct.size() != allReportDataDetailParameters.size()) {
            String errorMessage = DUPLICATE_REPORT_PARAMETER_DETECTED_ON_INPUT
                    .getError(documentReportType);
            log.error(errorMessage);
            errorMessages.add(errorMessage);
        }

    }
}
