package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan, Integer> {
    Loan save(Connection connection, Loan loan) throws SQLException;
    Optional<Loan> findById(Connection connection, int id) throws SQLException;
    int countOpenLoans(Connection connection, int studentId) throws SQLException;
    boolean hasOverdueLoans(Connection connection, int studentId) throws SQLException;
    void closeLoan(Connection connection, int loanId, int penalty) throws SQLException;
    List<Loan> findOpenLoans();
    List<Loan> findOverdueLoans();
}
