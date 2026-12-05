package tn.esprit.eco.collection.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Time window planned for a task (at most one per task). */
@Entity
@Table(name = "collection_schedules")
public class CollectionSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false, unique = true)
    private CollectionTask task;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(length = 500)
    private String notes;

    public CollectionSchedule() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CollectionTask getTask() { return task; }
    public void setTask(CollectionTask task) { this.task = task; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
