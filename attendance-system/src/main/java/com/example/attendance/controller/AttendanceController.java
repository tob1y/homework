package com.example.attendance.controller;

import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.Course;
import com.example.attendance.entity.Student;
import com.example.attendance.service.AttendanceService;
import com.example.attendance.service.CourseService;
import com.example.attendance.service.StudentService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final CourseService courseService;
    private final StudentService studentService;

    @GetMapping("/attendance/checkIn")
    public String checkInPage(Authentication authentication, Model model) {
        String studentNo = authentication.getName();
        Student currentStudent = studentService.findByStudentNo(studentNo).orElse(null);

        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("students", studentService.findAllStudents());
        model.addAttribute("studentNo", studentNo);
        model.addAttribute("currentStudent", currentStudent);
        model.addAttribute("now", LocalDateTime.now());
        return "attendance-check-in";
    }

    @PostMapping("/attendance/checkIn")
    public String checkIn(@RequestParam Long courseId,
                          @RequestParam Long studentId,
                          @RequestParam(required = false) String remark,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        boolean isStudent = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));
        if (!isStudent) {
            redirectAttributes.addFlashAttribute("errorMsg", "只有学生账号可以打卡，请使用学号登录");
            return "redirect:/attendance/checkIn";
        }
        try {
            attendanceService.checkIn(authentication.getName(), studentId, courseId, remark);
            redirectAttributes.addFlashAttribute("successMsg", "打卡成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/attendance/checkIn";
        }
        return "redirect:/attendance/list";
    }

    @GetMapping("/attendance/list")
    public String list(@RequestParam(required = false) String startDate,
                       @RequestParam(required = false) String endDate,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) Long courseId,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Authentication authentication,
                       Model model) {
        boolean isTeacher = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER") || a.getAuthority().equals("ROLE_ADMIN"));

        Specification<Attendance> spec = buildSpec(startDate, endDate, status, courseId);
        Page<Attendance> records;

        if (isTeacher) {
            records = attendanceService.findPage(spec, PageRequest.of(page - 1, size, Sort.by("checkInTime").descending()));
        } else {
            records = attendanceService.findByStudentNo(
                    authentication.getName(), spec,
                    PageRequest.of(page - 1, size, Sort.by("checkInTime").descending()));
        }

        model.addAttribute("records", records.getContent());
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("status", status);
        model.addAttribute("courseId", courseId);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", records.getTotalPages());
        model.addAttribute("isTeacher", isTeacher);

        if (!isTeacher) {
            studentService.findByStudentNo(authentication.getName()).ifPresent(student -> {
                Map<String, Object> stats = attendanceService.getStatistics(student.getId());
                model.addAttribute("stats", stats);
            });
        }

        return "attendance-list";
    }

    private Specification<Attendance> buildSpec(String startDate, String endDate, String status, Long courseId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (startDate != null && !startDate.isBlank()) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("checkInTime"),
                        LocalDate.parse(startDate).atStartOfDay()));
            }
            if (endDate != null && !endDate.isBlank()) {
                predicates.add(cb.lessThan(root.get("checkInTime"),
                        LocalDate.parse(endDate).plusDays(1).atStartOfDay()));
            }
            if (status != null && !status.isBlank()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (courseId != null) {
                predicates.add(cb.equal(root.get("courseId"), courseId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
