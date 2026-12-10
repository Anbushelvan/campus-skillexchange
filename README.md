# Campus Skill Exchange 🎓⚡
> **Peer-to-Peer Student Learning & Skill Swap Platform**  
> Tailored for HCL 2027 Fresher Technical Interview Demonstration

[![Java](https://img.shields.io/badge/Java-25%20LTS-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Database](https://img.shields.io/badge/MySQL-8.x-blue.svg)](https://www.mysql.com/)
[![Thymeleaf](https://img.shields.io/badge/Frontend-Thymeleaf%20%2B%20CSS-005F0F.svg)](https://www.thymeleaf.org/)

---

## 1. Project Overview & Problem Statement

### The Problem
In college campuses, students frequently struggle to find specialized help for programming languages, database design, and web development. While Student A is proficient in Java and SQL but wants to learn React, Student B excels in React and needs guidance in Java. Traditional tutoring is costly, and group study chats lack structure, tracking, and accountability.

### The Solution: Campus Skill Exchange
**Campus Skill Exchange** is a student-to-student skill barter platform. Students create profiles specifying skills they can **teach** and skills they want to **learn**. The system automatically detects potential learning partners, highlights **Mutual Skill Matches**, enables sending exchange requests, facilitates scheduling learning sessions, and tracks peer credibility via star ratings and reviews.

---

## 2. Key Features

1. **Student Authentication & Profiles**:
   - Clean registration with Name, Campus Email, Department, Year, and Bio.
   - Lightweight, session-based authentication (beginner-friendly to explain in interviews).
2. **Skill Catalog Management**:
   - Pre-populated catalog of 24 technical, creative, data, and professional skills (Java, Python, SQL, React, Docker, Figma, and more).
   - Add/remove skills you can teach and skills you want to learn.
   - Built-in duplicate prevention using Java `Set` collections.
3. **Smart Skill Matching Algorithm**:
   - **One-Way Match**: Identifies peers who teach skills you want to learn.
   - **Two-Way Mutual Match**: Flags reciprocal matches where you teach what they want, and they teach what you want!
   - Highlighted with a special **"✨ Mutual Skill Match"** badge.
4. **Skill Search Module**:
   - Instant search by skill name (e.g. "Java", "SQL") or student name/department.
   - Displays student cards with ratings, teaching/learning tags, and direct request buttons.
5. **Exchange Request Proposals**:
   - Send requests proposing: *What you want to learn* $\leftrightarrow$ *What you will teach in return*.
   - Accept or Reject incoming requests with real-time status badges (`PENDING`, `ACCEPTED`, `REJECTED`).
   - Validations prevent self-requests and duplicate pending proposals.
6. **Session Scheduling & Lifecycle**:
   - Schedule confirmed sessions with Date, Time, Meeting Type (`ONLINE` / `OFFLINE`), and meeting links/notes.
   - Life-cycle tracking: `SCHEDULED` $\rightarrow$ `COMPLETED` or `CANCELLED`.
7. **Peer Feedback & 5-Star Ratings**:
   - Submit 1–5 star ratings and reviews after completing a session.
   - Average rating is automatically aggregated and displayed on student profiles and search results.
   - Prevents duplicate feedback for the same session.

---

## 3. Technology Stack

| Layer | Technology | Rationale for Interview |
| :--- | :--- | :--- |
| **Backend Language** | Java 25 (LTS) | Clean OOP principles, Collections, Streams, Strong typing |
| **Framework** | Spring Boot 3.5.16 | Industry standard MVC architecture, Dependency Injection |
| **Database** | MySQL 8.x | Relational schema, Foreign Keys, Aggregations (`AVG`, `COUNT`) |
| **ORM / Data Access** | Spring Data JPA / Hibernate | Repository pattern, JPQL queries, transaction management |
| **Template Engine** | Thymeleaf | Server-side rendering, seamless MVC integration, no Node.js needed |
| **Styling** | Modern CSS3 (Variables, Flexbox, Grid) | Clean, responsive student portal UI |
| **Build Tool** | Apache Maven | Standard dependency management and reproducible build lifecycle |

---

## 4. Application Architecture

The application strictly follows the clean **Model-View-Controller (MVC)** architectural pattern:

```
Browser (HTTP Request)
       │
       ▼
Controller Layer (Spring MVC)
       │ (Calls business logic)
       ▼
Service Layer (Interface + Impl)
       │ (Performs domain logic & validations)
       ▼
Repository Layer (Spring Data JPA)
       │ (Executes JPQL / SQL queries)
       ▼
Database (MySQL 8.x)
```

### Folder Structure
```
campus-skill-exchange/
├── pom.xml
├── database.sql
├── README.md
├── INTERVIEW_PREPARATION.md
├── LEARNING_GUIDE.md
└── src/
    ├── main/
    │   ├── java/com/campus/skill_exchange/
    │   │   ├── CampusSkillExchangeApplication.java
    │   │   ├── config/
    │   │   │   ├── AuthInterceptor.java
    │   │   │   ├── WebMvcConfig.java
    │   │   │   └── DataInitializer.java
    │   │   ├── controller/
    │   │   │   ├── AuthController.java
    │   │   │   ├── DashboardController.java
    │   │   │   ├── ProfileController.java
    │   │   │   ├── SkillController.java
    │   │   │   ├── SearchController.java
    │   │   │   ├── ExchangeRequestController.java
    │   │   │   ├── SessionController.java
    │   │   │   └── FeedbackController.java
    │   │   ├── dto/
    │   │   │   ├── UserRegistrationDto.java
    │   │   │   ├── UserLoginDto.java
    │   │   │   ├── UserProfileDto.java
    │   │   │   ├── ExchangeRequestDto.java
    │   │   │   ├── SessionScheduleDto.java
    │   │   │   ├── FeedbackDto.java
    │   │   │   ├── SkillMatchDto.java
    │   │   │   └── DashboardSummaryDto.java
    │   │   ├── entity/
    │   │   │   ├── User.java
    │   │   │   ├── Skill.java
    │   │   │   ├── ExchangeRequest.java
    │   │   │   ├── Session.java
    │   │   │   ├── Feedback.java
    │   │   │   └── enums/
    │   │   │       ├── RequestStatus.java
    │   │   │       ├── SessionStatus.java
    │   │   │       └── MeetingType.java
    │   │   ├── exception/
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   ├── DuplicateResourceException.java
    │   │   │   ├── InvalidOperationException.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── repository/
    │   │   │   ├── UserRepository.java
    │   │   │   ├── SkillRepository.java
    │   │   │   ├── ExchangeRequestRepository.java
    │   │   │   ├── SessionRepository.java
    │   │   │   └── FeedbackRepository.java
    │   │   └── service/
    │   │       ├── UserService.java
    │   │       ├── SkillService.java
    │   │       ├── SkillMatchService.java
    │   │       ├── ExchangeRequestService.java
    │   │       ├── SessionService.java
    │   │       ├── FeedbackService.java
    │   │       └── impl/
    │   │           ├── UserServiceImpl.java
    │   │           ├── SkillServiceImpl.java
    │   │           ├── SkillMatchServiceImpl.java
    │   │           ├── ExchangeRequestServiceImpl.java
    │   │           ├── SessionServiceImpl.java
    │   │           └── FeedbackServiceImpl.java
    │   └── resources/
    │       ├── application.properties
    │       ├── static/
    │       │   ├── css/style.css
    │       │   └── js/main.js
    │       └── templates/
    │           ├── fragments/
    │           │   ├── navbar.html
    │           │   ├── footer.html
    │           │   └── alerts.html
    │           ├── auth/
    │           │   ├── login.html
    │           │   └── register.html
    │           ├── dashboard/
    │           │   └── index.html
    │           ├── profile/
    │           │   ├── view.html
    │           │   └── edit.html
    │           ├── skills/
    │           │   └── manage.html
    │           ├── search/
    │           │   └── index.html
    │           ├── matches/
    │           │   └── index.html
    │           ├── requests/
    │           │   ├── index.html
    │           │   └── send.html
    │           ├── sessions/
    │           │   ├── index.html
    │           │   └── schedule.html
    │           ├── feedback/
    │           │   └── form.html
    │           └── error/
    │               └── error.html
    └── test/
        └── java/com/campus/skill_exchange/
            └── CampusSkillExchangeApplicationTests.java
```

---

## 5. Database Design & Relationships

The relational schema is implemented with foreign keys and cascade rules:

- `users`: Core student records.
- `skills`: Predefined catalog of subjects.
- `user_teaching_skills`: Many-to-Many bridge table between `users` and `skills`.
- `user_learning_skills`: Many-to-Many bridge table between `users` and `skills`.
- `exchange_requests`: Links `sender_id`, `receiver_id`, `requested_skill_id`, `offered_skill_id`.
- `sessions`: Scheduled meetings referencing `request_id` and `skill_id`.
- `feedback`: Rating records linking `session_id`, `giver_id`, `receiver_id` with `UNIQUE(session_id, giver_id)`.

```mermaid
erDiagram
    users ||--o{ user_teaching_skills : offers
    skills ||--o{ user_teaching_skills : categorized_as
    users ||--o{ user_learning_skills : wants
    skills ||--o{ user_learning_skills : categorized_as
    users ||--o{ exchange_requests : sends
    users ||--o{ exchange_requests : receives
    skills ||--o{ exchange_requests : requested
    skills ||--o{ exchange_requests : offered
    exchange_requests ||--o{ sessions : schedules
    sessions ||--o{ feedback : receives_rating
    users ||--o{ feedback : gives
    users ||--o{ feedback : receives
```

---

## 6. Pre-Seeded Demo Credentials

The application includes `DataInitializer.java` and `database.sql` pre-loaded with sample students and reciprocal skill relationships so you can demonstrate the platform instantly:

| Student Name | Email | Password | Department | Teaches | Wants to Learn | Demo Role |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Rahul Sharma** | `rahul@campus.edu` | `password123` | CSE, 3rd Yr | Java, SQL | React, Spring Boot | **Student A** (Backend focus) |
| **Priya Patel** | `priya@campus.edu` | `password123` | IT, 3rd Yr | React, JavaScript | Java, SQL | **Student B** (✨ Mutual Match with Rahul) |
| **Arun Kumar** | `arun@campus.edu` | `password123` | ECE, 2nd Yr | Python, Git | SQL | **Student C** (One-way Match with Rahul) |
| Ananya Rao | `ananya@campus.edu` | `password123` | Data Science, 2nd Yr | Python, Data Analysis | Machine Learning, SQL | Data partner |
| Kabir Mehta | `kabir@campus.edu` | `password123` | IT, 3rd Yr | UI/UX, Figma | React, TypeScript | Product designer |
| Meera Nair | `meera@campus.edu` | `password123` | Business Analytics, 3rd Yr | Excel, Data Analysis | Python, SQL | Analytics learner |
| Ishaan Das | `ishaan@campus.edu` | `password123` | CSE, 2nd Yr | Git, Docker | Java, Data Structures | Developer |
| Sara Khan | `sara@campus.edu` | `password123` | Interaction Design, 3rd Yr | Figma, Public Speaking | UI/UX, HTML | Design peer |
| Vikram Joshi | `vikram@campus.edu` | `password123` | CSE, 4th Yr | Spring Boot, Kotlin | Docker, Cloud Fundamentals | Backend mentor |

> Demo tip: The `/login` page has one-click fill buttons for Rahul, Priya, and Arun. The six additional profiles are available in student search.

---

## 7. How to Run Locally

### Prerequisites
1. **Java Development Kit (JDK 25 or higher)**
   Verify with:
   ```bash
   java -version
   ```
2. **Apache Maven** (or use bundled wrapper)
   Verify with:
   ```bash
   mvn -version
   ```
3. **MySQL Server 8.x** (running on port 3306)

### Step 1: Database Setup
Open MySQL command line or MySQL Workbench:
```sql
CREATE DATABASE IF NOT EXISTS campus_skill_exchange;
```
*(Optional)* You can run the provided `database.sql` script:
```bash
mysql -u root -p campus_skill_exchange < database.sql
```
*(Note: If you don't run `database.sql`, `DataInitializer.java` will automatically seed the skills, sample students, and matches upon first boot!)*

### Step 2: Configure Database Credentials
Open `src/main/resources/application.properties` and verify your MySQL password:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/campus_skill_exchange?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```
*(Change `spring.datasource.password` to match your local MySQL root password).*

### Step 3: Run the Application
In your terminal, navigate to the project directory:
```bash
cd campus-skill-exchange
mvn spring-boot:run
```

### Step 4: Open Browser
Navigate to:
```
http://localhost:8080
```
Log in using `rahul@campus.edu` / `password123` (or click the quick-login demo button).

---

## 8. Complete Demonstration Walkthrough for Interviews

1. **Login & Dashboard**:
   - Sign in as **Rahul Sharma**.
   - Show the dashboard metrics: 3 Skill Matches, 1 Pending Request, 1 Upcoming Session, 5.0 Average Rating.
2. **Demonstrate Skill Matching**:
   - Click **"🤝 Matches"** in the top navigation.
   - Point out **Priya Patel**: It shows a green **"✨ Mutual Skill Match"** badge because Rahul teaches Java & wants React, while Priya teaches React & wants Java!
   - Point out **Arun Kumar**: Shows a standard **"One-Way Match"** because Arun wants SQL which Rahul teaches.
3. **Demonstrate Search**:
   - Click **"🔍 Find Skills"** and search `"React"`.
   - The system queries MySQL and displays Priya who teaches React.
4. **Demonstrate Sending an Exchange Proposal**:
   - Click **"Propose Exchange"** on Priya's card.
   - Choose requested skill: *React*, offered skill: *Java*. Submit.
5. **Switch User & Accept Proposal**:
   - Log out, log in as **Priya Patel**.
   - Go to **"📨 Requests"** & see Rahul's incoming proposal. Click **"Accept"**.
6. **Schedule Learning Session**:
   - Under accepted exchanges, click **"Schedule Learning Session"**.
   - Pick date, time, and format (`ONLINE`), and enter notes.
7. **Complete Session & Rate Peer**:
   - Go to **"📅 Sessions"**, click **"Complete Session"**.
   - Rate the peer 5 stars, leave a review, and show how the average rating updates!
