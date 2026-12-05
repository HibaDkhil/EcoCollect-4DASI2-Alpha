package tn.esprit.eco.collection.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.eco.collection.entity.CollectionTask;
import tn.esprit.eco.collection.entity.TaskStatus;

import java.util.List;

@Repository
public interface CollectionTaskRepository extends JpaRepository<CollectionTask, Long> {

    List<CollectionTask> findByStatus(TaskStatus status);

    List<CollectionTask> findByAgentId(String agentId);

    List<CollectionTask> findByAgentIdAndStatus(String agentId, TaskStatus status);

    List<CollectionTask> findByRequestId(Long requestId);
}
