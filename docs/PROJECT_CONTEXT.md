# School Information Management System (SIMS)

Android Mobile Application, Project Report

## 1. Introduction

Schools handle daily administrative work such as taking attendance, keeping student and class records, and producing reports. In many schools this is done with paper, spreadsheets and chat messages, and the same information is often typed more than once.

SIMS is an Android application that lets teachers and administrators manage students, classes and daily attendance from a phone, and produces simple attendance reports. It is a prototype built with fictional data. It does not replace government education platforms and does not connect to them.

**Problems we are addressing** (to be confirmed through interviews, see below):

- Attendance is recorded on paper or in spreadsheets and re-entered later.
- Student and class information is scattered across several files.
- Producing an attendance summary takes manual counting.

**Interview findings:** Added after the interview. Questions prepared: how attendance is taken and recorded today, how long it takes per class, what errors or lost records occur, how the monthly summary is produced, and what a phone app would need to do to be useful.

**Scope.** The prototype covers four things: login with roles, student and class management, attendance marking, and one attendance report. Everything else is listed under Future Improvement.

## 2. Planning

### 2.1 Objective

Build a working Android prototype that lets a teacher mark attendance for a class in under a minute and lets an administrator view attendance summaries, with data stored through a backend API and a database.

### 2.2 Requirements

**Functional requirements**

- FR1: Users log in with a username and password. Roles: Administrator and Teacher.
- FR2: Administrators create, edit and delete classes and students, and assign students to classes.
- FR3: Administrators create teacher accounts and assign teachers to classes.
- FR4: Teachers view their assigned classes and mark each student present, absent or late for a given date.
- FR5: Teachers can edit attendance for the same day.
- FR6: Administrators and teachers can view an attendance summary per class and per student for a date range.

**Non-functional requirements**

- Role-based access: teachers only see their own classes.
- Passwords are stored hashed and the API requires a token.
- Previously loaded data can be viewed offline (read-only cache).
- Only fictional data is used in the prototype.

### 2.3 Domain

School administration (education sector), with teachers and administrative staff as users.

### 2.4 Constraints

- Fixed semester deadline and a small team.
- No access to real school data or government APIs, so the data is fictional.
- Android only, written in Kotlin.
- Must work on low-end phones and unreliable connections.

### 2.5 Task assignment and duration

Durations are in weeks and should be adjusted to the actual deadline.

| Task                                                 | Owner          | Duration    |
| ---------------------------------------------------- | -------------- | ----------- |
| Requirements, interviews, report introduction        | All            | Week 1      |
| DFD and database diagram                             | Candy          | Week 1 to 2 |
| Figma UI design (all screens)                        | \[Teammate B\] | Week 1 to 2 |
| GitLab repository, branching rules, project skeleton | Candy          | Week 2      |
| Go REST API and PostgreSQL schema                    | Candy          | Week 2 to 5 |
| Android data layer (Retrofit, Room, repositories)    | Candy          | Week 3 to 5 |
| Login, student and class screens (Compose)           | \[Teammate A\] | Week 3 to 5 |
| Attendance and report screens (Compose)              | \[Teammate B\] | Week 3 to 6 |
| Integration and testing                              | All            | Week 6 to 7 |
| Final report, screenshots, conclusion                | All            | Week 7      |

## 3. Design

### 3.1 Development process

The project follows an iterative process: discovery, requirements analysis, system design, prototype development, testing and evaluation. Highest-priority modules (login, attendance) are built first, then students and classes, then the report. Each feature is developed on its own Git branch and merged after review.

### 3.2 Architecture

Android app (Kotlin, Jetpack Compose) → REST API (Go) → PostgreSQL database. The app follows MVVM: screens observe a ViewModel, which calls a repository, which uses Retrofit for the network and Room for the local cache.

### 3.3 Data flow diagram

**Level 0 (context diagram)**

| Element       | Type            | Data in                                     | Data out                          |
| ------------- | --------------- | ------------------------------------------- | --------------------------------- |
| Administrator | External entity | Class and student details, teacher accounts | Reports, class lists              |
| Teacher       | External entity | Attendance marks                            | Class rosters, attendance history |
| SIMS          | Process         | Login, records, attendance                  | Reports, confirmations            |

**Level 1 processes**

1. Authenticate user: credentials in, token and role out (reads the Users store).
2. Manage classes and students: admin input in, records out (reads and writes the Classes, Students and Enrollments stores).
3. Record attendance: teacher input in, saved attendance out (reads the Enrollments store, writes the Attendance store).
4. Generate report: date range and class in, summary out (reads the Attendance store).

**Data stores:** Users, Classes, Students, Enrollments, Attendance.

_Draw the diagram from these tables in draw.io or Figma and insert the image here._

### 3.4 Database design (ERD)

| Table               | Fields                                                                                      |
| ------------------- | ------------------------------------------------------------------------------------------- |
| users               | id (PK), username, password\_hash, role (admin or teacher), full\_name                      |
| classes             | id (PK), name, grade, teacher\_id (FK users)                                                |
| students            | id (PK), student\_code, full\_name, gender, date\_of\_birth                                 |
| enrollments         | id (PK), student\_id (FK), class\_id (FK)                                                   |
| attendance\_records | id (PK), enrollment\_id (FK), date, status (present, absent or late), marked\_by (FK users) |

**Relationships:** one teacher has many classes. A student and a class are linked many-to-many through enrollments. Each enrollment has many attendance records, one per date. A unique constraint on (enrollment\_id, date) prevents duplicate marks.

### 3.5 API endpoints

| Method            | Endpoint                 | Purpose                                    | Role    |
| ----------------- | ------------------------ | ------------------------------------------ | ------- |
| POST              | /auth/login              | Log in, receive token                      | All     |
| GET               | /classes                 | List classes (teachers see only their own) | All     |
| POST, PUT, DELETE | /classes                 | Manage classes                             | Admin   |
| GET               | /classes/{id}/students   | Class roster                               | All     |
| POST, PUT, DELETE | /students                | Manage students                            | Admin   |
| POST              | /classes/{id}/attendance | Submit attendance for a date               | Teacher |
| GET               | /reports/attendance      | Summary by class, student and date range   | All     |

## 4. UI Design

The interface is designed in Figma as a clickable flow. The Figma link and screenshots are added here once the design is published.

**Screens**

1. Login
2. Home or class list
3. Student list (per class, with add and edit for admins)
4. Mark attendance (student rows with present, absent and late toggles and a save button)
5. Attendance report (class picker, date range, summary table)
6. Admin: manage classes and students

**Flow:** Login → Class list → Mark attendance → Save, and Login → Report for administrators. Design principles are large touch targets, one primary action per screen, and a clear offline indicator.

**Screen specifications**

| Screen                      | Used by           | Main elements                                                                                                  | Actions              |
| --------------------------- | ----------------- | -------------------------------------------------------------------------------------------------------------- | -------------------- |
| Login                       | All               | Username, password, login button, error message                                                                | Log in               |
| Class list                  | All               | Cards with class name, grade, student count, today's attendance status                                         | Open a class         |
| Student list                | All (edit: admin) | Class roster, search box, add button for admins                                                                | View, add, edit      |
| Mark attendance             | Teacher           | Date picker, one row per student with Present, Absent and Late toggles, mark-all-present shortcut, save button | Save attendance      |
| Attendance report           | All               | Class picker, date range, table of present, absent and late counts and attendance percentage per student       | View summary         |
| Manage classes and students | Admin             | Forms to create or edit a class or student, teacher assignment, enrollment                                     | Create, edit, delete |

## 5. Version Control

The project uses GitLab with one repository containing the Android app, the backend and the documentation.

- The main branch is protected and changes enter only through merge requests.
- Each task uses a feature branch named feature/\<short-name>, for example feature/attendance-screen.
- Commit messages are short and descriptive.
- Each merge request is reviewed by another member where possible.
- Each member's work is visible in the commit history.

## 6. Implementation

- **Android:** Kotlin, Jetpack Compose, ViewModel, Retrofit for API calls, Room for the offline cache.
- **Backend:** Go REST API with token-based authentication and role checks.
- **Database:** PostgreSQL, run with Docker Compose for local development.
- **Testing:** manual test cases per module and API tests with fictional seed data.

## 7. Content of the Project

Each module is described below with its rules. Screenshots from the running app are placed next to each module once it is built.

- **Authentication:** login, token storage, role-based screens.
- **Class and student management:** create, edit, delete and assign students to classes.
- **Attendance:** mark and edit attendance per class per day.
- **Report:** attendance summary per class and per student for a date range.

**Business rules**

- A teacher can open and mark only the classes assigned to them; the API enforces this, not just the screens.
- Attendance is stored per student, per class, per date, and only one record can exist for that combination.
- Late counts as present when the attendance percentage is calculated: (present + late) divided by days marked.
- A class or student that already has attendance records cannot be deleted, so history stays intact.

**Sample fictional data used in the prototype**

| Class     | Teacher    | Students                             |
| --------- | ---------- | ------------------------------------ |
| Grade 10A | Ms. Dara   | Sokha Chan, Vichea Sok, Sreymom Heng |
| Grade 10B | Mr. Vanna  | Rithy Kim, Dalin Ouk                 |
| Grade 11A | Ms. Sophea | Bopha Lim, Sovann Mao                |

**Planned test cases**

| ID  | Test                                                     | Expected result                                                             |
| --- | -------------------------------------------------------- | --------------------------------------------------------------------------- |
| TC1 | Teacher logs in with valid credentials                   | Class list shows only the teacher's own classes                             |
| TC2 | Login with a wrong password                              | Error message shown and no token issued                                     |
| TC3 | Teacher requests another teacher's class through the API | Request is rejected with 403                                                |
| TC4 | Mark all students present and save                       | One record per enrolled student is stored                                   |
| TC5 | Edit attendance for the same day                         | Existing records are updated and no duplicates appear                       |
| TC6 | Admin adds a student and assigns a class                 | Student appears in that class roster                                        |
| TC7 | Report for a date range                                  | Counts match the stored attendance records                                  |
| TC8 | Open the app offline after a successful load             | Cached classes and rosters are visible and saving is disabled with a banner |

## 8. Issues

Anticipated issues are listed first with the planned fix. Replace or extend them with the problems the team actually meets, including the real cause and solution.

| Anticipated issue                                 | Likely cause                            | Planned solution                                                           |
| ------------------------------------------------- | --------------------------------------- | -------------------------------------------------------------------------- |
| App cannot reach the API from the emulator        | localhost points to the emulator itself | Use 10.0.2.2 for the emulator or the laptop's LAN address for a real phone |
| Duplicate attendance for the same student and day | Saving twice or editing after saving    | Unique constraint on enrollment and date, and update the existing record   |
| A teacher sees another teacher's class            | Access checked only in the UI           | Check the teacher and class relationship in the API on every request       |
| Attendance lost when the connection drops         | Request fails mid-save                  | Keep unsent marks locally, retry, and show sync status                     |
| Merge conflicts in shared files                   | Several people editing the same screens | Feature branches, small merge requests, merge to main often                |
| Uneven progress between members                   | Tasks depend on each other              | Agree the API contract early and hold a short weekly checkpoint            |

## 9. Future Improvement

- Staff management and teacher schedules.
- Asset management for school computers and equipment.
- Announcements and notifications.
- Offline-first attendance with background sync.
- Audit logs for important changes.
- Export reports to PDF or Excel.
- Integration with authorized government education platforms, if API access and permission become available.

## 10. Conclusion

SIMS demonstrates a simple school administration workflow on Android: login with roles, class and student management, daily attendance and an attendance report, backed by a REST API and a relational database. The prototype uses fictional data and a deliberately small scope so it can be completed and tested. The project covers the full development cycle: requirements, data modelling, API design, UI design in Figma, collaborative Git workflow and Android implementation in Kotlin. Work beyond the prototype is listed under Future Improvement.
