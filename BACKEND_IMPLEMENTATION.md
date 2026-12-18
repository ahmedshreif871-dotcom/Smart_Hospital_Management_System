# Patient and Doctor Backend

## What was added
- Patient and Doctor model classes.
- Repository interfaces and plain-text file implementations.
- Service classes for validation, ID generation, searching, editing and deactivation.
- Department text-file management with the seven sample departments.
- Swing patient and doctor panels connected to the services.
- Appointment validation now checks the same stored patient and doctor records rather than accepting arbitrary IDs.

## Text storage
The application uses `data/patients.txt`, `data/doctors.txt`, and `data/departments.txt`. These are ordinary human-readable text files. A pipe (`|`) separates fields. Do not manually place a pipe inside a field. The repository writes the full updated list when a record changes. Patient and doctor records are deactivated, not deleted.

## SOLID examples in this implementation
- **Single Responsibility:** `Patient` and `Doctor` hold entity data; service classes validate/use cases; repository classes handle file access; Swing panels handle display and user interaction.
- **Open/Closed:** services depend on repository interfaces. A different storage implementation can be introduced without rewriting service rules. New departments are data entries in `departments.txt`, not new Java branches.
- **Liskov Substitution:** `TextPatientRepository` can be used anywhere `PatientRepository` is expected; likewise for doctors.
- **Interface Segregation:** `PatientRepository` and `DoctorRepository` expose only the operations needed by their own entity. Appointment lookups are also split into patient and doctor interfaces in `AppointmentService`.
- **Dependency Inversion:** `PatientService` receives `PatientRepository`; `DoctorService` receives `DoctorRepository` and `DepartmentRepository`. Business rules do not open files directly.

## Run
Open `code` as a Maven project and run `Main`. Java 17 or newer is required. The data path helper supports running from the project root or from the `code` directory.

## Notes
Appointment records remain in the existing in-memory appointment repository. This change deliberately limits persistent storage work to the requested patient, doctor and department modules. Appointment lookups now use persisted patient and doctor data.
