# Appointments API (Java)

REST API to book appointments without time conflicts. Java 17+, standard library only. Data is kept in memory.

```bash
javac -d out src/*.java test/*.java
java -cp out AppointmentBookTest
java -cp out Server
```

```bash
curl -X POST localhost:8080/appointments -d "professional=Rojas&client=Ana&start=2027-01-04T09:00&minutes=30"
curl localhost:8080/appointments
curl -X DELETE localhost:8080/appointments/1
```

**En español:** API para agendar citas que impide cruces de horario.
