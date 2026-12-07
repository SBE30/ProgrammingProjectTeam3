import java.util.UUID;
public abstract class Assessment{
    protected UUID id= UUID.randomUUID();
    protected UUID courseId;
    protected Course course;
    protected int maxGrade;

Assessment(UUID courseId,Course course){
        this.courseId=courseId;
        this.course=course;
    }

    public void setCourseId(UUID courseId) {
        this.courseId = courseId;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public void setMaxGrade(int maxGrade) {
        this.maxGrade = maxGrade;
    }

     public UUID getId() {
        return id;
    }

    public UUID getCourseId() {
        return courseId;
    }

    public Course getCourse() {
        return course;
    }

    public int getMaxGrade() {
        return maxGrade;
    }

    public abstract AssessmentType gettype()  ;

}