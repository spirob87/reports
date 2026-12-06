package gr.reporting.aosd.reporting.controller.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DbNamedParameterValue implements Serializable {

    @NotNull
    @NotBlank
    private String namedParameter;
    private Object value;
}
