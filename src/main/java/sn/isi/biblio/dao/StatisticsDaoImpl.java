package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Statistic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatisticsDaoImpl implements StatisticsDao {
    @Override
    public List<Statistic> findMostBorrowedBooks() {
        return findStatistics("SELECT b.title AS label, COUNT(l.id) AS total FROM book b "
                + "LEFT JOIN loan l ON l.book_id = b.id GROUP BY b.id, b.title ORDER BY total DESC, b.title LIMIT 5");
    }

    @Override
    public List<Statistic> findLoansByCategory() {
        return findStatistics("SELECT c.label AS label, COUNT(l.id) AS total FROM category c "
                + "LEFT JOIN book b ON b.category_id = c.id LEFT JOIN loan l ON l.book_id = b.id "
                + "GROUP BY c.id, c.label ORDER BY c.label");
    }

    @Override
    public List<Statistic> findMostActiveStudents() {
        return findStatistics("SELECT CONCAT(s.first_name, ' ', s.last_name) AS label, COUNT(l.id) AS total "
                + "FROM student s LEFT JOIN loan l ON l.student_id = s.id GROUP BY s.id, s.first_name, s.last_name "
                + "ORDER BY total DESC, label LIMIT 5");
    }

    @Override
    public double getOccupancyRate() {
        String sql = "SELECT CASE WHEN COALESCE(SUM(total_copies), 0) = 0 THEN 0 "
                + "ELSE SUM(total_copies - available_copies) * 100.0 / SUM(total_copies) END AS rate FROM book";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getDouble("rate");
        } catch (SQLException e) {
            throw new DaoException("Impossible de calculer le taux d'occupation", e);
        }
    }

    private List<Statistic> findStatistics(String sql) {
        List<Statistic> statistics = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) statistics.add(new Statistic(result.getString("label"), result.getInt("total")));
            return statistics;
        } catch (SQLException e) {
            throw new DaoException("Impossible de calculer les statistiques", e);
        }
    }
}
