package tn.esprit.eco.collection.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tn.esprit.eco.collection.entity.*;
import tn.esprit.eco.collection.repository.CollectionRequestRepository;

import java.time.LocalDateTime;

/** Seeds sample requests/tasks/schedule into the in-memory H2 database on startup. */
@Configuration
public class CollectionDataSeeder {

    @Bean
    CommandLineRunner seedCollections(CollectionRequestRepository requestRepository) {
        return args -> {
            if (requestRepository.count() > 0) {
                return;
            }
            CollectionRequest pending = new CollectionRequest();
            pending.setCitizenId("citizen-1");
            pending.setDescription("Bulky waste (old sofa) left in front of building 12");
            pending.setLatitude(36.8065);
            pending.setLongitude(10.1815);
            pending.setStatus(RequestStatus.PENDING);

            CollectionRequest accepted = new CollectionRequest();
            accepted.setReportId(2L);
            accepted.setCitizenId("citizen-2");
            accepted.setDescription("Construction debris near the river bank");
            accepted.setLatitude(36.8190);
            accepted.setLongitude(10.1658);
            accepted.setStatus(RequestStatus.ACCEPTED);

            CollectionTask task = new CollectionTask();
            task.setRequest(accepted);
            task.setAgentId("agent-1");
            task.setScheduledDate(LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0));
            task.setStatus(TaskStatus.ASSIGNED);

            CollectionSchedule schedule = new CollectionSchedule();
            schedule.setTask(task);
            schedule.setStartTime(task.getScheduledDate());
            schedule.setEndTime(task.getScheduledDate().plusHours(2));
            schedule.setNotes("Bring the large truck");
            task.setSchedule(schedule);

            accepted.getTasks().add(task);
            requestRepository.save(pending);
            requestRepository.save(accepted);
        };
    }
}
