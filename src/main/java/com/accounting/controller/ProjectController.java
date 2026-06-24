package com.accounting.controller;

import com.accounting.dto.ProjectRequest;
import com.accounting.model.Project;
import com.accounting.model.ProjectStatus;
import com.accounting.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<Project>> getByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(service.getByCompany(companyId));
    }

    @GetMapping("/company/{companyId}/status/{status}")
    public ResponseEntity<List<Project>> getByStatus(@PathVariable Long companyId,
                                                      @PathVariable ProjectStatus status) {
        return ResponseEntity.ok(service.getByCompanyAndStatus(companyId, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Project> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<Project> create(@RequestBody ProjectRequest req) {
        return ResponseEntity.ok(service.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Project> update(@PathVariable Long id,
                                           @RequestBody ProjectRequest req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}