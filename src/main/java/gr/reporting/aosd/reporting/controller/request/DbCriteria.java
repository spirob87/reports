package gr.reporting.aosd.reporting.controller.request;

import gr.reporting.aosd.reporting.entities.OperationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DbCriteria implements Serializable {

    @NotNull
    @NotBlank
    private OperationType operationType;
    @NotNull
    @NotBlank
    private CriteriaField criteriaField;
}
