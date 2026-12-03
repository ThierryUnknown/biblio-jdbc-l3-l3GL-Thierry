package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {
    @Override
    public Student save(Student student) {
        String sql = "INSERT INTO student (student_number, last_name, first_name, email, program, level) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setStudentValues(statement, student);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) student.setId(keys.getInt(1));
            }
            return student;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter l'étudiant", e);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM student WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapRow(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver l'étudiant", e);
        }
    }

    @Override
    public List<Student> findAll() {
        List<Student> students = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM student ORDER BY last_name");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) students.add(mapRow(result));
            return students;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les étudiants", e);
        }
    }

    @Override
    public boolean update(Student student) {
        String sql = "UPDATE student SET student_number = ?, last_name = ?, first_name = ?, email = ?, program = ?, level = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setStudentValues(statement, student);
            statement.setInt(7, student.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'étudiant", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM student WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'étudiant (des emprunts peuvent lui être associés)", e);
        }
    }

    @Override
    public List<Student> findByKeyword(String keyword) {
        String sql = "SELECT * FROM student WHERE LOWER(student_number) LIKE ? OR LOWER(last_name) LIKE ? ORDER BY last_name";
        String search = "%" + keyword.toLowerCase() + "%";
        List<Student> students = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, search);
            statement.setString(2, search);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) students.add(mapRow(result));
            }
            return students;
        } catch (SQLException e) {
            throw new DaoException("Impossible de rechercher l'étudiant", e);
        }
    }

    @Override
    public List<Loan> findLoanHistory(int studentId) {
        String sql = "SELECT l.*, s.first_name, s.last_name, b.title FROM loan l "
                + "JOIN student s ON s.id = l.student_id JOIN book b ON b.id = l.book_id "
                + "WHERE l.student_id = ? ORDER BY l.loan_date DESC";
        List<Loan> loans = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Loan loan = mapLoan(result);
                    loan.setStudentName(result.getString("first_name") + " " + result.getString("last_name"));
                    loan.setBookTitle(result.getString("title"));
                    loans.add(loan);
                }
            }
            return loans;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire l'historique de l'étudiant", e);
        }
    }

    private void setStudentValues(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.getStudentNumber());
        statement.setString(2, student.getLastName());
        statement.setString(3, student.getFirstName());
        statement.setString(4, student.getEmail());
        statement.setString(5, student.getProgram());
        statement.setString(6, student.getLevel());
    }

    private Student mapRow(ResultSet result) throws SQLException {
        return new Student(result.getInt("id"), result.getString("student_number"),
                result.getString("last_name"), result.getString("first_name"),
                result.getString("email"), result.getString("program"), result.getString("level"));
    }

    private Loan mapLoan(ResultSet result) throws SQLException {
        Date returnDate = result.getDate("return_date");
        return new Loan(result.getInt("id"), result.getInt("student_id"), result.getInt("book_id"),
                result.getDate("loan_date").toLocalDate(), result.getDate("due_date").toLocalDate(),
                returnDate == null ? null : returnDate.toLocalDate(), result.getInt("penalty"));
    }
}
