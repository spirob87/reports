package gr.reporting.aosd.reporting.repository;

import gr.reporting.aosd.reporting.entities.ReportParameters;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportParametersRepository extends JpaRepository<ReportParameters, Long> {
    /*todo @Query(" select rp from ReportParameters rp inner join rp.reportDataDetails rdd where rdd.id=:reportDataDetailsId ")
    List<ReportParameters> findAllByReportDataDetailsId(@Param("reportDataDetailsId") final Long reportDataDetailsId);*/
}
