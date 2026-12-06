package gr.reporting.aosd.reporting.repository;

import gr.reporting.aosd.reporting.entities.ClassTypeValue;
import gr.reporting.aosd.reporting.entities.CriteriaFieldDefinition;
import gr.reporting.aosd.reporting.entities.OperationType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CriteriaFieldDefinitionRepository extends JpaRepository<CriteriaFieldDefinition, Long> {

    @Query(" select cfd from CriteriaFieldDefinition cfd "
         + " left join fetch cfd.reportDataDetails rd"
         + " where cfd.classTypeValue = :classTypeValue and cfd.namedParameter = :namedParameter and cfd.operationType = :operationType ")
    Optional<CriteriaFieldDefinition> findByClassTypeValueAndNamedParameterAndOperationType(
            @Param("classTypeValue") final ClassTypeValue classTypeValue,
            @Param("namedParameter") final String namedParameter,
            @Param("operationType") final OperationType operationType);

    @Query(" select cfd from CriteriaFieldDefinition cfd inner join cfd.reportDataDetails rdd where rdd.id=:reportDataDetailsId ")
    List<CriteriaFieldDefinition> findAllByReportDataDetailsId(@Param("reportDataDetailsId") final Long reportDataDetailsId);
}
