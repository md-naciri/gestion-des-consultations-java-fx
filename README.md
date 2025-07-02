# Gestion Consultation

JavaFX application for managing medical consultations and patients.

## Features

- Patient management (add, edit, delete, search)
- Consultation scheduling and tracking
- Clean and modern interface

## Setup

1. Create MySQL database `db_cabinet`
2. Run these SQL commands:

```sql
CREATE TABLE PATIENTS (
    id_patient INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    tel VARCHAR(20)
);

CREATE TABLE CONSULTATION (
    id_consultation INT AUTO_INCREMENT PRIMARY KEY,
    date_consultation DATE NOT NULL,
    description TEXT,
    id_patient INT,
    FOREIGN KEY (id_patient) REFERENCES PATIENTS(id_patient) ON DELETE CASCADE
);
```

3. Update database connection in `DatabaseConnection.java`
4. Run: `mvn clean javafx:run`

## Tech Stack

- JavaFX 21
- MySQL
- Maven