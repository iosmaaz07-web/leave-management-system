package com.leavemanagement;

import com.leavemanagement.Dtos.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class LeaveService {
    private final EmployeeRepository employees;
    private final LeaveRequestRepository leaves;

    public LeaveService(EmployeeRepository employees, LeaveRequestRepository leaves) {
        this.employees = employees;
        this.leaves = leaves;
    }

    public EmployeeView createEmployee(EmployeeInput in) {
        if (employees.existsByEmailIgnoreCase(in.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        return EmployeeView.of(employees.save(new Employee(in.name(), in.email(), in.department())));
    }

    public LeaveView submit(Long employeeId, LeaveInput in) {
        Employee employee = employees.findForUpdate(employeeId).orElseThrow(this::notFound);
        if (in.endDate().isBefore(in.startDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date cannot be before start date");
        }
        if (leaves.overlaps(employeeId, in.startDate(), in.endDate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Dates overlap an existing leave request");
        }
        return LeaveView.of(leaves.save(new LeaveRequest(
                employee, in.type(), in.startDate(), in.endDate(), in.reason().trim())));
    }

    @Transactional(readOnly = true)
    public List<LeaveView> findByEmployee(Long employeeId) {
        if (!employees.existsById(employeeId)) throw notFound();
        return leaves.findByEmployeeIdOrderByStartDateDesc(employeeId).stream().map(LeaveView::of).toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveView> findPending() {
        return leaves.findByStatusOrderByCreatedAtAsc(LeaveStatus.PENDING).stream().map(LeaveView::of).toList();
    }

    public LeaveView decide(Long requestId, DecisionInput in) {
        LeaveRequest request = leaves.findForUpdate(requestId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Leave request not found"));
        try {
            request.decide(in.decision(), in.comment());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return LeaveView.of(request);
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
    }
}
