package gr.reporting.aosd.reporting.controller.request;

import static java.lang.String.format;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CriteriaField implements Serializable {

    @NotNull
    @NotBlank
    private String tableName;
    @NotNull
    @NotBlank
    private String columnName;
    private Object value;

    public String dbCallName() {
        return format("%s.%s", tableName, columnName);
    }
}
