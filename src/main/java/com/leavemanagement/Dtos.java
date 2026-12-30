package com.leavemanagement;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;

public final class Dtos {
    private Dtos() {}

    public record EmployeeInput(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(max = 100) String department) {}

    public record EmployeeView(Long id, String name, String email, String department) {
        static EmployeeView of(Employee e) {
            return new EmployeeView(e.getId(), e.getName(), e.getEmail(), e.getDepartment());
        }
    }

    public record LeaveInput(
            @NotNull LeaveType type,
            @NotNull @FutureOrPresent LocalDate startDate,
            @NotNull @FutureOrPresent LocalDate endDate,
            @NotBlank @Size(max = 500) String reason) {}

    public record DecisionInput(
            @NotNull LeaveStatus decision,
            @Size(max = 500) String comment) {}

    public record LeaveView(Long id, Long employeeId, LeaveType type, LocalDate startDate,
                            LocalDate endDate, String reason, LeaveStatus status, Instant createdAt,
                            String employeeName, String managerComment, Instant decidedAt) {
        static LeaveView of(LeaveRequest l) {
            return new LeaveView(l.getId(), l.getEmployee().getId(), l.getType(), l.getStartDate(),
                    l.getEndDate(), l.getReason(), l.getStatus(), l.getCreatedAt(),
                    l.getEmployee().getName(), l.getManagerComment(), l.getDecidedAt());
        }
    }
}
