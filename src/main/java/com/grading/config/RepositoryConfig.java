package com.grading.config;

import com.grading.models.Administrator;
import com.grading.models.Assignment;
import com.grading.models.Course;
import com.grading.models.Enrollment;
import com.grading.models.Exam;
import com.grading.models.Instructor;
import com.grading.models.Mark;
import com.grading.models.Project;
import com.grading.models.Student;
import com.grading.models.StudentSemester;
import com.grading.repo.IRepository;
import com.grading.repo.Repository;

public class RepositoryConfig {

    public static final IRepository<Student> students = new Repository<>("data/students.csv", Student::new);
    public static final IRepository<Instructor> instructors = new Repository<>("data/instructors.csv", Instructor::new);
    public static final IRepository<Administrator> admins = new Repository<>("data/administrators.csv", Administrator::new);
  
    public static final IRepository<Course> courses = new Repository<>("data/courses.csv", Course::new);
    public static final IRepository<Enrollment> enrollments = new Repository<>("data/enrollments.csv", Enrollment::new);
    public static final IRepository<Mark> marks = new Repository<>("data/marks.csv", Mark::new);
    public static final IRepository<StudentSemester> semesters = new Repository<>("data/student_semesters.csv", StudentSemester::new);

    public static final IRepository<Exam> exams = new Repository<>("data/exams.csv", Exam::new);
    public static final IRepository<Assignment> assignments = new Repository<>("data/assignments.csv", Assignment::new);
    public static final IRepository<Project> projects = new Repository<>("data/projects.csv", Project::new);
}
