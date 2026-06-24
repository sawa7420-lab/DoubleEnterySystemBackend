package com.accounting.repository;

import com.accounting.model.Attendance;
import com.accounting.model.Attendance.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByEmployeeIdOrderByAttendanceDateDesc(Long employeeId);

    List<Attendance> findByEmployeeIdAndAttendanceDateBetweenOrderByAttendanceDateAsc(
            Long employeeId, LocalDate from, LocalDate to);

    Optional<Attendance> findByEmployeeIdAndAttendanceDate(Long employeeId, LocalDate date);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.employee.id = :employeeId " +
           "AND a.attendanceDate BETWEEN :from AND :to " +
           "AND a.status IN (:statuses)")
    long countByEmployeeIdAndDateRangeAndStatuses(
            @Param("employeeId") Long employeeId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            @Param("statuses") List<AttendanceStatus> statuses);

    @Query("SELECT a FROM Attendance a WHERE a.employee.company.id = :companyId " +
           "AND a.attendanceDate = :date ORDER BY a.employee.firstName ASC")
    List<Attendance> findByCompanyIdAndDate(@Param("companyId") Long companyId,
                                            @Param("date") LocalDate date);
}