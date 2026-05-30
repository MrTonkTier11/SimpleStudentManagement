# Student Record Management System

Simple JavaFX + JDBC + PostgreSQL CRUD application for managing student records.

## Features

- Add student records.
- Display all records in a JavaFX `TableView`.
- Click a row to load it into the form.
- Update the selected student.
- Delete the selected student.
- Clear the form.
- Validate that name, course, and year level are provided.

## Database Setup

Install and start PostgreSQL. The app expects this default database configuration:

```properties
db.host=localhost
db.port=5432
db.name=studentdb
db.user=postgres
db.password=
```

Edit `config.properties` if your PostgreSQL password or username is different. You can also use environment variables:
The app also reads a local `.env` file, which is ignored by Git so your password is not committed.

```powershell
$env:STUDENT_DB_USER = "postgres"
$env:STUDENT_DB_PASSWORD = "your_password"
```

Example `.env`:

```properties
STUDENT_DB_HOST=localhost
STUDENT_DB_PORT=5432
STUDENT_DB_NAME=studentdb
STUDENT_DB_USER=postgres
STUDENT_DB_PASSWORD=your_password
```

The app automatically creates the `students` table. If `studentdb` does not exist, it also tries to create it by connecting to the default `postgres` database.

You can also run `schema.sql` manually in `psql` or pgAdmin.

The database stores `year_level` as an integer from `1` to `4`, matching the activity's table definition. The GUI displays those values as `1st Year`, `2nd Year`, `3rd Year`, and `4th Year`.

## Run Without Maven

This project includes PowerShell scripts because Maven is not required on this machine.

```powershell
.\run.ps1
```

The first run downloads JavaFX and the PostgreSQL JDBC driver into `lib`, compiles the app into `build\classes`, and opens the GUI.

## Maven Users

If Maven is installed, this should also work:

```powershell
mvn javafx:run
```

## Main Files

- `src/main/java/studentrecords/MainApp.java` starts the JavaFX app.
- `src/main/java/studentrecords/Controller.java` contains the CRUD logic.
- `src/main/java/studentrecords/DBConnection.java` reads database settings and opens JDBC connections.
- `src/main/resources/studentrecords/main.fxml` contains the simple GUI layout.
