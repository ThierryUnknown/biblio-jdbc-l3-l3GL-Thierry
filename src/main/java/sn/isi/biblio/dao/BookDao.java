package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {
    List<Book> findByKeyword(String keyword);
    Optional<Book> findDetailedById(int id);
    Optional<Book> findById(Connection connection, int id) throws SQLException;
    boolean hasOpenLoans(int bookId);
    void decrementAvailableCopies(Connection connection, int bookId) throws SQLException;
    void incrementAvailableCopies(Connection connection, int bookId) throws SQLException;
}
