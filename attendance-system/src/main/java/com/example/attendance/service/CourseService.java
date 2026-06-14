package com.example.attendance.service;

import com.example.attendance.entity.Course;
import com.example.attendance.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    public Optional<Course> findByName(String name) {
        return courseRepository.findAll().stream()
                .filter(c -> c.getName().equals(name))
                .findFirst();
    }

    public Course save(Course course) {
        return courseRepository.save(course);
    }
}
