# Smart Hospital Appointment Management System

Console-based Core Java application for managing doctors, patients, appointments and hospital reports.
Requires **Java 17 or newer**. No external libraries.

## Project structure
```
src/com/hospital/
├── Main.java                      entry point, wires the services together
├── model/                         records, enum, sealed interface
│   ├── Doctor, Patient, Appointment, Stats, Status
│   └── BookingResult              sealed interface (Booked / Rejected)
├── data/HospitalData.java         predefined data (List.of, Map.of)
├── service/
│   ├── DoctorService              display, search, filter (fee > 600), sort
│   ├── PatientService             search by ID
│   ├── AppointmentService         book, search, cancel, today, duplicate check
│   └── ReportService              analytics + async report
├── ui/HospitalMenu.java           console menu
└── util/                          Formats (date/time), InputUtil (input parsing)
```

## Build and run
```
# Linux / macOS
mkdir -p out && javac -d out $(find src -name "*.java")
java -cp out com.hospital.Main

# Windows (PowerShell)
mkdir out
javac -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out com.hospital.Main
```

## Features
- **Module 1:** display doctors (all / fee above Rs.600 / sorted by fee), search by specialization, search patient by ID.
- **Module 2:** book (fee calculated automatically), search by ID, cancel, list all, list today's. Duplicate doctor/date/time bookings are blocked; invalid IDs are handled with `Optional`.
- **Module 3:** totals, booked/cancelled counts, revenue, busiest doctor, group by doctor, and an async report.

## Java concepts used
| Concept | Where |
|---|---|
| Records | `model/*` |
| Sealed interface + pattern matching | `BookingResult`, `HospitalMenu.bookAppointment` |
| Switch expressions | `HospitalMenu` (menu, cancel result, doctor view) |
| Predicate, Function, Consumer, Supplier | `DoctorService`, `AppointmentService` |
| Method references | `System.out::println`, `Doctor::fee`, `patients::findById` |
| Optional | `findById` methods, input parsing |
| LocalDate / LocalTime | `AppointmentService`, `Formats` |
| `strip()`, `isBlank()` | `InputUtil`, `HospitalMenu` |
| Stream API + Collectors | `ReportService` (`groupingBy`, `counting`) |
| Callable, Future, ExecutorService | `ReportService.generateAsyncReport` |
| CompletableFuture (`thenApply`, `thenAccept`) | `ReportService`, `HospitalMenu.generateAsyncReport` |
| Text blocks and `var` | menu, report formatting, local variables |

## Sample patients
201 Rahul, 202 Sneha, 203 Anita, 204 Vikram, 205 Pooja
