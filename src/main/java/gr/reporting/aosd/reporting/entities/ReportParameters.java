package gr.reporting.aosd.reporting.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.SEQUENCE;

@Getter
@Setter
@ToString
@AllArgsConstructor
@Builder
@Entity
@NoArgsConstructor
@Table(name = "REPORT_PARAMETERS")
public class ReportParameters implements Serializable {

    @Id
    @SequenceGenerator(name = "REP_PARAMS_DATA_D_ID_GENERATOR", allocationSize = 1)
    @GeneratedValue(strategy = SEQUENCE, generator = "REP_PARAMS_DATA_D_ID_GENERATOR")
    private Long id;

    @Column(nullable = false)
    private String parameter;

    @Column(columnDefinition="NUMBER(1,0) default 1", nullable = false)
    private Boolean grid;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "ID_REP_PARAMS_REP_DATA_DETAILS", nullable = false)
    private ReportDataDetails reportDataDetails;

    @JsonIgnore
    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "ID_DOCUMENT_REPORT_TYPE", nullable = false)
    private DocumentReportType documentReportType;
}
