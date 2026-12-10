# HCL 2027 Fresher Interview Preparation Guide 🎓
## 30 Core Questions & Concise Answers for "Campus Skill Exchange"

> **Preparation Strategy**:  
> Keep each answer between **20 and 60 seconds**. Speak naturally with confidence, using specific classes and tables from this codebase.

---

### Q1: Tell me about your project.
**Answer:**  
"Campus Skill Exchange is a peer-to-peer student learning web application. In college, many students are strong in one technology, like Java or SQL, but need guidance in another, like React or Python. My application allows students to create a profile, list skills they can teach and skills they want to learn. The backend uses a matching algorithm to identify partners—especially **Mutual Skill Matches**, where two students can teach each other. They can send exchange proposals, schedule learning sessions, and give 1-to-5 star ratings with reviews once a session is completed. I built this using Java 25, Spring Boot 3.5, MySQL 8, and Thymeleaf."

---

### Q2: Explain the project in 1 minute.
**Answer:**  
"Campus Skill Exchange solves the problem of finding reliable peer tutors on campus.  
It has 5 key modules:  
1. **User Module**: Student registration, login, and session-based authentication.  
2. **Skill Module**: Predefined catalog where students add skills they teach and skills they want.  
3. **Matching Engine**: Identifies peers whose teaching skills match what you want to learn, giving priority to two-way mutual matches.  
4. **Exchange & Session Module**: Allows students to send exchange proposals, accept them, and schedule online or offline sessions.  
5. **Feedback Module**: Enables post-session ratings and reviews, dynamically calculating a student's peer reputation rating.  
The backend is written in Spring Boot with JPA/Hibernate connected to MySQL, and the frontend is rendered with Thymeleaf."

---

### Q3: Explain the project in 2 minutes.
**Answer:**  
"Campus Skill Exchange is a collaborative student platform designed to facilitate knowledge sharing without money.  
Students register with their academic department and year. They manage two sets of skills: 'Skills I Can Teach' and 'Skills I Want to Learn'.  
The heart of the application is the **Skill Matching Service**. If Student A teaches Java and wants React, while Student B teaches React and wants Java, my system calculates this overlap using Java Collections and flags it as a 'Mutual Skill Match'.  
From there, either student can initiate an exchange request. Once the recipient accepts, they can schedule an online or offline learning session with a date, time, and meeting notes.  
After the session takes place, participants mark it completed and submit feedback with a 1-to-5 star rating and comment. The database recalculates the peer tutor's average rating using SQL aggregation.  
Technically, I implemented a strict 4-tier MVC architecture: Controller for handling web requests, Service for business logic and validations, Repository for Spring Data JPA database interactions, and MySQL 8 for relational data persistence. The frontend uses Thymeleaf templates with responsive CSS."

---

### Q4: What problem does it solve?
**Answer:**  
"In college, students often struggle to learn advanced tech skills through classroom lectures alone. Hiring private tutors is expensive, and asking in unstructured WhatsApp groups usually leads to no accountability. Campus Skill Exchange provides an organized, barter-based learning platform where students exchange skills for free, track session commitments, and build a verified credibility rating on campus."

---

### Q5: Why did you choose Java?
**Answer:**  
"I chose Java because of its strong Object-Oriented nature, type safety, robust memory management via Garbage Collection, and excellent enterprise ecosystem. Java makes it very easy to model real-world business entities like `User`, `Skill`, and `ExchangeRequest` with encapsulation and relationships. It is also the primary backend language used in enterprise IT companies like HCL."

---

### Q6: Why Spring Boot?
**Answer:**  
"I chose Spring Boot 3 because it eliminates boilerplate configuration through **Auto-Configuration** and **Starter Dependencies**. It provides an embedded Tomcat server, so the application runs with a simple command without external server setup. Moreover, features like Spring Data JPA, dependency injection with `@Service` and `@Autowired`, and `@Transactional` support allowed me to focus on business logic rather than low-level plumbing."

---

### Q7: Why MySQL?
**Answer:**  
"Our application domain is inherently relational. A `User` has multiple `Skills`, an `ExchangeRequest` connects two specific users and two skills, a `Session` belongs to a request, and `Feedback` belongs to a session. MySQL provides strict ACID guarantees, foreign key constraints for data integrity, unique constraints to prevent duplicate requests or duplicate ratings, and aggregate functions like `AVG()` and `COUNT()`."

---

### Q8: Why Thymeleaf?
**Answer:**  
"Thymeleaf is a modern server-side Java template engine that integrates naturally with Spring MVC. Unlike older JSP, Thymeleaf uses standard HTML files that can be previewed directly in a browser. It easily binds to Spring model attributes using tags like `th:text`, `th:each`, and `th:if`, without requiring complex JavaScript build pipelines or Node.js."

---

### Q9: Explain the architecture.
**Answer:**  
"The application follows a layered **MVC (Model-View-Controller)** architecture:  
1. **View**: Thymeleaf templates render the HTML and form inputs.  
2. **Controller**: Intercepts HTTP requests, validates inputs via DTOs, and forwards calls to the service layer.  
3. **Service Layer**: Contains business logic, validation rules, and the matching algorithm. Marked with `@Transactional`.  
4. **Repository Layer**: Spring Data JPA interfaces that execute database queries.  
5. **Database**: MySQL tables storing users, skills, sessions, and reviews."

---

### Q10: Explain MVC.
**Answer:**  
"MVC separates concerns:  
- **Model**: Represents application data and business entities, such as `User`, `Session`, and DTOs.  
- **View**: What the user sees in the browser—in our project, Thymeleaf HTML templates.  
- **Controller**: The coordinator—such as `ExchangeRequestController`. It receives the HTTP POST request to send an exchange, calls `ExchangeRequestService`, and returns the redirected view name."

---

### Q11: Explain your database.
**Answer:**  
"The database is named `campus_skill_exchange` and has 7 tables:  
1. `users`: Student profile data and credentials.  
2. `skills`: Predefined skills catalog.  
3. `user_teaching_skills`: Bridge table for many-to-many teaching skills.  
4. `user_learning_skills`: Bridge table for many-to-many learning goals.  
5. `exchange_requests`: Proposals between sender and receiver.  
6. `sessions`: Scheduled learning sessions.  
7. `feedback`: 1-to-5 star ratings and reviews."

---

### Q12: Explain relationships between tables.
**Answer:**  
"We have:  
- **Many-to-Many**: Between `users` and `skills` via `user_teaching_skills` and `user_learning_skills`. A user can teach multiple skills, and a skill can be taught by multiple users.  
- **Many-to-One**: An `ExchangeRequest` has two Many-to-One relationships with `users` (sender and receiver) and two with `skills` (requested and offered).  
- **One-to-Many**: One `ExchangeRequest` can have scheduled `sessions`.  
- **One-to-One / Unique**: A student can submit at most one feedback review per session, enforced by a unique composite constraint `(session_id, giver_id)`."

---

### Q13: Explain your matching algorithm.
**Answer:**  
"The matching algorithm is implemented in `SkillMatchServiceImpl`:  
1. We retrieve the current user's learning skills (`myWants`) and teaching skills (`myTeaches`).  
2. We query the database for other students who teach at least one skill present in `myWants`.  
3. For each candidate peer, we check: Does the candidate want any skill that the current user can teach?  
4. If yes, it is flagged as `isMutual = true` with a 'Mutual Skill Match' badge.  
5. The list is sorted so mutual matches appear at the top, followed by candidates with the highest average rating."

---

### Q14: Explain your authentication.
**Answer:**  
"I implemented lightweight, session-based authentication using an HTTP Session and Spring MVC's `HandlerInterceptor` (`AuthInterceptor`).  
When a user logs in with email and password, we authenticate them against MySQL and store the `User` object in `session.setAttribute('loggedInUser', user)`.  
The `AuthInterceptor` checks for this session attribute before granting access to protected URLs like `/dashboard` or `/sessions`. If the session is absent, it redirects the user to `/login`."

---

### Q15: Explain your service layer.
**Answer:**  
"The service layer sits between the Controller and the Repository. It encapsulates business rules so controllers remain lean. For example, in `ExchangeRequestServiceImpl`, before saving a proposal, the service verifies that the sender is not sending a request to themselves, checks that no duplicate pending request exists, and ensures the skills are valid. Methods are annotated with `@Transactional` to guarantee data consistency."

---

### Q16: Explain the repository layer.
**Answer:**  
"The repository layer uses Spring Data JPA. By extending `JpaRepository<T, ID>`, we automatically get CRUD methods like `save()`, `findById()`, and `delete()`. We also define derived query methods such as `findByEmail()` and custom JPQL queries using `@Query`, such as `calculateAverageRatingForUser` which calculates `AVG(f.rating)`."

---

### Q17: What is JPA?
**Answer:**  
"JPA stands for Java Persistence API (now Jakarta Persistence). It is a standard Java specification that defines how to map Java objects (entities) to relational database tables using annotations like `@Entity`, `@Id`, and `@ManyToOne`."

---

### Q18: What is Hibernate?
**Answer:**  
"Hibernate is the actual ORM (Object-Relational Mapping) library that implements the JPA specification. While JPA provides the interfaces and annotations, Hibernate provides the underlying engine that automatically generates SQL statements, manages sessions, caches data, and executes database queries."

---

### Q19: What is JDBC and why didn't you directly use it?
**Answer:**  
"JDBC (Java Database Connectivity) is the low-level API for running raw SQL queries via `Connection`, `PreparedStatement`, and `ResultSet`. If I used raw JDBC, I would have had to write repetitive boilerplate code to open connections, handle SQLExceptions, and map each column manually to Java objects. Spring Data JPA with Hibernate handles this mapping automatically, prevents SQL injection, and supports transaction management."

---

### Q20: Where did you use OOP?
**Answer:**  
"I used all core OOP principles:  
- **Classes & Objects**: Entities like `User`, `Skill`, `Session` model real-world concepts.  
- **Encapsulation**: Private fields with public getters, setters, and validation helper methods.  
- **Interfaces**: Service interfaces (`UserService`, `SkillMatchService`) decouple contracts from implementation.  
- **Polymorphism**: Interface reference variables injected at runtime, such as `UserService` pointing to `UserServiceImpl`."

---

### Q21: Where did you use encapsulation?
**Answer:**  
"In all entity and DTO classes. For example, in `User.java`, fields like `password`, `email`, and `teachingSkills` are `private`. Access is provided through public getters and setters, and internal collections are modified through controlled domain methods like `addTeachingSkill()` and `removeTeachingSkill()`."

---

### Q22: Where did you use polymorphism?
**Answer:**  
"I used polymorphism in our service and controller layers. Controllers declare dependencies on interfaces like `private final UserService userService;` rather than concrete classes. At runtime, Spring's IoC container injects the concrete implementation `UserServiceImpl`. I also used method overriding for `equals()`, `hashCode()`, and `toString()` in entity classes."

---

### Q23: What collections did you use?
**Answer:**  
"I used:  
1. `Set<Skill>` in `User.java`: To store teaching and learning skills because a set automatically prevents duplicate skill entries.  
2. `List<T>`: To return ordered lists of sessions, requests, and search results.  
3. `Map<Long, Double>` in `SearchController`: To map student IDs to their computed average star ratings for fast lookup."

---

### Q24: What exceptions did you handle?
**Answer:**  
"I created custom runtime exceptions in the `com.campus.skill_exchange.exception` package:  
- `ResourceNotFoundException`: When a requested user or session ID is not found.  
- `DuplicateResourceException`: When registering an existing email or sending duplicate requests.  
- `InvalidOperationException`: When a user attempts an unauthorized action, such as self-requests or completing an unaccepted session.  
A centralized `@ControllerAdvice` (`GlobalExceptionHandler`) intercepts these exceptions and renders user-friendly messages without exposing raw stack traces."

---

### Q25: What was your contribution?
**Answer:**  
"I designed and developed the entire application end-to-end:  
- Architected the MySQL relational schema with 7 tables and foreign keys.  
- Implemented the Spring Boot backend with DTOs, controllers, services, and repositories.  
- Formulated the two-way mutual skill matching algorithm.  
- Built the responsive Thymeleaf frontend templates and custom CSS.  
- Wrote integration tests and automatic demo data seeding."

---

### Q26: What was the hardest part?
**Answer:**  
"The hardest part was designing the mutual skill matching algorithm and handling bi-directional relationships cleanly without triggering infinite recursion or `LazyInitializationException` in JPA. I solved this by using clean DTO projections (`SkillMatchDto`), helper queries with `JOIN FETCH`, and keeping entities properly encapsulated."

---

### Q27: What challenges did you face?
**Answer:**  
"One challenge was preventing duplicate requests and duplicate ratings. I solved this both at the database level with a unique composite constraint `(session_id, giver_id)` and at the application layer with validation checks in `FeedbackServiceImpl`. Another challenge was managing session state across redirects, which I handled using Spring's `RedirectAttributes` flash attributes."

---

### Q28: What did you learn?
**Answer:**  
"I gained hands-on experience in building a complete multi-tier web application. I learned how Spring MVC binds HTTP form data to Java DTOs, how Hibernate manages entity life cycles, how to write clean JPQL queries, how to design relational databases, and how to write clean, maintainable code following SOLID principles."

---

### Q29: What would you improve in the future?
**Answer:**  
"Given more time, I would:  
1. Integrate WebSockets for real-time in-app instant messaging between matched peers.  
2. Integrate Google Calendar API or Zoom API for automatic meeting link generation.  
3. Implement BCrypt password hashing using Spring Security.  
4. Add file upload capability for students to attach project portfolios or study notes."

---

### Q30: How would you deploy this application?
**Answer:**  
"To deploy this to production:  
1. Package the project into an executable JAR file using `mvn clean package`.  
2. Containerize the application using a `Dockerfile` with an OpenJDK 25 base image.
3. Use a managed MySQL database instance (such as AWS RDS or Google Cloud SQL).  
4. Deploy the Docker container on AWS Elastic Beanstalk or a cloud VM, configuring environment variables for database URL and credentials."
