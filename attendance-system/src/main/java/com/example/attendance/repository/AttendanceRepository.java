package com.example.attendance.repository;

import com.example.attendance.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AttendanceRepository extends JpaRepository<Attendance, Long>, JpaSpecificationExecutor<Attendance> {

    long countByStudentId(Long studentId);

    long countByStudentIdAndStatus(Long studentId, String status);

    boolean existsByStudentIdAndCourseIdAndCheckInTimeBetween(
            Long studentId, Long courseId, java.time.LocalDateTime start, java.time.LocalDateTime end);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.studentId = :studentId " +
           "AND a.checkInTime BETWEEN :startDate AND :endDate")
    long countByStudentIdAndDateRange(
            @Param("studentId") Long studentId,
            @Param("startDate") java.time.LocalDateTime startDate,
            @Param("endDate") java.time.LocalDateTime endDate);

    Page<Attendance> findByStudentId(Long studentId, Pageable pageable);
}
