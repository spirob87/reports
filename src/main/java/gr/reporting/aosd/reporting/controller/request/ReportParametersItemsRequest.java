package gr.reporting.aosd.reporting.controller.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportParametersItemsRequest implements Serializable {
    @NotNull @NotEmpty
    private List<ReportParametersRequest> reportParameters;
}
