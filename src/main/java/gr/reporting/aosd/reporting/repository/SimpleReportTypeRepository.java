package gr.reporting.aosd.reporting.repository;

import gr.reporting.aosd.reporting.entities.SimpleReportType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SimpleReportTypeRepository extends JpaRepository<SimpleReportType, Long> {
    @Query(" select srt from SimpleReportType srt left join fetch srt.reportDataDetails rdd where srt.id = :reportId ")
    Optional<SimpleReportType> findByReportId(@Param("reportId") final long reportId);
}
