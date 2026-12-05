package tn.esprit.eco.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.eco.report.entity.Report;
import tn.esprit.eco.report.entity.ReportCategory;
import tn.esprit.eco.report.entity.ReportStatus;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Report} persistence.
 */
@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByStatus(ReportStatus status);

    List<Report> findByCategory(ReportCategory category);

    List<Report> findByTitleContainingIgnoreCase(String keyword);
}
