package gr.reporting.aosd.reporting.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

import static jakarta.persistence.GenerationType.SEQUENCE;
import static jakarta.persistence.TemporalType.TIMESTAMP;

@Builder
@Getter
@Setter
@ToString
@Entity
@Table(name = "DOCUMENT_REPORT_TYPE")
@NoArgsConstructor
@AllArgsConstructor
public class DocumentReportType implements Serializable {

    @Column(nullable = false)
    private String description;
    @Id
    @SequenceGenerator(name = "REPORT_TYPE_ID_GENERATOR", allocationSize = 1)
    @GeneratedValue(strategy = SEQUENCE, generator = "REPORT_TYPE_ID_GENERATOR")
    private Long id;
    @Column(name = "REQUESTING_USER", nullable = false)
    private String requestingUser;
    @Temporal(TIMESTAMP)
    @Column(name = "REQUEST_DATE", nullable = false)
    private LocalDateTime requestDate;
    @Column(nullable = false)
    private String templateName;
    @Lob
    private byte[] data;
    //todo
    /*@OneToMany(mappedBy = "documentReportType")
    private Set<InputType> constantParameters;*/
    @OneToMany(mappedBy = "documentReportType")
    private Set<ReportParameters> reportParameters;
}
