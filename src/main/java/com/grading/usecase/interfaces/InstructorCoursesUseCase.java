interface IInstructorCoursesUseCase {
    List<Course> getCoursesByInstructorId(String instructorId);
    List<Student> getStudentsInCourse(String courseId);
}
class InstructorCoursesUseCase implements IInstructorCoursesUseCase {
    private Repository<Course> courseRepository;
    private Repository<Student> studentRepository;

    public InstructorCoursesUseCase(Repository<Course> courseRepository, Repository<Student> studentRepository) {
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public List<Course> getCoursesByInstructorId(String instructorId) {
        return courseRepository.getAll().stream()
                .filter(course -> course.getInstructor() != null && course.getInstructor().getId().equals(instructorId))
                .toList();
    }

    @Override
    public List<Student> getStudentsInCourse(String courseId) {
        Course course = courseRepository.getById(courseId);
        if (course != null) {
            return studentRepository.getAll().stream()
                    .filter(student -> student.getCourses().contains(course))
                    .toList();
        }
        return List.of();
    }
}