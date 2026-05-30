package studentrecords;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Optional;

public class Controller {
    @FXML private TextField txtName;
    @FXML private TextField txtCourse;
    @FXML private ChoiceBox<YearLevel> cbYear;
    @FXML private TableView<Student> tableView;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, String> colCourse;
    @FXML private TableColumn<Student, String> colYear;
    @FXML private Label statusLabel;

    private final ObservableList<Student> students = FXCollections.observableArrayList();
    private int selectedId = -1;

    @FXML
    private void initialize() {
        cbYear.setItems(FXCollections.observableArrayList(YearLevel.values()));

        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colCourse.setCellValueFactory(data -> data.getValue().courseProperty());
        colYear.setCellValueFactory(data -> data.getValue().yearLevelProperty());
        tableView.setItems(students);

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {
            if (selected != null) {
                selectedId = selected.getId();
                txtName.setText(selected.getName());
                txtCourse.setText(selected.getCourse());
                cbYear.setValue(findYearLevel(selected.getYearLevel()));
                setStatus("Selected student ID " + selectedId + ".");
            }
        });

        try {
            DBConnection.initializeDatabase();
            loadData();
            setStatus("Connected to " + DBConnection.databaseUrl());
        } catch (Exception ex) {
            showError("Database connection failed", readableDatabaseError(ex));
            setStatus("Database connection failed. Check PostgreSQL and config.properties.");
        }
    }

    @FXML
    private void addStudent() {
        if (!formIsValid()) {
            return;
        }

        String sql = "INSERT INTO students(name, course, year_level) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            fillStudentStatement(stmt);
            stmt.executeUpdate();
            loadData();
            clearFields();
            setStatus("Student added.");
        } catch (Exception ex) {
            showError("Add failed", ex.getMessage());
        }
    }

    @FXML
    private void updateStudent() {
        if (!hasSelectedStudent() || !formIsValid()) {
            return;
        }

        String sql = "UPDATE students SET name = ?, course = ?, year_level = ? WHERE id = ?";
        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            fillStudentStatement(stmt);
            stmt.setInt(4, selectedId);
            stmt.executeUpdate();
            loadData();
            clearFields();
            setStatus("Student updated.");
        } catch (Exception ex) {
            showError("Update failed", ex.getMessage());
        }
    }

    @FXML
    private void deleteStudent() {
        if (!hasSelectedStudent()) {
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Student");
        confirm.setHeaderText("Delete selected student?");
        confirm.setContentText("This cannot be undone.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DBConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, selectedId);
            stmt.executeUpdate();
            loadData();
            clearFields();
            setStatus("Student deleted.");
        } catch (Exception ex) {
            showError("Delete failed", ex.getMessage());
        }
    }

    @FXML
    private void clearFields() {
        txtName.clear();
        txtCourse.clear();
        cbYear.setValue(null);
        selectedId = -1;
        tableView.getSelectionModel().clearSelection();
        setStatus("Ready.");
    }

    private void loadData() {
        students.clear();
        String sql = "SELECT id, name, course, year_level FROM students ORDER BY id";

        try (Connection conn = DBConnection.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                students.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        YearLevel.displayValue(rs.getString("year_level"))
                ));
            }
        } catch (Exception ex) {
            showError("Load failed", ex.getMessage());
        }
    }

    private void fillStudentStatement(PreparedStatement stmt) throws Exception {
        stmt.setString(1, txtName.getText().trim());
        stmt.setString(2, txtCourse.getText().trim());
        stmt.setInt(3, cbYear.getValue().getValue());
    }

    private boolean formIsValid() {
        if (txtName.getText().trim().isEmpty()) {
            showError("Missing name", "Please enter the student's name.");
            return false;
        }
        if (txtCourse.getText().trim().isEmpty()) {
            showError("Missing course", "Please enter the student's course.");
            return false;
        }
        if (cbYear.getValue() == null) {
            showError("Missing year level", "Please choose a year level.");
            return false;
        }
        return true;
    }

    private boolean hasSelectedStudent() {
        if (selectedId == -1) {
            showError("No selected student", "Select a row in the table first.");
            return false;
        }
        return true;
    }

    private YearLevel findYearLevel(String label) {
        return YearLevel.fromDatabaseValue(label);
    }

    private String readableDatabaseError(Exception ex) {
        String message = ex.getMessage();
        if (message == null || message.isBlank()) {
            return ex.getClass().getSimpleName();
        }
        return message + "\n\nExpected database: " + DBConnection.databaseUrl();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }
}
