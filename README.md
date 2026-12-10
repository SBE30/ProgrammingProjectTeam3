# Student Grading System: JavaFX project structure (from the current Lucid UML)

Maven project, base package `com.grading`. Package names follow the folders drawn in the UML (models, repo, fileHandler, usecase, controller) plus what JavaFX needs.

```
student-grading-system/
├── pom.xml                          # javafx-controls, javafx-fxml, lombok (provided), javafx-maven-plugin
├── data/                            # CSV files, one per entity (created/filled by Seeder)
│   ├── students.csv  instructors.csv  administrators.csv
│   ├── courses.csv  student_semesters.csv  enrollments.csv  marks.csv
│   └── exams.csv  assignments.csv  projects.csv
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── com/grading/
    │       ├── Main.java                       # extends Application: init() builds AppConfig + seed(), start() shows Login
    │       │
    │       ├── config/                         # composition root (UML "Application wiring")
    │       │   ├── AppConfig.java
    │       │   └── Seeder.java
    │       │
    │       ├── models/                         # entities, all implement ICsvSerializable
    │       │   ├── User.java  Student.java  Instructor.java  Administrator.java
    │       │   ├── Course.java  StudentSemester.java  Enrollment.java  Mark.java
    │       │   ├── Assessment.java  Exam.java  Assignment.java  Project.java
    │       │   ├── enums/
    │       │   │   └── Role  Grade  Semester  Department  Title  EnrollmentStatus  AssessmentType
    │       │   └── results/                    # immutable read models (@Getter @AllArgsConstructor)
    │       │       └── CourseStatistics  Transcript  TranscriptLine
    │       │
    │       ├── dto/
    │       │   └── CreateStudentRequest.java
    │       │
    │       ├── fileHandler/
    │       │   ├── ICsvSerializable.java        # interface
    │       │   └── CsvFileHandler.java
    │       │
    │       ├── repo/
    │       │   ├── Repository.java             # interface Repository<T extends ICsvSerializable>
    │       │   └── CsvRepository.java
    │       │
    │       ├── usecase/                        # business layer
    │       │   ├── interfaces/
    │       │   │   ├── ILoginUseCase  IStudentUseCase  IInstructorUseCase  IAdministratorUseCase
    │       │   │   ├── ICourseUseCase  IStudentSemesterUseCase  IEnrollmentUseCase  IMarkUseCase
    │       │   │   ├── IExamUseCase  IAssignmentUseCase  IProjectUseCase
    │       │   │   ├── IAssignInstructorUseCase  IInstructorCoursesUseCase
    │       │   │   └── ITopStudentsUseCase  IAtRiskStudentsUseCase  ICourseStatisticsUseCase  ITranscriptUseCase
    │       │   ├── LoginUseCase  StudentUseCase  InstructorUseCase  AdministratorUseCase
    │       │   ├── CourseUseCase  StudentSemesterUseCase  EnrollmentUseCase  MarkUseCase
    │       │   ├── ExamUseCase  AssignmentUseCase  ProjectUseCase
    │       │   ├── AssignInstructorUseCase  InstructorCoursesUseCase
    │       │   └── TopStudentsUseCase  AtRiskStudentsUseCase  CourseStatisticsUseCase  TranscriptUseCase
    │       │
    │       ├── controller/                     # UML controllers (no JavaFX imports); 1st line = Session/Role check
    │       │   ├── AuthController  StudentController  InstructorController  AdministratorController
    │       │   ├── CourseController  CourseAssignmentController  EnrollmentController  MarkController
    │       │   └── ExamController  AssignmentController  ProjectController  ReportController
    │       │
    │       ├── security/
    │       │   └── Session.java                # currentUser, getRole(), isLoggedIn(), logout()
    │       │
    │       ├── exceptions/                     # all extend RuntimeException
    │       │   └── NotFoundException  InvalidMarkException  InvalidCredentialsException
    │       │       UnauthorizedException  DuplicateException  WithdrawalDeadlinePassedException
    │       │
    │       └── ui/                             # JavaFX only; talks to controller/ through AppConfig
    │           ├── SceneNavigator.java         # loads FXML, swaps scenes, sets controllerFactory
    │           ├── AlertHelper.java            # turns our exceptions into Alert dialogs
    │           └── viewcontroller/             # the @FXML classes, one per .fxml
    │               ├── LoginViewController
    │               ├── student/     StudentDashboardViewController  MyCoursesViewController
    │               │                MyMarksViewController  TranscriptViewController  RegisterCourseViewController
    │               ├── instructor/  InstructorDashboardViewController  CourseStudentsViewController
    │               │                AssessmentsViewController  MarkEntryViewController
    │               ├── admin/       AdminDashboardViewController  ManageStudentsViewController
    │               │                ManageInstructorsViewController  ManageAdministratorsViewController
    │               │                ManageCoursesViewController  AssignInstructorViewController
    │               └── report/      CourseStatisticsViewController  TopStudentsViewController  AtRiskViewController
    │
    └── resources/com/grading/
        ├── fxml/
        │   ├── login.fxml
        │   ├── student/     student-dashboard.fxml  my-courses.fxml  my-marks.fxml  transcript.fxml  register-course.fxml
        │   ├── instructor/  instructor-dashboard.fxml  course-students.fxml  assessments.fxml  mark-entry.fxml
        │   ├── admin/       admin-dashboard.fxml  manage-students.fxml  manage-instructors.fxml
        │   │                manage-administrators.fxml  manage-courses.fxml  assign-instructor.fxml
        │   └── report/      course-statistics.fxml  top-students.fxml  at-risk.fxml
        ├── css/
        │   └── app.css
        └── images/
            └── logo.png
```

## What each folder is for

- **config**: `AppConfig` builds one `CsvRepository<T>` per entity, the use cases and the UML controllers, and hands them out. `Seeder` fills the CSVs (10 students, 3 instructors, 3 courses, each course with 1 exam, 1 assignment, 1 project).
- **models**: the entities with Lombok `@Getter @Setter`. `enums` and `results` are kept apart so the entity folder stays clean.
- **dto**: input objects that are not entities (`CreateStudentRequest`).
- **fileHandler / repo**: CSV reading and writing, and the generic repository.
- **usecase**: business rules. Interfaces in `interfaces/`, implementations next to them.
- **controller**: the UML controllers. Each method starts with the Session/Role check and throws `UnauthorizedException`. No JavaFX code here, so they stay testable.
- **security**: `Session` (and you can move `Role` here if you prefer it next to Session).
- **exceptions**: the six custom runtime exceptions.
- **ui**: everything JavaFX. View-controllers only read form fields, call a UML controller, and show results or an alert. They never touch repositories or use cases directly.
- **resources**: FXML views, `app.css`, images. Folders mirror `ui/viewcontroller` so `SceneNavigator` can find them.

## module-info.java (what it needs to contain)

- `requires javafx.controls; requires javafx.fxml; requires static lombok;`
- `opens com.grading.ui.viewcontroller` (and each sub-package) `to javafx.fxml;` so `@FXML` injection works
- `opens com.grading.models to javafx.base;` (plus `models.results`) if you use `PropertyValueFactory` in TableViews
- `exports com.grading;` so the launcher can start `Main`

## Inconsistencies found in the UML

1. `AppConfig.mainController(): MainController` but there is no `MainController` class anywhere. Either drop it or make it the JavaFX `SceneNavigator`.
2. `CreateStudentRequest` is used by `IStudentUseCase`, `StudentUseCase` and `StudentController` but is never drawn.
3. `LoginUseCase` uses `Repository<User>`, but `User` is abstract and there is no users CSV. `CsvRepository` needs a `Supplier<T>` factory, which can't create an abstract `User`. Give LoginUseCase the three repos (student, instructor, administrator), or add a small `UserRepository` that searches all three.
4. `StudentSemesterUseCase` / `IStudentSemesterUseCase` exist, but there is no `StudentSemesterController` and no getter for one in `AppConfig`.
5. `Enrollment` has `studentSemesterId`, but `EnrollmentUseCase` has no `studentSemesterRepo`, so `register()` can't find or create the semester.
6. `MarkUseCase` has only `markRepo` and `enrollmentRepo`. To throw `InvalidMarkException` when a value exceeds `maxGrade`, it needs the exam, assignment and project repos (Mark.assessmentId can point into any of the three).
7. `maxGrade` appears twice: `Course.static final maxGrade = 100` and `Assessment.maxGrade`. Decide which one validation uses.
8. `Main.main()` says "new AppConfig(), seed()". With JavaFX, `main()` should only call `launch()`; do the wiring in `init()` or `start()`.
9. Naming: `StudentSemester.GPA` vs `Student.gpa`. `Student` is the only entity without `«@Getter @Setter»` and without an `id`/`@Setter(NONE)` line. The folder sketch says `fileHandeler` (typo).
10. Types: entities use `uuid` while every method signature uses `String` ids. Pick one (String is simplest for CSV).
11. `StudentController.withdrawFromCourse(courseId)` takes a courseId, but `IEnrollmentUseCase.withdraw(enrollmentId)` takes an enrollmentId, so the controller must look up the enrollment first. Fine, just be aware.

## Loading relations (`loadRelations()`)

Lists inside a model (for example `Student.studentSemesters`) are **not** saved in the CSV, only the ids are. To fill them, call `loadRelations()` on the object after you get it from a repository. It is never called automatically.

- `ICsvSerializable` declares `loadRelations()`. Every model implements it; models with no lists leave it empty (`Administrator`, `Mark`, `Exam`, `Assignment`, `Project`).
- All repositories are `public static final` fields in `RepositoryConfig`, so a model reads the repository it needs from there (for example `RepositoryConfig.semesters`).
- Each call clears the list first, then fills it by matching the id.
- It loads **one level only**. `student.loadRelations()` fills the semesters, but each semester's `enrollments` stay empty until you call `loadRelations()` on that semester.
- Only lists are loaded. Single objects such as `Enrollment.course` or `Course.instructor` are not, because loading both directions would loop forever.

| Model | List | Filled from | Matched by |
|---|---|---|---|
| `Student` | `studentSemesters` | `RepositoryConfig.semesters` | `StudentSemester.studentId` |
| `StudentSemester` | `enrollments` | `RepositoryConfig.enrollments` | `Enrollment.studentSemesterId` |
| `Enrollment` | `marks` | `RepositoryConfig.marks` | `Mark.enrollmentId` |
| `Course` | `projects`, `assignments`, `exams` | `RepositoryConfig.projects` / `assignments` / `exams` | `courseId` |
| `Course` | `enrollments` | `RepositoryConfig.enrollments` | `Enrollment.courseId` |
| `Instructor` | `courses` | `RepositoryConfig.courses` | `Course.instructorId` (skips courses with no instructor) |

Example:

```java
Student s = RepositoryConfig.students.getById(id);
s.loadRelations();                       // fills s.getStudentSemesters()
for (StudentSemester sem : s.getStudentSemesters()) {
    sem.loadRelations();                 // fills sem.getEnrollments()
}
```
