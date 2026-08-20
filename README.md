# 🎓 Student Management System (SMS) in Java

A comprehensive, production-ready Student Management System written in Java (JDK 22 compatible). Designed with clean Object-Oriented Programming (OOP) principles, layered architecture, thread-safe repositories, automatic CSV persistence, and an interactive console user interface with formatted tables.

---

## 🌟 Key Features

- **🧑‍🎓 Student Profile Management (CRUD)**:
  - Register new students with automatic validation (Email, Phone, Year, Status).
  - Search students by ID, Name, Department, or Status.
  - Sort students by Name (A-Z), ID, Cumulative GPA, or Enrollment Year.
  - Update and delete student profiles.

- **📚 Course Administration & Capacity Controls**:
  - Add, update, view, and delete courses.
  - Credit hours and max capacity management.
  - View real-time course rosters (enrolled students and current capacity).

- **📝 Course Enrollment & Grading**:
  - Safe student enrollment with duplicate semester prevention and course capacity limits.
  - Drop courses per student.
  - Assign letter grades (`A+`, `A`, `A-`, `B+`, `B`, `B-`, `C+`, `C`, `D`, `F`, `IP`).

- **📊 4.0 Scale GPA & CGPA Engine**:
  - Automatically calculates weighted Cumulative GPA (CGPA) based on course credit hours.
  - Tracks total earned credits.
  - Instant official Academic Transcript / Report Card generation.

- **🏆 Analytics & Honors**:
  - Dean's List (Top performing students ranked by CGPA).
  - Department-wise average GPA analysis.
  - Institutional summary statistics (Total students, active/graduated ratio, total enrollments).

- **💾 Data Persistence & File Export**:
  - Automatically saves and loads all data to/from CSV files in `data/`.
  - Auto-seeds realistic demo students, courses, and grades on first run.
  - Export student transcripts to text files (`.txt`).
  - Export student summaries to CSV (`.csv`).

---

## 🏗️ Architecture & Project Structure

```
StudentManagementSystem/
├── src/
│   └── com/
│       └── sms/
│           ├── Main.java                        # Application entry point & shutdown hooks
│           ├── StudentManagementSystemTest.java # 30 automated test cases
│           ├── model/
│           │   ├── Person.java                  # Abstract base entity
│           │   ├── Student.java                 # Student entity with GPA calculations
│           │   ├── Course.java                  # Course entity with capacity tracking
│           │   ├── Enrollment.java              # Enrollment linking Student and Course
│           │   ├── Grade.java                   # 4.0 scale Grade enum (A+=4.0 ... F=0.0)
│           │   ├── Department.java              # Academic departments enum
│           │   └── StudentStatus.java           # ACTIVE, GRADUATED, SUSPENDED, etc.
│           ├── repository/
│           │   ├── StudentRepository.java       # Student data access interface
│           │   ├── CourseRepository.java        # Course data access interface
│           │   ├── InMemoryStudentRepository.java # Thread-safe concurrent storage
│           │   ├── InMemoryCourseRepository.java  # Thread-safe concurrent storage
│           │   └── FileStorageService.java      # CSV data reader/writer & seed engine
│           ├── service/
│           │   ├── StudentService.java          # Student business rules & validations
│           │   ├── CourseService.java           # Course management & enrollment rules
│           │   └── AnalyticsService.java        # GPA computation, Dean's List, transcripts
│           ├── ui/
│           │   ├── ConsoleUI.java               # Interactive console dashboard & menus
│           │   ├── TablePrinter.java            # ASCII table rendering utility
│           │   └── InputValidator.java          # Safe console input parser
│           └── util/
│               ├── ValidationUtils.java         # Email, phone, code regex validators
│               └── Constants.java               # System configuration constants
├── data/                                        # Persistent CSV files
│   ├── students.csv
│   ├── courses.csv
│   └── enrollments.csv
├── run.bat                                      # Batch script to compile and run
├── test.bat                                     # Batch script to run automated test suite
└── README.md                                    # Documentation
```

---

## 🚀 How to Compile and Run

### Option 1: Using Batch Scripts (Windows)
- **Run the Application**:
  ```cmd
  run.bat
  ```
- **Run the Automated Tests**:
  ```cmd
  test.bat
  ```

### Option 2: Using Standard Java Commands
- **Compile**:
  ```powershell
  $files = (Get-ChildItem -Recurse -Filter *.java src).FullName; javac -d bin -sourcepath src $files
  ```
- **Run Application**:
  ```powershell
  java -cp bin com.sms.Main
  ```
- **Run Test Suite**:
  ```powershell
  java -cp bin com.sms.StudentManagementSystemTest
  ```

---

## 📈 Grading Scale (4.0 Standard)

| Letter Grade | Grade Points | Score Range | Description |
| :--- | :--- | :--- | :--- |
| **A+** | 4.0 | 95 – 100 | Outstanding |
| **A** | 4.0 | 90 – 94 | Excellent |
| **A-** | 3.7 | 85 – 89 | Very Good |
| **B+** | 3.3 | 80 – 84 | Good |
| **B** | 3.0 | 75 – 79 | Above Average |
| **B-** | 2.7 | 70 – 74 | Average |
| **C+** | 2.3 | 65 – 69 | Below Average |
| **C** | 2.0 | 60 – 64 | Satisfactory |
| **D** | 1.0 | 50 – 59 | Pass |
| **F** | 0.0 | 0 – 49 | Fail |
| **IP** | N/A | - | In Progress |

$$\text{CGPA} = \frac{\sum (\text{Course Grade Points} \times \text{Course Credit Hours})}{\sum \text{Total Graded Credit Hours}}$$
