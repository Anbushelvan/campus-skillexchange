# 5-Hour Fast-Track Study Guide ⏱️📘
## Master "Campus Skill Exchange" for your HCL Interview

> This guide is structured into **5 focused 1-hour study sessions**. If you have an interview coming up soon, follow this step-by-step to understand every class, query, and design decision.

---

## Hour 1: Project Idea, Architecture & Database Design

### Goal
Understand the big picture: what problem the project solves, how data flows through the application, and how tables are structured in MySQL.

### 1. Conceptual Flow
1. **Student Registration/Login**: Students register with department and year.
2. **Skill Cataloging**: Students specify what they can teach (e.g. Java, SQL) and what they want to learn (e.g. React).
3. **Matching Engine**: Identifies peers. If Student A can teach what Student B wants, it's a 1-way match. If Student B can *also* teach what Student A wants, it's a **Mutual Skill Match**!
4. **Exchange Proposal**: Student sends an exchange request.
5. **Session Scheduling**: Once accepted, they schedule an Online/Offline session.
6. **Peer Feedback**: After completion, a 1-to-5 star rating is recorded, updating the tutor's average rating.

### 2. File Deep Dive: `database.sql`
- **What this file does**: Contains SQL DDL (table creations) and DML (sample initial data).
- **Why it exists**: Defines the relational schema with foreign key integrity.
- **Key Tables**:
  - `users`: Primary key `id`, unique `email`.
  - `skills`: Predefined catalog of 12 subjects (`id`, `name`, `category`).
  - `user_teaching_skills` & `user_learning_skills`: Composite primary keys `(user_id, skill_id)` establishing Many-to-Many relationships.
  - `exchange_requests`: Foreign keys to `sender_id`, `receiver_id`, `requested_skill_id`, `offered_skill_id`.
  - `sessions`: Foreign keys to `request_id` and `skill_id`.
  - `feedback`: Contains `rating` (1–5) and composite unique constraint `UNIQUE (session_id, giver_id)` to prevent multiple reviews for the same session.

---

## Hour 2: Java Entities, OOP Principles & Service Layer

### Goal
Learn how Java represents domain data, how OOP is applied, and how business logic is organized.

### Major Files to Study:

#### 1. `User.java` (`com.campus.skill_exchange.entity`)
- **What it does**: Represents a registered student entity mapped to the `users` table.
- **Why it exists**: Core entity holding credentials, profile info, and skill collections.
- **Important Methods**:
  - `addTeachingSkill(Skill s)`, `removeTeachingSkill(Skill s)`: Encapsulated collection helpers.
  - `addLearningSkill(Skill s)`, `removeLearningSkill(Skill s)`: Safe collection modifiers.
  - `@PrePersist protected void onCreate()`: Automatically records registration timestamp.
- **OOP Demonstration**:
  - *Encapsulation*: All fields are `private`; access is controlled via getters, setters, and mutation methods.
  - *Collections*: Uses `Set<Skill>` to prevent duplicate skills at the object level.

#### 2. `SkillMatchServiceImpl.java` (`com.campus.skill_exchange.service.impl`)
- **What it does**: Computes 1-way and 2-way mutual skill matches between students.
- **Why it exists**: Contains the primary algorithmic logic of the application.
- **Important Method**: `findMatchesForUser(Long userId)`
  - Reads `myWants` and `myTeaches` sets.
  - Queries `userRepository.findStudentsTeachingAnyOf(myWants, userId)`.
  - Loops through candidates to check if `candidate.getLearningSkills()` contains any skill from `myTeaches`.
  - Sorts matches with Mutual Matches first (`isMutual = true`), then by rating descending.
- **How it connects**: Calls `UserRepository` and `FeedbackRepository`; consumed by `DashboardController` and `SearchController`.

#### 3. `ExchangeRequestServiceImpl.java` (`com.campus.skill_exchange.service.impl`)
- **What it does**: Manages proposal lifecycle (`PENDING` $\rightarrow$ `ACCEPTED` / `REJECTED`).
- **Why it exists**: Implements business rules before updating database.
- **Important Methods**:
  - `sendRequest(Long senderId, ExchangeRequestDto dto)`: Validates that sender $\neq$ receiver and that no duplicate pending request exists.
  - `acceptRequest(Long requestId, Long receiverId)`: Verifies recipient authority and updates status to `ACCEPTED`.

---

## Hour 3: Spring Boot Controllers, Repositories & JPA

### Goal
Understand how web requests are routed and how database queries are generated without boilerplate SQL.

### Major Files to Study:

#### 1. `UserRepository.java` & `FeedbackRepository.java` (`com.campus.skill_exchange.repository`)
- **What they do**: Spring Data JPA interfaces for data access.
- **Why they exist**: Replace manual JDBC queries with Spring-generated implementations.
- **Important Methods**:
  - `findByEmail(String email)`: Query derivation based on method name.
  - `searchStudentsForSkill(String query, Long excludeUserId)`: Custom JPQL query performing an `INNER JOIN` between `User` and `teachingSkills`.
  - `calculateAverageRatingForUser(Long userId)`: Uses SQL aggregate function `AVG(f.rating)`.

#### 2. `AuthController.java` (`com.campus.skill_exchange.controller`)
- **What it does**: Handles HTTP GET and POST requests for `/login`, `/register`, and `/logout`.
- **Why it exists**: Entry point for user session lifecycle.
- **Important Methods**:
  - `processLogin(@Valid UserLoginDto dto, BindingResult result, HttpSession session)`: Verifies credentials, injects user object into HTTP session.
  - `processRegistration(@Valid UserRegistrationDto dto, ...)`: Validates form fields and creates new user.

#### 3. `AuthInterceptor.java` (`com.campus.skill_exchange.config`)
- **What it does**: Intercepts requests before they reach protected controllers.
- **Why it exists**: Enforces that only logged-in students access `/dashboard`, `/sessions`, `/requests`, etc.
- **Important Method**:
  - `preHandle(...)`: Checks `request.getSession().getAttribute("loggedInUser")`. If absent, redirects to `/login`.

---

## Hour 4: Frontend, Running the Application & Live Testing

### Goal
Run the application locally, inspect the UI templates, and verify the user workflow.

### 1. Template Overview (`src/main/resources/templates/`)
- `fragments/navbar.html`: Reusable top navigation bar displaying student initials, active tabs, and logout button.
- `dashboard/index.html`: Displays real-time metrics, incoming proposals, upcoming sessions, and top matches.
- `matches/index.html`: Explains and highlights mutual and 1-way skill matches.
- `search/index.html`: Instant search with skill filter pills.
- `sessions/index.html` & `sessions/schedule.html`: Session lifecycle management.
- `feedback/form.html`: Post-session rating with star selection.

### 2. Commands to Run Locally:
```bash
# 1. Open Terminal in the project root
cd campus-skill-exchange

# 2. Compile and execute with Maven
mvn spring-boot:run
```
Visit `http://localhost:8080` in your web browser.

---

## Hour 5: Live Mock Interview Simulation & Rehearsal

### Goal
Speak the answers out loud and practice answering questions while demonstrating the UI.

### 10-Minute Walkthrough Script:
1. **Show Login Screen**: Point out the pre-seeded demo buttons for Rahul, Priya, and Arun. Click **"Rahul (Java/SQL)"** to log in.
2. **Explain Dashboard**: Point out the 4 metric cards: Matches count, Pending requests, Upcoming sessions, and Average rating.
3. **Show Matches Page**: Navigate to `/matches`. Show the green **"✨ Mutual Skill Match"** badge on Priya Patel. Explain to the interviewer:  
   *"Rahul teaches Java and wants React. Priya teaches React and wants Java. The system automatically recognized this reciprocal need!"*
4. **Demonstrate Requests**: Show how an exchange request moves from `PENDING` to `ACCEPTED`.
5. **Demonstrate Sessions & Feedback**: Mark a session as completed, submit a 5-star rating, and show how Rahul's rating dynamically recalculates.
6. **Code Review**: Open `SkillMatchServiceImpl.java` and walk through the loop and collection matching logic line by line.

---

## Common Errors & Quick Solutions

| Error | Root Cause | Solution |
| :--- | :--- | :--- |
| `CommunicationsException: Communications link failure` | MySQL service is not running | Start MySQL service in Windows Services or run `net start MySQL80`. |
| `Access denied for user 'root'@'localhost'` | MySQL password mismatch | Update `spring.datasource.password` in `application.properties` to match your local MySQL password. |
| `Port 8080 was already in use` | Another process is using port 8080 | Change `server.port=8081` in `application.properties` or kill the process using port 8080. |
| `Table 'campus_skill_exchange.users' doesn't exist` | Database not created | Run `CREATE DATABASE campus_skill_exchange;` in MySQL Workbench or let `DataInitializer` run. |
