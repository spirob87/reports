package gr.reporting.aosd.reporting.controller.request;

import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
public class ReportData implements Serializable {

    private String reportTypeId;
    private List<NamedParameterValue> namedParameterValues;
    private Boolean canWriteReport;
}