package gr.reporting.aosd.reporting.controller.request;

import gr.reporting.aosd.reporting.annotations.ReportDataDetailsConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ReportDataDetailsConstraint
public class ReportDataDetailsRequest implements Serializable {

    @NotNull
    @NotEmpty
    @NotBlank
    private String sql;
    private Set<CriteriaFieldDefinitionRequest> andOperations;
    private Set<InputTypeRequest> namedParameters;
}
