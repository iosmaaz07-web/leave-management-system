package com.leavemanagement;

import com.leavemanagement.Dtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/manager/leave-requests")
public class ManagerController {
    private final LeaveService service;

    public ManagerController(LeaveService service) { this.service = service; }

    @GetMapping("/pending")
    public List<LeaveView> pending() {
        return service.findPending();
    }

    @PatchMapping("/{id}")
    public LeaveView decide(@PathVariable Long id, @Valid @RequestBody DecisionInput input) {
        return service.decide(id, input);
    }
}
