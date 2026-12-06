package gr.reporting.aosd.reporting.controller.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentReportTypeResponse implements Serializable {
    protected String description;
    private Long id;
    private String requestingUser;
    private LocalDateTime requestDate;
    private String templateName;
    /*todo private Set<InputType> constantParameters;*/
    private Set<ReportParametersResponse> reportParameters;
}
