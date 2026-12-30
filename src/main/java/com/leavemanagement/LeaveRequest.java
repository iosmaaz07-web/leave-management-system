package com.leavemanagement;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "leave_requests")
public class LeaveRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeaveType type;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeaveStatus status = LeaveStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(length = 500)
    private String managerComment;

    private Instant decidedAt;

    protected LeaveRequest() {}

    public LeaveRequest(Employee employee, LeaveType type, LocalDate startDate, LocalDate endDate, String reason) {
        this.employee = employee;
        this.type = type;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
    }

    /** Only PENDING -> APPROVED or PENDING -> REJECTED is allowed. */
    public void decide(LeaveStatus decision, String comment) {
        if (status != LeaveStatus.PENDING) {
            throw new IllegalStateException("Request has already been " + status.name().toLowerCase());
        }
        if (decision == LeaveStatus.PENDING) {
            throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");
        }
        if (decision == LeaveStatus.REJECTED && (comment == null || comment.isBlank())) {
            throw new IllegalArgumentException("A comment is required when rejecting");
        }
        status = decision;
        managerComment = comment == null || comment.isBlank() ? null : comment.trim();
        decidedAt = Instant.now();
    }

    public String getManagerComment() { return managerComment; }
    public Instant getDecidedAt() { return decidedAt; }
    public Long getId() { return id; }
    public Employee getEmployee() { return employee; }
    public LeaveType getType() { return type; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getReason() { return reason; }
    public LeaveStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
