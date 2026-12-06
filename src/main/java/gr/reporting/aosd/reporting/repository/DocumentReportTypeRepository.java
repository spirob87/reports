package gr.reporting.aosd.reporting.repository;

import gr.reporting.aosd.reporting.entities.DocumentReportType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DocumentReportTypeRepository extends JpaRepository<DocumentReportType, Long> {

    @Query(" select drt from DocumentReportType drt left join fetch drt.reportParameters rp where drt.templateName = :templateName ")
    List<DocumentReportType> findByTemplateName(final @Param("templateName") String templateName);

    @Query(" select drt from DocumentReportType drt left join fetch drt.reportParameters rp where drt.id = :id ")
    Optional<DocumentReportType> findById(final @Param("id") long id);

    @Query(" select drt from DocumentReportType drt left join fetch drt.reportParameters rp ")
    List<DocumentReportType> findAllDetailed();
}
