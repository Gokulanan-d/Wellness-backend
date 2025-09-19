package com.MigrantHealth.Backend.controller;

import com.MigrantHealth.Backend.model.Worker;
import com.MigrantHealth.Backend.service.WorkerService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workers")
public class WorkerController {
    private final WorkerService workerService;

    public WorkerController(WorkerService workerService) {
        this.workerService = workerService;
    }

    @PostMapping("/register")
    public Worker register(@RequestBody Worker worker) {
        return workerService.register(worker);
    }

    @GetMapping("/{id}/profile")
    public Worker profile(@PathVariable Long id) {
        return workerService.getProfile(id);
    }
}
