# Intelligent Campus Navigation & Facility Booking System

This is a complete Java web mini project based on the MPJ report and presentation. It uses Java, JSP, Servlets, JDBC, MySQL, HTML, CSS, JavaScript, and Apache Tomcat. It does not use Spring Boot or advanced frameworks.

## 1. Full Folder Structure

```text
CampusNavBookingSystem/
  pom.xml
  README.md
  database/
    schema.sql
  src/main/java/com/campus/
    dao/
      DBConnection.java
      UserDAO.java
      FacilityDAO.java
      TimeSlotDAO.java
      BookingDAO.java
    filter/
      AuthFilter.java
    model/
      AdminUser.java
      Booking.java
      BookingPriority.java
      BookingStatus.java
      Facility.java
      FacultyUser.java
      Role.java
      StudentUser.java
      TimeSlot.java
      User.java
    service/
      AuthService.java
      BookingEngine.java
      BookingRequest.java
      BookingResult.java
      BookingTask.java
      NavigationService.java
      PriorityScheduler.java
    servlet/
      AdminServlet.java
      BookingServlet.java
      ConcurrentTestServlet.java
      DashboardServlet.java
      LoginServlet.java
      LogoutServlet.java
      NavigationServlet.java
  src/main/webapp/
    index.jsp
    login.jsp
    dashboard.jsp
    navigation.jsp
    booking.jsp
    admin.jsp
    concurrent-test.jsp
    includes/
      header.jsp
      footer.jsp
    assets/
      css/style.css
      js/app.js
    WEB-INF/web.xml
```

## 2. MySQL Schema

The complete schema and sample data are in `database/schema.sql`.

Tables:
- `users`: stores login accounts and roles.
- `facilities`: stores campus rooms, labs, halls, and location details.
- `time_slots`: stores bookable time slots.
- `bookings`: stores booking request result, priority, and conflict resolution note.

Default database name:

```sql
campus_navigation_booking
```

Default users:

```text
Admin   : admin   / admin123
Faculty : faculty / faculty123
Student : student / student123
Club    : club    / club123
```

## 3. Backend Java Files

Model classes:
- `User` is the abstract parent class.
- `AdminUser`, `FacultyUser`, and `StudentUser` inherit from `User`.
- `getDashboardTitle()` is overridden in each child class, showing polymorphism.
- Private fields with getters and setters show encapsulation.
- `BookingPriority` defines the exact priority order.
- `BookingStatus` defines confirmed, rejected, moved, and cancelled states.

DAO classes:
- `DBConnection` creates JDBC connections.
- `UserDAO` authenticates users with `PreparedStatement`.
- `FacilityDAO` searches facilities.
- `TimeSlotDAO` loads booking slots.
- `BookingDAO` inserts bookings and handles conflict rows inside transactions.

Service classes:
- `AuthService` validates login inputs.
- `NavigationService` creates user-friendly location directions.
- `PriorityScheduler` compares priority levels.
- `BookingEngine` contains synchronized and transaction-based booking logic.
- `BookingTask` implements `Runnable` for multithreaded requests.

Servlet classes:
- `LoginServlet`: login page and authentication.
- `LogoutServlet`: session logout.
- `DashboardServlet`: role-based dashboard data.
- `NavigationServlet`: campus search.
- `BookingServlet`: booking form and booking request processing.
- `AdminServlet`: admin-only booking overview.
- `ConcurrentTestServlet`: starts multiple threads for viva/demo testing.

## 4. JSP, HTML, CSS, JavaScript Files

JSP pages:
- `login.jsp`: clean login UI with demo users.
- `dashboard.jsp`: role-sensitive dashboard.
- `navigation.jsp`: facility search and location display.
- `booking.jsp`: booking form and booking history.
- `admin.jsp`: admin view of every booking.
- `concurrent-test.jsp`: multithreading demo page.
- `header.jsp` and `footer.jsp`: common layout files.

Frontend assets:
- `assets/css/style.css`: separate professional light-theme stylesheet.
- `assets/js/app.js`: sets usable date defaults.

## 5. Sample Data

Sample data in `schema.sql` includes:
- 4 users: admin, faculty, student, club.
- 6 facilities: computer lab, seminar hall, classroom, library, robotics lab, sports arena.
- 5 time slots.
- 1 sample student practice booking for today.

## 6. How Files Connect

```text
Browser
  -> JSP form
  -> Servlet mapped in WEB-INF/web.xml
  -> Service class
  -> DAO class
  -> MySQL table
  -> DAO returns model objects
  -> Servlet stores data in request/session
  -> JSP displays result
```

Example login flow:

```text
login.jsp
  -> POST /login
  -> LoginServlet
  -> AuthService
  -> UserDAO
  -> users table
  -> User object stored in session
  -> dashboard.jsp
```

Example booking flow:

```text
booking.jsp
  -> POST /booking
  -> BookingServlet
  -> BookingTask implements Runnable
  -> Thread.start()
  -> BookingEngine.bookFacility()
  -> synchronized block
  -> BookingDAO inside JDBC transaction
  -> bookings table
  -> result shown in booking.jsp
```

## 7. Multithreading Logic

The multithreading code is in:

```text
src/main/java/com/campus/service/BookingTask.java
src/main/java/com/campus/service/BookingEngine.java
src/main/java/com/campus/servlet/BookingServlet.java
src/main/java/com/campus/servlet/ConcurrentTestServlet.java
```

`BookingTask` implements `Runnable`. `BookingServlet` creates a `Thread` for each submitted booking request:

```java
BookingTask task = new BookingTask(bookingEngine, bookingRequest);
Thread bookingThread = new Thread(task, "booking-request-" + user.getUserId());
bookingThread.start();
bookingThread.join();
```

`ConcurrentTestServlet` starts three threads at the same time to demonstrate race-condition prevention.

## 8. Priority and Conflict Logic

Priority order is implemented in `BookingPriority.java`:

```text
Examination = 4
Faculty Lecture = 3
Club Activity = 2
Student Practice = 1
```

Conflict rules in `BookingEngine.java`:
- If no confirmed booking exists, the new booking is confirmed.
- If a conflict exists and the new booking has higher priority, the new booking is confirmed.
- The lower-priority existing booking is moved to the next available slot.
- If no next slot is available, the lower-priority booking is cancelled.
- If the new booking has equal or lower priority, the new request is rejected.

Thread safety:
- Java-level lock: `synchronized (lock)` in `BookingEngine`.
- Database-level safety: `SELECT ... FOR UPDATE` inside a JDBC transaction.

## 9. Step-by-Step Instructions to Run in Tomcat

1. Install Java 17.
2. Install MySQL Server.
3. Install Apache Tomcat 10.1 or newer.
4. Open MySQL Workbench or command line.
5. Run:

```sql
SOURCE path/to/CampusNavBookingSystem/database/schema.sql;
```

6. Edit database credentials if needed in:

```text
src/main/java/com/campus/dao/DBConnection.java
```

Default:

```java
private static final String USERNAME = "root";
private static final String PASSWORD = "root";
```

7. Build the WAR:

```bash
mvn clean package
```

8. Copy:

```text
target/CampusNavBookingSystem.war
```

to:

```text
apache-tomcat/webapps/
```

9. Start Tomcat:

```bash
startup.bat
```

10. Open:

```text
http://localhost:8080/CampusNavBookingSystem
```

## 10. Test Cases

### Test Case 1: Normal Booking

Steps:
1. Login as `student / student123`.
2. Go to Booking.
3. Select Robotics Lab.
4. Select tomorrow's date.
5. Select `08:00 AM - 10:00 AM`.
6. Select `Student Practice`.
7. Submit.

Expected result:

```text
Booking confirmed successfully.
```

### Test Case 2: Conflicting Booking

Steps:
1. Login as `student / student123`.
2. Book Aryabhatta Computer Lab for today at `10:00 AM - 12:00 PM` as `Student Practice`.

Expected result:

```text
Conflict found. Request rejected because Student Practice has equal or higher priority.
```

Reason: `schema.sql` already inserts a confirmed student practice booking for that facility, date, and slot.

### Test Case 3: Higher Priority Override

Steps:
1. Login as `faculty / faculty123`.
2. Book Aryabhatta Computer Lab for today at `10:00 AM - 12:00 PM`.
3. Select `Faculty Lecture`.

Expected result:

```text
Higher priority booking confirmed.
```

The older student practice booking is moved to the next available slot. If no later slot is available, it is cancelled.

### Test Case 4: Concurrent Booking Request

Steps:
1. Login as `admin / admin123`.
2. Open Thread Test.
3. Enter a future date.
4. Keep Facility ID `2` and Slot ID `4`.
5. Click Start Concurrent Threads.

Expected result:
- Three Java threads run.
- Only one final booking can own the same facility/date/slot.
- Higher priority wins according to the priority scheduler.
- Lower priority requests are rejected, moved, or cancelled safely.

## 11. OOP Concepts Used

Inheritance:

```text
AdminUser, FacultyUser, StudentUser extend User
```

Encapsulation:

```text
Model fields are private and accessed through getters/setters.
```

Polymorphism:

```text
User user = new AdminUser(...)
user.getDashboardTitle()
```

Abstraction:

```text
User is abstract and forces child classes to implement getDashboardTitle().
```

## 12. Viva Questions and Answers

Q1. What is the main purpose of this project?
A. It provides one web system for campus facility search, room booking, availability checking, and priority-based conflict resolution.

Q2. Which technology handles the web request?
A. Servlets handle HTTP requests and forward results to JSP pages.

Q3. Why did you use JDBC?
A. JDBC connects Java code to MySQL and allows us to run SQL queries using `PreparedStatement`.

Q4. Where is role-based access implemented?
A. Login stores a `User` object in session. `AuthFilter` protects secure URLs, and `AdminServlet` checks that only admin can open the admin page.

Q5. Where is inheritance used?
A. `AdminUser`, `FacultyUser`, and `StudentUser` inherit from the abstract `User` class.

Q6. Where is polymorphism used?
A. `UserDAO` returns a `User` reference, but the actual object can be `AdminUser`, `FacultyUser`, or `StudentUser`.

Q7. Why is `PreparedStatement` used?
A. It avoids SQL injection and keeps SQL parameter handling clean.

Q8. How does the system prevent double booking?
A. `BookingEngine` uses a synchronized block and `BookingDAO` uses `SELECT ... FOR UPDATE` inside a transaction.

Q9. What is the priority order?
A. Examination > Faculty Lecture > Club Activity > Student Practice.

Q10. What happens when a higher priority booking conflicts with a lower priority booking?
A. The higher priority booking is confirmed. The lower priority booking is moved to the next available slot or cancelled if no slot is free.

Q11. What happens when a lower priority booking conflicts with a higher priority booking?
A. The new lower priority request is rejected and saved as a rejected booking record.

Q12. Where is multithreading used?
A. `BookingTask` implements `Runnable`, and `BookingServlet` plus `ConcurrentTestServlet` create Java threads to process booking requests.

Q13. What is a race condition?
A. A race condition happens when multiple threads access and modify shared data at the same time, producing incorrect results.

Q14. How does synchronization help?
A. Synchronization allows only one thread at a time to process the same facility/date/slot booking.

Q15. Why is a transaction used?
A. A transaction ensures that conflict checking, moving/cancelling, and inserting a booking happen as one reliable unit.

Q16. Which tables are used?
A. `users`, `facilities`, `time_slots`, and `bookings`.

Q17. What is the navigation module?
A. It searches facilities by name, type, building, and floor, then displays building, floor, room, capacity, amenities, and direction text.

Q18. Why is the project viva-ready?
A. It has simple layered architecture, clear OOP examples, JDBC DAOs, JSP/Servlet frontend, synchronized multithreading, and testable priority logic.
