package gr.reporting.aosd.reporting.controller.request;

import java.io.Serializable;

import gr.reporting.aosd.reporting.entities.PaperSheetType;
import gr.reporting.aosd.reporting.entities.ReportExtension;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Builder
@ToString
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SimpleReportCriteria implements Serializable {
    private boolean canWriteReport;
    private float fontSize;
    private boolean rotate;
    @NotNull
    private PaperSheetType paperSheetType;
    @NotNull
    private ReportExtension reportExtension;
    private DbInput dbInput;
}
