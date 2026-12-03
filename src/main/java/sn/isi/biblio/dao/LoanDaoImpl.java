package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {
    private static final String LOAN_QUERY = "SELECT l.*, CONCAT(s.first_name, ' ', s.last_name) AS student_name, "
            + "b.title AS book_title FROM loan l JOIN student s ON s.id = l.student_id "
            + "JOIN book b ON b.id = l.book_id ";
    private static final String OVERDUE_QUERY = "SELECT l.*, CONCAT(s.first_name, ' ', s.last_name) AS student_name, "
            + "b.title AS book_title, CURRENT_DATE - l.due_date AS days_late FROM loan l "
            + "JOIN student s ON s.id = l.student_id JOIN book b ON b.id = l.book_id ";

    @Override
    public Loan save(Loan loan) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return save(connection, loan);
        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer l'emprunt", e);
        }
    }

    @Override
    public Loan save(Connection connection, Loan loan) throws SQLException {
        String sql = "INSERT INTO loan (student_id, book_id, loan_date, due_date, penalty) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, loan.getStudentId());
            statement.setInt(2, loan.getBookId());
            statement.setDate(3, Date.valueOf(loan.getLoanDate()));
            statement.setDate(4, Date.valueOf(loan.getDueDate()));
            statement.setInt(5, loan.getPenalty());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) loan.setId(keys.getInt(1));
            }
            return loan;
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return findById(connection, id);
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver l'emprunt", e);
        }
    }

    @Override
    public Optional<Loan> findById(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM loan WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapRow(result)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Loan> findAll() {
        return findLoans(LOAN_QUERY + "ORDER BY l.loan_date DESC", false);
    }

    @Override
    public boolean update(Loan loan) {
        String sql = "UPDATE loan SET student_id = ?, book_id = ?, loan_date = ?, due_date = ?, return_date = ?, penalty = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loan.getStudentId());
            statement.setInt(2, loan.getBookId());
            statement.setDate(3, Date.valueOf(loan.getLoanDate()));
            statement.setDate(4, Date.valueOf(loan.getDueDate()));
            if (loan.getReturnDate() == null) statement.setNull(5, java.sql.Types.DATE);
            else statement.setDate(5, Date.valueOf(loan.getReturnDate()));
            statement.setInt(6, loan.getPenalty());
            statement.setInt(7, loan.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'emprunt", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM loan WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'emprunt", e);
        }
    }

    @Override
    public int countOpenLoans(Connection connection, int studentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL")) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    @Override
    public boolean hasOverdueLoans(Connection connection, int studentId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM loan WHERE student_id = ? AND return_date IS NULL AND due_date < CURRENT_DATE")) {
            statement.setInt(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    @Override
    public void closeLoan(Connection connection, int loanId, int penalty) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE loan SET return_date = CURRENT_DATE, penalty = ? WHERE id = ? AND return_date IS NULL")) {
            statement.setInt(1, penalty);
            statement.setInt(2, loanId);
            if (statement.executeUpdate() != 1) throw new SQLException("Cet emprunt est déjà rendu ou n'existe pas");
        }
    }

    @Override
    public List<Loan> findOpenLoans() {
        return findLoans(LOAN_QUERY + "WHERE l.return_date IS NULL ORDER BY l.due_date", false);
    }

    @Override
    public List<Loan> findOverdueLoans() {
        return findLoans(OVERDUE_QUERY + "WHERE l.return_date IS NULL AND l.due_date < CURRENT_DATE ORDER BY l.due_date", true);
    }

    private List<Loan> findLoans(String sql, boolean hasLateDays) {
        List<Loan> loans = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Loan loan = mapRow(result);
                loan.setStudentName(result.getString("student_name"));
                loan.setBookTitle(result.getString("book_title"));
                if (hasLateDays) loan.setLateDays(result.getInt("days_late"));
                loans.add(loan);
            }
            return loans;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les emprunts", e);
        }
    }

    private Loan mapRow(ResultSet result) throws SQLException {
        Date returnDate = result.getDate("return_date");
        return new Loan(result.getInt("id"), result.getInt("student_id"), result.getInt("book_id"),
                result.getDate("loan_date").toLocalDate(), result.getDate("due_date").toLocalDate(),
                returnDate == null ? null : returnDate.toLocalDate(), result.getInt("penalty"));
    }
}
