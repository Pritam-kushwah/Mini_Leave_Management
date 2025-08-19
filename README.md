Mini Leave Management System — Spring Boot

Tech Used :->

  Java 17

  Spring Boot 3.3 (Web, JPA, Validation)

  H2 in-memory database (runs without setup)

  Swagger UI for trying out APIs

How to Run :->

  Go inside the project folder.

  Start the app:

  mvn spring-boot:run


  Open in your browser:

  Swagger UI: http://localhost:8080/swagger-ui.html

  H2 Console: http://localhost:8080/h2-console

  (use JDBC URL: jdbc:h2:mem:leaves)

Quick API Examples :->

1. Create an Employee

curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{"name":"Pritam Kushwah","email":"pritamkushwah035@gmail.com","department":"IT","joiningDate":"2025-01-15","initialLeaveBalance":20}'


2. Apply for Leave

curl -X POST http://localhost:8080/api/leaves/apply \
  -H "Content-Type: application/json" \
  -d '{"employeeId":1,"startDate":"2025-02-10","endDate":"2025-02-12","reason":"Family event"}'


3. Approve Leave

curl -X PUT http://localhost:8080/api/leaves/approve \
  -H "Content-Type: application/json" \
  -d '{"leaveId":1}'

Screenshots :->

![alt text](<src/main/Screenshot 2025-08-19 134938.png>)

![alt text](<Screenshot 2025-08-19 135001.png>)

Notes

The app checks for common mistakes:

End date can’t be before start date

Leave can’t be before joining date

No overlapping leave requests

Can’t request more days than available balance

Leave balance is reduced only when a leave is approved

This way you can run the project quickly and test everything through Swagger UI.
