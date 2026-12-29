package com.leavemanagement;

import com.leavemanagement.Dtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
public class LeaveController {
    private final LeaveService service;

    public LeaveController(LeaveService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeView createEmployee(@Valid @RequestBody EmployeeInput input) {
        return service.createEmployee(input);
    }

    @PostMapping("/{id}/leave-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveView submit(@PathVariable Long id, @Valid @RequestBody LeaveInput input) {
        return service.submit(id, input);
    }

    @GetMapping("/{id}/leave-requests")
    public List<LeaveView> list(@PathVariable Long id) {
        return service.findByEmployee(id);
    }
}
