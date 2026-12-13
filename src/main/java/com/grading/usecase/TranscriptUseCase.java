package com.grading.usecase;

import com.grading.config.ServiceConfig;
import com.grading.models.*;
import com.grading.models.enums.*;
import com.grading.repo.*;
import com.grading.usecase.interfaces.*;
import com.grading.exceptions.*;
import com.grading.dto.transcript.*;
import com.grading.dto.transcriptLine.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TranscriptUseCase implements ITranscriptUseCase {

    private final IRepository<Enrollment> enrollmentRepo;
    private final IRepository<Course> courseRepo;
    private final IRepository<Student> studentRepo;

    public TranscriptUseCase(IRepository<Enrollment> enrollmentRepo,
                             IRepository<Course> courseRepo,
                             IRepository<Student> studentRepo) {
        this.enrollmentRepo = enrollmentRepo;
        this.courseRepo = courseRepo;
        this.studentRepo = studentRepo;
    }

    @Override
    public Transcript getTranscript(String studentId) {
        Student student = studentRepo.getById(studentId);
        if (student == null) {
            throw new NotFoundException("Student not found: " + studentId);
        }

        // only finished courses appear on a transcript
        List<Enrollment> completed = enrollmentRepo.getAll().stream()
                .filter(e -> String.valueOf(e.getStudentId()).equals(studentId))
                .filter(e -> e.getStatus() == EnrollmentStatus.COMPLETED)
                .toList();

        List<TranscriptLine> lines = new ArrayList<>();
        int totalCreditHours = 0;

        for (Enrollment enrollment : completed) {
            String courseId = String.valueOf(enrollment.getCourseId());
            Course course = courseRepo.getById(courseId);
            if (course == null) {
                throw new NotFoundException("Course not found: " + courseId);
            }

            double mark = enrollment.getStudentGrade();

            Grade grade = ServiceConfig.gpa.toGrade(mark);

            lines.add(new TranscriptLine(courseId, course.getCode(),
                    course.getCreditHours(), mark, grade));

            if (grade != Grade.F) {
                totalCreditHours += course.getCreditHours();
            }
        }

        lines.sort(Comparator.comparing(TranscriptLine::getCourseCode));

        return new Transcript(studentId, student.getName(), student.getGpa(),
                totalCreditHours, List.copyOf(lines));
    }
}