package com.accounting.controller;

import com.accounting.dto.AttendanceRequest;
import com.accounting.model.Attendance;
import com.accounting.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public ResponseEntity<List<Attendance>> get(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        if (companyId != null && date != null) {
            return ResponseEntity.ok(attendanceService.getByCompanyAndDate(companyId, date));
        }
        if (employeeId != null && from != null && to != null) {
            return ResponseEntity.ok(attendanceService.getByEmployeeAndRange(employeeId, from, to));
        }
        if (employeeId != null) {
            return ResponseEntity.ok(attendanceService.getByEmployee(employeeId));
        }
        throw new RuntimeException("Provide employeeId or (companyId + date)");
    }

    @PostMapping
    public ResponseEntity<Attendance> mark(@Valid @RequestBody AttendanceRequest req) {
        return ResponseEntity.ok(attendanceService.markAttendance(req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        attendanceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}