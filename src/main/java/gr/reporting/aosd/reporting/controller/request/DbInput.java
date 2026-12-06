package gr.reporting.aosd.reporting.controller.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DbInput implements Serializable {

    private List<DbCriteria> dbCriteria;
    @NotEmpty
    @NotNull
    private List<DbNamedParameterValue> dbNamedParameterValues;
}
