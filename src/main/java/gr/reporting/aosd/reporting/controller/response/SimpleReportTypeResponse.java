package gr.reporting.aosd.reporting.controller.response;

import static java.time.LocalDateTime.now;

import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimpleReportTypeResponse implements Serializable {

    private Long id;
    private String requestingUser;
    @Builder.Default
    private LocalDateTime requestDate = now();
    private String description;
    private ReportDataDetailsResponse reportDataDetailsResponse;
}
