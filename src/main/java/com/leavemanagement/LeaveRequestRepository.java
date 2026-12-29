package com.leavemanagement;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.*;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByEmployeeIdOrderByStartDateDesc(Long employeeId);

    @Query("""
        select count(l) > 0 from LeaveRequest l
        where l.employee.id = :employeeId and l.status <> com.leavemanagement.LeaveStatus.REJECTED
          and l.startDate <= :end and l.endDate >= :start
        """)
    boolean overlaps(Long employeeId, LocalDate start, LocalDate end);
}
