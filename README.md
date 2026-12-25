# Dava: Student Grading System

**Team 3** · SBEG107 Object-Oriented Programming · SBME Department · Fall 2026/2027

Dava is a Java desktop application that lets a department manage its students, instructors and courses, record marks, calculate grades and GPA, and view course statistics. Each user signs in and gets a screen built for their role: administrator, instructor or student.

![Login screen](docs/screenshots/1_Login.png)

## Contents

1. [At a glance](#1-at-a-glance)
2. [Who uses it](#2-who-uses-it)
3. [Running the application](#3-running-the-application)
4. [A tour of the screens](#4-a-tour-of-the-screens)
5. [How grading works](#5-how-grading-works)
6. [Architecture](#6-architecture)
7. [Domain model](#7-domain-model)
8. [Use cases](#8-use-cases)
9. [Controllers and access control](#9-controllers-and-access-control)
10. [Data storage](#10-data-storage)
11. [Error handling](#11-error-handling)
12. [OOP principles](#12-oop-principles)
13. [How it meets the project statement](#13-how-it-meets-the-project-statement)

## 1. At a glance

| | |
|---|---|
| **Type** | Desktop application with a graphical interface |
| **Language** | Java 21 (compile target) |
| **Interface** | JavaFX 21.0.13, FXML and CSS, with light and dark mode |
| **Storage** | 10 CSV files, one per entity |
| **Security** | BCrypt password hashing (jBCrypt 0.4), login session, role checks |
| **Build** | Maven, with Lombok 1.18.48 to generate getters, setters and constructors |
| **Distribution** | `Dava.exe`, a Windows build that includes its own Java runtime |
| **Sample data** | 2,000 students, 50 instructors, 50 courses, 3 administrators |

## 2. Who uses it

| Role | What they can do |
|---|---|
| **Administrator** | Add, edit and delete students, instructors, administrators and courses. Assign instructors to courses. Open semesters, enroll students and change enrollment status. View any transcript and all reports. |
| **Instructor** | See the courses they teach and the students in them. Create exams, assignments and projects. Add, edit and delete marks. View reports for their courses. |
| **Student** | See their ID, courses, marks and GPA. Register for a course, or withdraw before the deadline. View their transcript and edit their name, phone and department. |

## 3. Running the application

**Windows executable:** [download Dava](https://drive.google.com/file/d/1aLtuPE43QdOZyNT3qRBAaeSwm3UlJnrB/view?usp=sharing) and run `Dava.exe`. Java does not need to be installed. Keep the `app`, `runtime` and `data` folders beside it.

**From source:** with JDK 21 or later and Maven installed, run this from the project folder (the one with `pom.xml`):

```
mvn clean javafx:run
```

If there are no administrators in the data folder, the application creates the sample data when it starts.

**Demo accounts** (the login screen has a *Fill* button for each):

| Role | Email | Password |
|---|---|---|
| Administrator | `admin@dava.edu` | `admin123` |
| Instructor | `instructor1@dava.edu` | `instructor123` |
| Student | `student1@dava.edu` | `student123` |

## 4. A tour of the screens

The figures in the screenshots differ slightly from the sample data because records were changed while testing.

### Administrator

![Administrator dashboard](docs/screenshots/2_Admin_Dashboard.png)

Cards at the top show total students, active courses and the at-risk count. The sidebar opens six sections:

- **Students:** search, filter by department, sort by GPA or name, add, update and delete. Shortcuts open a semester, enroll a student or show a transcript.
- **Instructors** and **Administrators:** manage staff accounts.
- **Courses:** set the code, title, credit hours and withdrawal deadline, and assign or unassign an instructor.
- **Semesters & Enrollments:** select a semester to see its enrollments, and change an enrollment's status.
- **Reports & Analytics:** see below.

### Instructor

![Instructor dashboard](docs/screenshots/3_Instructor_Dashboard.png)

The instructor picks a course in the sidebar, then a student, to see and edit that student's marks. A separate section manages the course's assessments.

### Student

![Student dashboard](docs/screenshots/4_Student_Dashboard.png)

Cards show GPA, credit hours, number of courses and student ID. Selecting a course shows its exam, assignment and project marks. Other sections hold the transcript and profile.

### Reports

Administrators and instructors share one reports view:

- **Course statistics:** number of students, average, highest, lowest, pass rate, and the grade distribution as a bar chart and a text histogram.
- **Top students:** the best *N* in a course. Administrators can also rank all students by GPA.
- **At-risk students:** course grades below a chosen threshold, 60 by default. Administrators can check all courses at once.

## 5. How grading works

1. Each course has exams, assignments and projects, and each has its own maximum grade. In the sample data these are 50, 20 and 30, for a total of 100.
2. An instructor records a mark, which must be between 0 and that assessment's maximum.
3. The student's course grade is the **sum of their marks** and updates whenever a mark changes.
4. The course grade is converted to a letter:

| Grade from | Letter | Points | | Grade from | Letter | Points |
|---|---|---|---|---|---|---|
| 97 | A+ | 4.0 | | 73 | C+ | 2.3 |
| 93 | A | 4.0 | | 70 | C | 2.0 |
| 89 | A- | 3.7 | | 67 | C- | 1.7 |
| 84 | B+ | 3.3 | | 64 | D+ | 1.3 |
| 80 | B | 3.0 | | 60 | D | 1.0 |
| 76 | B- | 2.7 | | Below 60 | F | 0.0 |

The code and screens write these as `AP`, `A`, `AM`, `BP` and so on.

5. **GPA = sum of (points × credit hours) ÷ sum of credit hours**, using completed courses only. A failed course counts in the GPA but earns no credit hours.

**Enrollment status.** A new enrollment is `ACTIVE`. The student can withdraw until the course's deadline, which makes it `WITHDRAWN`. An administrator marks it `COMPLETED`, and it then counts in the GPA and appears on the transcript.

**Registration rules.** A student cannot register twice for the same course unless they withdrew from it, and an administrator must first have opened the current semester for them.

## 6. Architecture

The code is split into layers. Each layer has one job, so the interface never touches files and the business rules never depend on JavaFX.

```mermaid
flowchart TD
    UI["User interface<br/>ui, FXML, CSS"] --> C["Controllers<br/>check login, role and ownership"]
    C --> U["Use cases and GpaService<br/>business rules"]
    U --> R["Repository&lt;T&gt;<br/>find, add, update, delete"]
    R --> F["CsvFileHandler<br/>read and write CSV"]
    F --> D[("data/*.csv")]
```

| Package (`com.grading.…`) | Responsibility |
|---|---|
| `ui` | Screens, navigation (`SceneNavigator`), dialogs (`AlertHelper`) and searchable dropdowns |
| `controller` | 13 controllers that check permissions, then call a use case |
| `security` | `Session`, which holds the signed-in user |
| `usecase` | 17 use cases, each behind an interface |
| `services` | `GpaService`, for letter grades and GPA |
| `dto` | Objects that carry input, filters, sort options and report results |
| `models` | The entities and enums |
| `repo` | The generic `IRepository<T>` and `Repository<T>` |
| `fileHandler` | `CsvFileHandler`, the only class that reads and writes CSV rows |
| `config` | Creates and connects the objects, and seeds the sample data |
| `exceptions` | Six custom exceptions |

**Example: an instructor adds a mark**

1. `InstructorDashboardController` reads the form and calls `MarkController.create`.
2. `MarkController` checks that the user is an instructor who teaches that course.
3. `MarkUseCase` checks that the assessment exists, has no mark yet for this student, and that the grade is in range.
4. `Repository<Mark>` saves the mark, and the course grade is recalculated.
5. If the course is already completed, `GpaService` also updates the student's GPA.

## 7. Domain model

```mermaid
classDiagram
    class User { <<abstract>> }
    class Assessment { <<abstract>> +getType() }
    User <|-- Student
    User <|-- Instructor
    User <|-- Administrator
    Assessment <|-- Exam
    Assessment <|-- Assignment
    Assessment <|-- Project
    Instructor "0..1" --> "*" Course : teaches
    Course "1" --> "*" Assessment : has
    Student "1" --> "*" StudentSemester
    StudentSemester "1" --> "*" Enrollment
    Course "1" --> "*" Enrollment
    Enrollment "1" --> "*" Mark
    Mark "*" --> "1" Assessment : for
```

| Entity | Main attributes |
|---|---|
| `User` (abstract) | id, name, email, password, phone, role |
| `Student` | department, payment code, GPA, credit hours |
| `Instructor` | title, department, courses |
| `Administrator` | those of `User` |
| `Course` | code, title, instructor, credit hours, withdrawal deadline |
| `Assessment` (abstract) | course, title, maximum grade |
| `StudentSemester` | student, year, semester, GPA, credit hours |
| `Enrollment` | student, course, semester, registration date, status, grade |
| `Mark` | enrollment, assessment, assessment type, grade |

The enums are `Role`, `Department`, `Title`, `Semester`, `EnrollmentStatus`, `AssessmentType` and `Grade`. The full class diagram is in [UML_Team3.pdf](docs/UML_Team3.pdf). It shows the original design, so some names differ from the final code.

## 8. Use cases

| Area | Use cases | Purpose |
|---|---|---|
| **Sign-in** | `Auth` | Check the email and password, start and end the session |
| **People** | `Student`, `Instructor`, `Administrator` | Manage accounts, with unique emails within each account type |
| **Courses** | `Course`, `AssignInstructor`, `InstructorCourses` | Manage courses, who teaches them and who attends |
| **Enrollment** | `Enrollment`, `StudentSemester` | Register, withdraw and manage semesters |
| **Assessment** | `Exam`, `Assignment`, `Project`, `Mark` | Define assessments and record marks |
| **Reports** | `CourseStatistics`, `TopStudents`, `AtRiskStudents`, `Transcript` | Read-only calculations |

Each class is named with the suffix `UseCase` and implements a matching interface, for example `MarkUseCase` and `IMarkUseCase`.

## 9. Controllers and access control

Controller methods that need a signed-in user check the session and role first, and throw `UnauthorizedException` if the action is not allowed.

| Controller | Administrator | Instructor | Student |
|---|---|---|---|
| `AuthController` | Sign in and out | Sign in and out | Sign in and out |
| `StudentController` | Manage all | – | Own profile, courses, transcript |
| `InstructorController` | Manage all | Own profile, courses, students | – |
| `AdministratorController` | Manage all | – | – |
| `CourseController` | Manage all | View | View |
| `CourseAssignmentController` | Assign and unassign | – | – |
| `StudentSemesterController` | Manage all | – | View own |
| `EnrollmentController` | Manage all | View | Register, withdraw and view own |
| `ExamController`, `AssignmentController`, `ProjectController` | – | Manage for own courses | – |
| `MarkController` | View and delete | Manage for own courses | – |
| `ReportController` | All reports | Course reports | Own transcript |

Students see their marks through their own enrollments, so they do not need `MarkController`.

## 10. Data storage

Data is saved to CSV files in the `data` folder as soon as it changes, so it is still there after a restart.

| File | Sample records | | File | Sample records |
|---|---|---|---|---|
| `students.csv` | 2,000 | | `exams.csv` | 50 |
| `instructors.csv` | 50 | | `assignments.csv` | 50 |
| `administrators.csv` | 3 | | `projects.csv` | 50 |
| `courses.csv` | 50 | | `enrollments.csv` | 6,000 |
| `student_semesters.csv` | 2,000 | | `marks.csv` | 18,000 |

One generic class, `Repository<T>`, handles every file. Each entity implements `ICsvSerializable`, which tells the repository how to turn it into a row and back. Records refer to each other by ID, and `loadRelations()` loads the linked objects when they are needed.

`loadRelations()` is never called automatically, and it loads one level only:

```java
Student s = RepositoryConfig.students.getById(id);
s.loadRelations();                       // fills semesters and enrollments
for (StudentSemester sem : s.getStudentSemesters()) {
    sem.loadRelations();                 // fills that semester's enrollments
}
```

## 11. Error handling

The screens catch errors and show a clear message instead of crashing.

| Exception | When it is used |
|---|---|
| `InvalidCredentialsException` | Wrong email or password |
| `UnauthorizedException` | The user's role does not allow the action |
| `NotFoundException` | A student, course or other record does not exist |
| `InvalidMarkException` | A mark is below 0 or above the maximum |
| `WithdrawalDeadlinePassedException` | Withdrawing after the deadline |
| `DuplicateException` | Defined for duplicates. Duplicate checks currently throw Java's `IllegalArgumentException`. |

Typing text where a number is expected also shows a validation message.

## 12. OOP principles

| Principle | Example in Dava |
|---|---|
| **Abstraction** | `User` and `Assessment` are abstract classes. Use cases and repositories are used through interfaces. |
| **Inheritance** | `Student`, `Instructor` and `Administrator` extend `User`. `Exam`, `Assignment` and `Project` extend `Assessment`. |
| **Encapsulation** | Fields are private or protected. IDs, roles and calculated course grades have no public setter. |
| **Overriding** | Each assessment overrides `getType()`, and each entity has its own `toCsvRow()` and `fromCsvRow()`. |
| **Overloading** | `getAll()` and `getAll(filter, orderBy)`; `getTopStudents(n)` and `getTopStudents(courseId, n)`. |
| **Generics** | One `Repository<T>` stores all ten entity types. |

## 13. How it meets the project statement

| Requirement | In Dava |
|---|---|
| `Person` base class | `User` |
| `getRole()` in each person type | `role` is stored in `User` and set by each subclass. Method overriding is shown by `Assessment.getType()`. |
| `GradingSystem` class | Split into focused use cases, repositories and `GpaService` |
| `recordMark()` | `MarkUseCase.create()` and `update()` |
| `getStudentTranscript()` | `TranscriptUseCase.getTranscript()` |
| `getCourseStatistics()` | `CourseStatisticsUseCase.getStatistics()` |
| `getTopStudents()` | `TopStudentsUseCase.getTopStudents()` |
| `getStudentsAtRisk()`, grade 50 or less | `AtRiskStudentsUseCase.getAtRisk()`, grade below an adjustable threshold |
| `StudentNotFoundException`, `CourseNotFoundException` | One `NotFoundException` that names the missing record |
| Console menu | Replaced by the graphical interface |
| At least 10 students, 3 instructors, 3 courses | 2,000 students, 50 instructors, 50 courses |

**Bonus features completed**

- Withdrawal deadline for each course
- Saving and loading data with CSV files
- Sorting students by GPA or name with `Comparator`
- Text histogram of the grade distribution, plus a bar chart
- Graphical interface
- Windows executable
