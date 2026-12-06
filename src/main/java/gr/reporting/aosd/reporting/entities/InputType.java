package gr.reporting.aosd.reporting.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.Set;

import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.GenerationType.SEQUENCE;

@Getter
@Setter
@ToString
@Entity
@Table(name = "INPUT_TYPE", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"namedParameter", "classTypeValue"})})
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InputType implements Serializable {

    @Id
    @SequenceGenerator(name = "INPUT_TYPE_ID_GENERATOR", allocationSize = 1)
    @GeneratedValue(strategy = SEQUENCE, generator = "INPUT_TYPE_ID_GENERATOR")
    private Long id;

    @Column(nullable = false)
    private String namedParameter;

    @Enumerated(STRING)
    @Column(nullable = false)
    private ClassTypeValue classTypeValue;

    @ManyToMany
    @JoinTable(
            name = "IN_TYPE_REP_DET",
            joinColumns = @JoinColumn(name = "input_type_id"),
            inverseJoinColumns = @JoinColumn(name = "rep_det_id"))
    private Set<ReportDataDetails> reportDataDetails;

    @ManyToMany
    @JoinTable(
            name = "DOC_TYPE_REP_DET",
            joinColumns = @JoinColumn(name = "input_type_id"),
            inverseJoinColumns = @JoinColumn(name = "doc_type_id"))
    private Set<DocumentReportType> documentReportType;
}
