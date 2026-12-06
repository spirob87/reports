package gr.reporting.aosd.reporting.repository;

import gr.reporting.aosd.reporting.entities.ReportDataDetails;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportDataDetailsRepository extends JpaRepository<ReportDataDetails, Long> {

    Optional<ReportDataDetails> findBySql(final String sql);

    @Query(" select rd from ReportDataDetails rd " +
            " inner join rd.reportParameters r " +
            " inner join r.documentReportType d " +
            " where d.id = :id and r.parameter = :parameter ")
    Optional<ReportDataDetails> findByIdAndParameter(@Param("id") final long id, @Param("parameter") final String parameter);
}
