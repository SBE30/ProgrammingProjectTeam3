import java.util.List;

interface ICourseUseCase {
   protected void create(Course course);
    protected Course getById(String id);
    protected List<Course> getAll();
    protected List<Course> getAll(OrderBy filter);
    protected void update(Course course);
    protected void delete(String id);
}
class courseUseCase Implements ICourseUseCase {
    private Repository<Course> courseRepository;


    public CourseUseCase(Repository<Course> courseRepository) {
    this.courseRepository = courseRepository;
}  


    protected void create(Course course) {
        courseRepository.create(course);
    }
    protected Course getById(String id) {
        return courseRepository.getById(id);
    }
    protected List<Course> getAll() {
        return courseRepository.getAll();
    }
    protected List<Course> getAll(OrderBy filter) {
        return courseRepository.getAll(filter);
    }
    protected void update(Course course) {
        courseRepository.update(course);
    }
    protected void delete(String id) {
        courseRepository.delete(id);
    }

    
}
