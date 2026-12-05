package tn.esprit.eco.report.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tn.esprit.eco.report.entity.Report;
import tn.esprit.eco.report.entity.ReportCategory;
import tn.esprit.eco.report.entity.ReportStatus;
import tn.esprit.eco.report.repository.ReportRepository;

import java.util.List;

/**
 * Seeds initial sample reports into the in-memory H2 database on startup.
 */
@Configuration
public class ReportDataSeeder {

    @Bean
    CommandLineRunner seedReports(ReportRepository reportRepository) {
        return args -> {
            if (reportRepository.count() == 0) {
                Report r1 = new Report();
                r1.setTitle("Overflowing recycling bin near Central Park");
                r1.setDescription("Plastic and cardboard bins have been full for 3 days.");
                r1.setCategory(ReportCategory.OVERFLOWING_BIN);
                r1.setStatus(ReportStatus.PENDING);
                r1.setLocation("Avenue Habib Bourguiba, Tunis");
                r1.setReporterId("citizen-1");

                Report r2 = new Report();
                r2.setTitle("Illegal dumping near river bank");
                r2.setDescription("Construction debris dumped beside the walking trail.");
                r2.setCategory(ReportCategory.ILLEGAL_DUMPING);
                r2.setStatus(ReportStatus.VALIDATED);
                r2.setLocation("Oued Medjerda");
                r2.setReporterId("citizen-2");

                reportRepository.saveAll(List.of(r1, r2));
            }
        };
    }
}
