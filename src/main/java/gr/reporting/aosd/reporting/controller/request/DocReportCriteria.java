package gr.reporting.aosd.reporting.controller.request;

import gr.reporting.aosd.reporting.annotations.DocReportCriteriaConstraint;
import java.io.Serializable;
import java.util.Map;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Builder
@EqualsAndHashCode
@ToString(callSuper = true)
@Getter
@Setter
@DocReportCriteriaConstraint
public class DocReportCriteria implements Serializable {
    private boolean canWriteReport;
    private Map<String, DbInput> dbParameterInputs;
    private Map<String, Object> constantParameters;
}
