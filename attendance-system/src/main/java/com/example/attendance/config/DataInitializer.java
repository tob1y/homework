package com.example.attendance.config;

import com.example.attendance.entity.Course;
import com.example.attendance.entity.Student;
import com.example.attendance.entity.User;
import com.example.attendance.repository.CourseRepository;
import com.example.attendance.repository.StudentRepository;
import com.example.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User teacher = new User();
        teacher.setUsername("teacher");
        teacher.setPassword(passwordEncoder.encode("123456"));
        teacher.setRole("TEACHER");
        userRepository.save(teacher);

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setRole("ADMIN");
        userRepository.save(admin);

        Student s1 = new Student();
        s1.setStudentNo("2023001");
        s1.setName("张三");
        s1.setClassName("2023级软件工程1班");
        studentRepository.save(s1);

        Student s2 = new Student();
        s2.setStudentNo("2023002");
        s2.setName("李四");
        s2.setClassName("2023级软件工程1班");
        studentRepository.save(s2);

        User u1 = new User();
        u1.setUsername("2023001");
        u1.setPassword(passwordEncoder.encode("123456"));
        u1.setRole("STUDENT");
        userRepository.save(u1);

        User u2 = new User();
        u2.setUsername("2023002");
        u2.setPassword(passwordEncoder.encode("123456"));
        u2.setRole("STUDENT");
        userRepository.save(u2);

        Course c1 = new Course();
        c1.setName("JAVA EE 开发实践");
        c1.setCode("JAVAEE001");
        c1.setTeacherName("周老师");
        c1.setClassroom("I104");
        c1.setStartTime(LocalTime.of(8, 0));
        c1.setEndTime(LocalTime.of(9, 40));
        c1.setWeekDay("TUESDAY");
        c1.setSemester(2025);
        courseRepository.save(c1);

        Course c2 = new Course();
        c2.setName("Java程序设计");
        c2.setCode("JAVA001");
        c2.setTeacherName("李老师");
        c2.setClassroom("A201");
        c2.setStartTime(LocalTime.of(10, 0));
        c2.setEndTime(LocalTime.of(11, 40));
        c2.setWeekDay("WEDNESDAY");
        c2.setSemester(2025);
        courseRepository.save(c2);
    }
}
