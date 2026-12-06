package gr.reporting.aosd.reporting.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.SEQUENCE;
import static jakarta.persistence.TemporalType.TIMESTAMP;

@Builder
@Getter
@Setter
@ToString
@Entity
@Table(name = "SIMPLE_REPORT_TYPE", uniqueConstraints = { @UniqueConstraint(columnNames = { "ID_SIMPLE_REPORT_TYPE" })})
@NoArgsConstructor
@AllArgsConstructor
public class SimpleReportType implements Serializable {

    @Id
    @SequenceGenerator(name = "SIMPLE_REP_ID_GENERATOR", allocationSize = 1)
    @GeneratedValue(strategy = SEQUENCE, generator = "SIMPLE_REP_ID_GENERATOR")
    private Long id;

    @Column
    private String requestingUser;

    @Temporal(TIMESTAMP)
    @Column(nullable = false)
    private LocalDateTime requestDate;

    @Column(nullable = false)
    private String description;

    @Enumerated(STRING)
    @Column(nullable = false)
    private ReportExtension reportExtension;

    @OneToOne(fetch = LAZY)
    @JoinColumn(name = "ID_SIMPLE_REPORT_TYPE", nullable = false)
    private ReportDataDetails reportDataDetails;
}
