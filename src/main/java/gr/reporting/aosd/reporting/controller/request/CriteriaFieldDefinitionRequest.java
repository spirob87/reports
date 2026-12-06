package gr.reporting.aosd.reporting.controller.request;

import gr.reporting.aosd.reporting.entities.ClassTypeValue;
import gr.reporting.aosd.reporting.entities.OperationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CriteriaFieldDefinitionRequest implements Serializable {

    @NotNull
    @NotEmpty
    @NotBlank
    private String namedParameter;
    @NotNull
    @NotEmpty
    @NotBlank
    private ClassTypeValue classTypeValue;
    @NotNull
    @NotEmpty
    @NotBlank
    private OperationType operationType;
}
