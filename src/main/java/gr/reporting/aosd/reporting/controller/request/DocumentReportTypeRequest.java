package gr.reporting.aosd.reporting.controller.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import gr.reporting.aosd.reporting.annotations.DocReportTypeConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
@AllArgsConstructor
@DocReportTypeConstraint
public class DocumentReportTypeRequest implements Serializable {
    @NotNull @NotEmpty @NotBlank
    private String description;
    @JsonIgnore
    private String requestingUser;
    @NotNull @NotEmpty @NotBlank
    private String templateName;
    @NotNull
    private MultipartFile file;
    @NotNull
    private ReportParametersItemsRequest reportParameters;
}
