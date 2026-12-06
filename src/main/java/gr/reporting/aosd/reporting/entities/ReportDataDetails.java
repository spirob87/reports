package gr.reporting.aosd.reporting.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.Set;

import static jakarta.persistence.GenerationType.SEQUENCE;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "REPORT_DATA_DETAILS", uniqueConstraints = {@UniqueConstraint(columnNames = {"sql"})})
public class ReportDataDetails implements Serializable {

    @Id
    @SequenceGenerator(name = "REP_DATA_DET_ID_GENERATOR", allocationSize = 1)
    @GeneratedValue(strategy = SEQUENCE, generator = "REP_DATA_DET_ID_GENERATOR")
    private Long id;

    @Column(name = "sql", nullable = false, length = 2048)
    private String sql;

    @ManyToMany(mappedBy = "reportDataDetails")
    private Set<CriteriaFieldDefinition> andOperations;

    @ManyToMany(mappedBy = "reportDataDetails")
    private Set<InputType> namedParameters;

    @OneToMany(mappedBy = "reportDataDetails")
    private Set<ReportParameters> reportParameters;

    @OneToOne(mappedBy = "reportDataDetails")
    private SimpleReportType simpleReportType;

}
