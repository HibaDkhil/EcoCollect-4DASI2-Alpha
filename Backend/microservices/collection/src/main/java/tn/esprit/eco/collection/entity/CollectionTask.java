package tn.esprit.eco.collection.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** A unit of work derived from a request and carried out by an agent. */
@Entity
@Table(name = "collection_tasks")
public class CollectionTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private CollectionRequest request;

    /** External id of the agent (Keycloak user id). */
    @Column(length = 120)
    private String agentId;

    private LocalDateTime scheduledDate;
    private LocalDateTime completedDate;

    /** Collected weight in kg, filled when the task is completed. */
    private Double collectedWeight;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.UNASSIGNED;

    @OneToOne(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private CollectionSchedule schedule;

    public CollectionTask() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CollectionRequest getRequest() { return request; }
    public void setRequest(CollectionRequest request) { this.request = request; }
    public String getAgentId() { return agentId; }
    public void setAgentId(String agentId) { this.agentId = agentId; }
    public LocalDateTime getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDateTime scheduledDate) { this.scheduledDate = scheduledDate; }
    public LocalDateTime getCompletedDate() { return completedDate; }
    public void setCompletedDate(LocalDateTime completedDate) { this.completedDate = completedDate; }
    public Double getCollectedWeight() { return collectedWeight; }
    public void setCollectedWeight(Double collectedWeight) { this.collectedWeight = collectedWeight; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public CollectionSchedule getSchedule() { return schedule; }
    public void setSchedule(CollectionSchedule schedule) { this.schedule = schedule; }
}
