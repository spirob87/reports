package gr.reporting.aosd.reporting.controller.request;

import gr.reporting.aosd.reporting.entities.ReportExtension;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class SimpleReportTypeRequest implements Serializable {
    private String requestingUser;
    @NotNull
    private ReportExtension reportExtension;
    @NotNull @NotEmpty @NotBlank
    private String description;
    @NotNull
    private ReportDataDetailsRequest reportDataDetails;
}
