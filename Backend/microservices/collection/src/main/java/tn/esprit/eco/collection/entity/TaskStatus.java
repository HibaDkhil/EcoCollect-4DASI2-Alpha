package tn.esprit.eco.collection.entity;

/** Lifecycle of a collection task performed by an agent. */
public enum TaskStatus {
    UNASSIGNED,
    ASSIGNED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
