package gr.reporting.aosd.reporting.controller.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportDataDetailsResponse implements Serializable {

    private Long id;
    private String sql;
    private Set<InputTypeResponse> inputTypeResponses;
    private Set<CriteriaFieldDefinitionResponse> criteriaFieldDefinitionResponses;
    private Set<ReportParametersResponse> reportParametersResponses;
    @JsonIgnore
    private Set<SimpleReportTypeResponse> simpleReportTypeResponses;
}
