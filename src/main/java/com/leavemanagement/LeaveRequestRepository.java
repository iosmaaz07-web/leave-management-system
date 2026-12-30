package com.leavemanagement;

import java.time.LocalDate;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByEmployeeIdOrderByStartDateDesc(Long employeeId);

    @EntityGraph(attributePaths = "employee")
    List<LeaveRequest> findByStatusOrderByCreatedAtAsc(LeaveStatus status);

    // Row lock: two managers cannot decide the same request at once
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from LeaveRequest l where l.id = :id")
    Optional<LeaveRequest> findForUpdate(Long id);

    @Query("""
        select count(l) > 0 from LeaveRequest l
        where l.employee.id = :employeeId and l.status <> com.leavemanagement.LeaveStatus.REJECTED
          and l.startDate <= :end and l.endDate >= :start
        """)
    boolean overlaps(Long employeeId, LocalDate start, LocalDate end);
}
