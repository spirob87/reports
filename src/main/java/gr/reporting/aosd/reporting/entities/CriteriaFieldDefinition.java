package gr.reporting.aosd.reporting.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.util.Set;

import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.GenerationType.SEQUENCE;

@Getter
@Setter
@ToString
@Entity
@NoArgsConstructor
@Table(name = "CRITERIA_FIELD_DEFINITION", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"namedParameter", "classTypeValue", "operationType"})})
@AllArgsConstructor
@Builder
public class CriteriaFieldDefinition implements Serializable {

    @JsonIgnore
    @Id
    @SequenceGenerator(name = "CRIT_FIELD_DEF_ID_GENERATOR", allocationSize = 1)
    @GeneratedValue(strategy = SEQUENCE, generator = "CRIT_FIELD_DEF_ID_GENERATOR")
    private Long id;

    @NotNull
    @NotEmpty
    @Column(nullable = false)
    private String namedParameter;

    @NotNull
    @Enumerated(STRING)
    @Column(nullable = false)
    private ClassTypeValue classTypeValue;

    @NotNull
    @Enumerated(STRING)
    @Column(nullable = false)
    private OperationType operationType;

    @JsonIgnore
    @ManyToMany
    @JoinTable(
            name = "CRIT_FIELD_DEF_REP_DET",
            joinColumns = @JoinColumn(name = "crit_field_det_id"),
            inverseJoinColumns = @JoinColumn(name = "rep_det_id"))
    private Set<ReportDataDetails> reportDataDetails;
}
