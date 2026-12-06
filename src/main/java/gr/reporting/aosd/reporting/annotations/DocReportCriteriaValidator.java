package gr.reporting.aosd.reporting.annotations;

import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.CONSTANT_AND_DB_REPORT_PARAMETERS_SHOULD_BE_DISJOINED_WITHOUT_PARAMETER;
import static java.util.Collections.disjoint;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

import gr.reporting.aosd.reporting.controller.request.DocReportCriteria;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@NoArgsConstructor
public class DocReportCriteriaValidator implements ConstraintValidator<DocReportCriteriaConstraint, DocReportCriteria> {

    @Override
    public boolean isValid(final DocReportCriteria s,
            final ConstraintValidatorContext constraintValidatorContext) {
        List<String> errorMessages = new ArrayList<>(validateDocReportCriteria(s));

        if (!errorMessages.isEmpty()) {
            throw new ReportingException(BAD_REQUEST, errorMessages);
        }

        return true;
    }

    private List<String> validateDocReportCriteria(final DocReportCriteria docReportCriteria) {
        List<String> errorMessages = new ArrayList<>();
        if (docReportCriteria.getConstantParameters() == null) {
            docReportCriteria.setConstantParameters(new HashMap<>());
        }
        if (docReportCriteria.getDbParameterInputs() == null) {
            docReportCriteria.setDbParameterInputs(new HashMap<>());
        }
        Set<String> constantParameters = docReportCriteria.getConstantParameters().keySet();
        Set<String> dbInputParameters = docReportCriteria.getDbParameterInputs().keySet();
        if (!disjoint(constantParameters, dbInputParameters)) {
            String errorMessage = CONSTANT_AND_DB_REPORT_PARAMETERS_SHOULD_BE_DISJOINED_WITHOUT_PARAMETER
                    .getError(constantParameters.retainAll(dbInputParameters));
            log.error(errorMessage);
            errorMessages.add(errorMessage);
        }
        return errorMessages;
    }

}
