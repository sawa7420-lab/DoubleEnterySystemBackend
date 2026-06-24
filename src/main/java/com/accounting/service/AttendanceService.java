package com.accounting.service;

import com.accounting.dto.AttendanceRequest;
import com.accounting.model.Attendance;
import com.accounting.model.Attendance.AttendanceStatus;
import com.accounting.model.Employee;
import com.accounting.repository.AttendanceRepository;
import com.accounting.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             EmployeeRepository employeeRepository) {
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository   = employeeRepository;
    }

    public List<Attendance> getByEmployee(Long employeeId) {
        return attendanceRepository.findByEmployeeIdOrderByAttendanceDateDesc(employeeId);
    }

    public List<Attendance> getByEmployeeAndRange(Long employeeId, LocalDate from, LocalDate to) {
        return attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetweenOrderByAttendanceDateAsc(employeeId, from, to);
    }

    public List<Attendance> getByCompanyAndDate(Long companyId, LocalDate date) {
        return attendanceRepository.findByCompanyIdAndDate(companyId, date);
    }

    @Transactional
    public Attendance markAttendance(AttendanceRequest req) {
        Employee employee = employeeRepository.findById(req.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found: " + req.getEmployeeId()));

        // Upsert: update existing record for the same date if it exists
        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(req.getEmployeeId(), req.getAttendanceDate())
                .orElse(new Attendance());

        attendance.setEmployee(employee);
        attendance.setAttendanceDate(req.getAttendanceDate());
        attendance.setNotes(req.getNotes());

        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            attendance.setStatus(AttendanceStatus.valueOf(req.getStatus().toUpperCase()));
        } else {
            attendance.setStatus(AttendanceStatus.PRESENT);
        }

        return attendanceRepository.save(attendance);
    }

    @Transactional
    public void delete(Long id) {
        attendanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance record not found: " + id));
        attendanceRepository.deleteById(id);
    }

    /**
     * Count days where the employee was present or on half-day in the given month.
     * PRESENT and HALF_DAY both count as a working day for salary purposes.
     */
    public int countPresentDays(Long employeeId, int month, int year) {
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to   = from.withDayOfMonth(from.lengthOfMonth());
        long count = attendanceRepository.countByEmployeeIdAndDateRangeAndStatuses(
                employeeId, from, to,
                List.of(AttendanceStatus.PRESENT, AttendanceStatus.HALF_DAY));
        return (int) count;
    }
}