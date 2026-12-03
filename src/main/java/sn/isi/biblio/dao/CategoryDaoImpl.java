package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Statistic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDaoImpl implements CategoryDao {
    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO category (label) VALUES (?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, category.getLabel());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) category.setId(keys.getInt(1));
            }
            return category;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter la catégorie", e);
        }
    }

    @Override
    public Optional<Category> findById(Integer id) {
        String sql = "SELECT id, label FROM category WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapRow(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver la catégorie", e);
        }
    }

    @Override
    public List<Category> findAll() {
        List<Category> categories = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT id, label FROM category ORDER BY label");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) categories.add(mapRow(result));
            return categories;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les catégories", e);
        }
    }

    @Override
    public boolean update(Category category) {
        String sql = "UPDATE category SET label = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.getLabel());
            statement.setInt(2, category.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier la catégorie", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM category WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer la catégorie", e);
        }
    }

    @Override
    public List<Statistic> findAllWithBookCount() {
        String sql = "SELECT c.label, COUNT(b.id) AS book_count FROM category c "
                + "LEFT JOIN book b ON b.category_id = c.id GROUP BY c.id, c.label ORDER BY c.label";
        List<Statistic> resultList = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) resultList.add(new Statistic(result.getString("label"), result.getInt("book_count")));
            return resultList;
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les livres par catégorie", e);
        }
    }

    @Override
    public boolean hasBooks(int categoryId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT 1 FROM book WHERE category_id = ?")) {
            statement.setInt(1, categoryId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de vérifier les livres de la catégorie", e);
        }
    }

    private Category mapRow(ResultSet result) throws SQLException {
        return new Category(result.getInt("id"), result.getString("label"));
    }
}
