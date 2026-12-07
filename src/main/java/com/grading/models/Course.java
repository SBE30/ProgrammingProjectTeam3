import java.time.LocalDate;
import java.util.UUID;
import java.util.ArrayList;
public class Course{
    
 private UUID id = UUID.randomUUID();
 private String title;
 private String code;
 private UUID instructorId;
 private Instructor instructor; 
 private int credithours;
 private static final int maxGrade = 100;
 private LocalDate withdrawalDeadline ;
 private ArrayList<Assignment> assignments = new ArrayList<>();
 private ArrayList<Project> projects = new ArrayList<>();
 private ArrayList<Exam> exams=new ArrayList<>();
 private ArrayList<Enrollment> enrollments=new ArrayList<>();

public Course(String title ,String code,Instructor instructor,int credithours,UUID instructorId,LocalDate withdrawalDeadline){
    this.title=title;
    this.code=code;
    this.instructor=instructor;
    this.credithours=credithours;
    this.instructorId=instructorId;
    this.withdrawalDeadline=withdrawalDeadline;

 }
 
 
 public void setTitle(String title){
    this.title=title;
 }
 
 public void setCode(String code){
    this.code=code;
 }
 
 public void setInstructor(Instructor instructor){
    this.instructor=instructor;
 }
public void setInstructorId(String instructorId){
    this.instructorId=instructorId;
 }
public void setCredithours(int credithours){
    this.credithours=credithours;
 }
public void setWithdrawalDeadline(LocalDate withdrawalDeadline){
    this.withdrawalDeadline=withdrawalDeadline;
 }

 public UUID getId() {
    return id;
}

public String getTitle() {
    return title;
}

public String getCode() {
    return code;
}

public Instructor getInstructor() {
    return instructor;
}
public UUID getInstructorId() {
    return instructorId;
}

public int getCreditHours() {
    return credithours;
}

public LocalDate getWithdrawalDeadline() {
    return withdrawalDeadline;
}
public static int getMaxGrade() {
        return maxGrade;
    }





}  