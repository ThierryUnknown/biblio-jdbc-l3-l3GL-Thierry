package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {
    private static final String DETAIL_QUERY = "SELECT b.*, c.label AS category_label, "
            + "CONCAT(a.first_name, ' ', a.last_name) AS author_name FROM book b "
            + "JOIN category c ON c.id = b.category_id JOIN author a ON a.id = b.author_id ";

    @Override
    public Book save(Book book) {
        String sql = "INSERT INTO book (isbn, title, publication_year, publisher, page_count, total_copies, "
                + "available_copies, category_id, author_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setBookValues(statement, book);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) book.setId(keys.getInt(1));
            }
            return book;
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter le livre", e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DETAIL_QUERY + "WHERE b.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapRow(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver le livre", e);
        }
    }

    @Override
    public List<Book> findAll() {
        List<Book> books = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DETAIL_QUERY + "ORDER BY b.title");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) books.add(mapRow(result));
            return books;
        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les livres", e);
        }
    }

    @Override
    public boolean update(Book book) {
        String sql = "UPDATE book SET isbn = ?, title = ?, publication_year = ?, publisher = ?, page_count = ?, "
                + "total_copies = ?, available_copies = ?, category_id = ?, author_id = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setBookValues(statement, book);
            statement.setInt(10, book.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier le livre", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM book WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer le livre (vérifiez les emprunts associés)", e);
        }
    }

    @Override
    public List<Book> findByKeyword(String keyword) {
        String sql = DETAIL_QUERY + "WHERE LOWER(b.title) LIKE ? OR LOWER(b.isbn) LIKE ? "
                + "OR LOWER(a.last_name) LIKE ? OR LOWER(c.label) LIKE ? ORDER BY b.title";
        String search = "%" + keyword.toLowerCase() + "%";
        List<Book> books = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) statement.setString(i, search);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) books.add(mapRow(result));
            }
            return books;
        } catch (SQLException e) {
            throw new DaoException("Impossible de rechercher les livres", e);
        }
    }

    @Override
    public Optional<Book> findDetailedById(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DETAIL_QUERY + "WHERE b.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapRow(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de trouver le détail du livre", e);
        }
    }

    @Override
    public Optional<Book> findById(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DETAIL_QUERY + "WHERE b.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapRow(result)) : Optional.empty();
            }
        }
    }

    @Override
    public boolean hasOpenLoans(int bookId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM loan WHERE book_id = ? AND return_date IS NULL")) {
            statement.setInt(1, bookId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de vérifier les emprunts du livre", e);
        }
    }

    @Override
    public void decrementAvailableCopies(Connection connection, int bookId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE book SET available_copies = available_copies - 1 WHERE id = ? AND available_copies > 0")) {
            statement.setInt(1, bookId);
            if (statement.executeUpdate() != 1) throw new SQLException("Aucun exemplaire disponible");
        }
    }

    @Override
    public void incrementAvailableCopies(Connection connection, int bookId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE book SET available_copies = available_copies + 1 WHERE id = ? AND available_copies < total_copies")) {
            statement.setInt(1, bookId);
            if (statement.executeUpdate() != 1) throw new SQLException("Le stock du livre ne peut pas être augmenté");
        }
    }

    private void setBookValues(PreparedStatement statement, Book book) throws SQLException {
        statement.setString(1, book.getIsbn());
        statement.setString(2, book.getTitle());
        if (book.getPublicationYear() == null) statement.setNull(3, java.sql.Types.INTEGER);
        else statement.setInt(3, book.getPublicationYear());
        statement.setString(4, book.getPublisher());
        if (book.getPageCount() == null) statement.setNull(5, java.sql.Types.INTEGER);
        else statement.setInt(5, book.getPageCount());
        statement.setInt(6, book.getTotalCopies());
        statement.setInt(7, book.getAvailableCopies());
        statement.setInt(8, book.getCategoryId());
        statement.setInt(9, book.getAuthorId());
    }

    private Book mapRow(ResultSet result) throws SQLException {
        Book book = new Book(result.getInt("id"), result.getString("isbn"), result.getString("title"),
                (Integer) result.getObject("publication_year"), result.getString("publisher"),
                (Integer) result.getObject("page_count"), result.getInt("total_copies"),
                result.getInt("available_copies"), result.getInt("category_id"), result.getInt("author_id"));
        book.setCategoryLabel(result.getString("category_label"));
        book.setAuthorName(result.getString("author_name"));
        return book;
    }
}
