package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDaoImpl implements AuthorDao {
    @Override
    public Author save(Author author) {
        String sql = "INSERT INTO author (last_name, first_name, nationality) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, author.getLastName());
            statement.setString(2, author.getFirstName());
            statement.setString(3, author.getNationality());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) author.setId(keys.getInt(1));
            }
            return author;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter l'auteur", e);
        }
    }

    @Override
    public Optional<Author> findById(Integer id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM author WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapRow(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver l'auteur", e);
        }
    }

    @Override
    public List<Author> findAll() {
        List<Author> authors = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM author ORDER BY last_name");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) authors.add(mapRow(result));
            return authors;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les auteurs", e);
        }
    }

    @Override
    public boolean update(Author author) {
        String sql = "UPDATE author SET last_name = ?, first_name = ?, nationality = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, author.getLastName());
            statement.setString(2, author.getFirstName());
            statement.setString(3, author.getNationality());
            statement.setInt(4, author.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'auteur", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM author WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'auteur (vérifiez qu'il n'a pas de livre)", e);
        }
    }

    @Override
    public List<Author> findByName(String keyword) {
        List<Author> authors = new ArrayList<>();
        String sql = "SELECT * FROM author WHERE LOWER(last_name) LIKE ? ORDER BY last_name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) authors.add(mapRow(result));
            }
            return authors;
        } catch (SQLException e) {
            throw new DaoException("Impossible de rechercher l'auteur", e);
        }
    }

    @Override
    public List<Book> findBooksByAuthor(int authorId) {
        String sql = "SELECT b.*, c.label AS category_label, CONCAT(a.first_name, ' ', a.last_name) AS author_name "
                + "FROM book b JOIN category c ON c.id = b.category_id JOIN author a ON a.id = b.author_id "
                + "WHERE a.id = ? ORDER BY b.title";
        List<Book> books = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, authorId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) books.add(mapBookRow(result));
            }
            return books;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les livres de l'auteur", e);
        }
    }

    private Author mapRow(ResultSet result) throws SQLException {
        return new Author(result.getInt("id"), result.getString("last_name"),
                result.getString("first_name"), result.getString("nationality"));
    }

    private Book mapBookRow(ResultSet result) throws SQLException {
        Book book = new Book(result.getInt("id"), result.getString("isbn"), result.getString("title"),
                (Integer) result.getObject("publication_year"), result.getString("publisher"),
                (Integer) result.getObject("page_count"), result.getInt("total_copies"),
                result.getInt("available_copies"), result.getInt("category_id"), result.getInt("author_id"));
        book.setCategoryLabel(result.getString("category_label"));
        book.setAuthorName(result.getString("author_name"));
        return book;
    }
}
