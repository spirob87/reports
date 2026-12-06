package gr.reporting.aosd.reporting.repository;

import gr.reporting.aosd.reporting.entities.ClassTypeValue;
import gr.reporting.aosd.reporting.entities.InputType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InputTypeRepository extends JpaRepository<InputType, Long> {

    @Query(" select it from InputType it "
         + " left join fetch it.reportDataDetails rd "
         + " where it.classTypeValue = :classTypeValue and it.namedParameter = :namedParameter ")
    Optional<InputType> findByClassTypeValueAndNamedParameter(
            @Param("classTypeValue") final ClassTypeValue classTypeValue,
            @Param("namedParameter") final String namedParameter);

    @Query(" select it from InputType it inner join it.reportDataDetails rdd where rdd.id=:reportDataDetailsId ")
    List<InputType> findAllByReportDataDetailsId(@Param("reportDataDetailsId") final long reportDataDetailsId);
}
