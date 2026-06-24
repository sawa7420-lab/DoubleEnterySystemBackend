package com.accounting.controller;

import com.accounting.dto.ProjectStaffRequest;
import com.accounting.model.ProjectStaff;
import com.accounting.service.ProjectStaffService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/project-staff")
public class ProjectStaffController {

    private final ProjectStaffService service;

    public ProjectStaffController(ProjectStaffService service) {
        this.service = service;
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<ProjectStaff>> getByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(service.getByProject(projectId));
    }

    @GetMapping("/project/{projectId}/active")
    public ResponseEntity<List<ProjectStaff>> getActiveByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(service.getActiveByProject(projectId));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<ProjectStaff>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(service.getByEmployee(employeeId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectStaff> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<ProjectStaff> assign(@RequestBody ProjectStaffRequest req) {
        return ResponseEntity.ok(service.assign(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectStaff> update(@PathVariable Long id,
                                                @RequestBody ProjectStaffRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        service.remove(id);
        return ResponseEntity.noContent().build();
    }
}