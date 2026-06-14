package com.example.attendance.service;

import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.Course;
import com.example.attendance.entity.Student;
import com.example.attendance.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentService studentService;
    private final CourseService courseService;

    @Transactional
    public Attendance checkIn(String studentNo, Long studentId, Long courseId, String remark) {
        Student student = studentService.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("所选学生不存在"));

        if (!student.getStudentNo().equals(studentNo)) {
            throw new IllegalArgumentException("所选姓名与登录学号不匹配，请重新选择");
        }

        Course course = courseService.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("课程不存在"));

        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        boolean alreadyChecked = attendanceRepository.existsByStudentIdAndCourseIdAndCheckInTimeBetween(
                student.getId(), courseId,
                today.atStartOfDay(),
                today.plusDays(1).atStartOfDay()
        );
        if (alreadyChecked) {
            throw new IllegalStateException("今日该课程已打卡，请勿重复提交");
        }

        Attendance attendance = new Attendance();
        attendance.setStudentId(student.getId());
        attendance.setStudentName(student.getName());
        attendance.setCourseId(courseId);
        attendance.setCheckInTime(now);
        attendance.setRemark(remark);
        attendance.setStatus(determineStatus(now.toLocalTime(), course.getStartTime()));

        return attendanceRepository.save(attendance);
    }

    private String determineStatus(LocalTime checkTime, LocalTime classStartTime) {
        if (classStartTime == null) {
            return "正常";
        }
        return checkTime.isAfter(classStartTime.plusMinutes(10)) ? "迟到" : "正常";
    }

    public Page<Attendance> findPage(Specification<Attendance> spec, Pageable pageable) {
        Page<Attendance> page = attendanceRepository.findAll(spec, pageable);
        enrichRecords(page.getContent());
        return page;
    }

    public Page<Attendance> findByStudentNo(String studentNo, Specification<Attendance> spec, Pageable pageable) {
        Optional<Student> student = studentService.findByStudentNo(studentNo);
        if (student.isEmpty()) {
            return Page.empty(pageable);
        }
        Specification<Attendance> fullSpec = spec.and((root, query, cb) ->
                cb.equal(root.get("studentId"), student.get().getId()));
        return findPage(fullSpec, pageable);
    }

    public void enrichRecords(List<Attendance> records) {
        Map<Long, String> studentNames = new HashMap<>();
        Map<Long, String> courseNames = new HashMap<>();

        for (Attendance record : records) {
            if (record.getStudentName() == null || record.getStudentName().isBlank()) {
                record.setStudentName(studentNames.computeIfAbsent(record.getStudentId(), id ->
                        studentService.findById(id).map(Student::getName).orElse("未知")));
            }
            courseNames.computeIfAbsent(record.getCourseId(), id ->
                    courseService.findById(id).map(Course::getName).orElse("未知"));
            record.setCourseName(courseNames.get(record.getCourseId()));
        }
    }

    public Map<String, Object> getStatistics(Long studentId) {
        long total = attendanceRepository.countByStudentId(studentId);
        long normal = attendanceRepository.countByStudentIdAndStatus(studentId, "正常");
        long late = attendanceRepository.countByStudentIdAndStatus(studentId, "迟到");
        long absent = attendanceRepository.countByStudentIdAndStatus(studentId, "缺勤");

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", total);
        stats.put("normalCount", normal);
        stats.put("lateCount", late);
        stats.put("absentCount", absent);
        stats.put("attendanceRate", total > 0 ? Math.round(normal * 1000.0 / total) / 10.0 : 0);
        return stats;
    }
}
