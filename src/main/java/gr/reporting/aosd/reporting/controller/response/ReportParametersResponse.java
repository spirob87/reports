package gr.reporting.aosd.reporting.controller.response;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportParametersResponse implements Serializable {
    private Long id;
    private String parameter;
    private boolean grid;
    private ReportDataDetailsResponse reportDataDetailsResponse;
}
