package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public class LoanService {
    private final BookDao bookDao;
    private final StudentDao studentDao;
    private final LoanDao loanDao;

    public LoanService(BookDao bookDao, StudentDao studentDao, LoanDao loanDao) {
        this.bookDao = bookDao;
        this.studentDao = studentDao;
        this.loanDao = loanDao;
    }

    public Loan borrowBook(int studentId, int bookId) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                studentDao.findById(studentId)
                        .orElseThrow(() -> new BusinessRuleException("Étudiant introuvable."));
                Book book = bookDao.findById(connection, bookId)
                        .orElseThrow(() -> new BusinessRuleException("Livre introuvable."));
                if (book.getAvailableCopies() < 1) {
                    throw new BusinessRuleException("Aucun exemplaire de ce livre n'est disponible.");
                }
                if (loanDao.countOpenLoans(connection, studentId) >= 3) {
                    throw new BusinessRuleException("L'étudiant a déjà trois emprunts en cours.");
                }
                if (loanDao.hasOverdueLoans(connection, studentId)) {
                    throw new BusinessRuleException("L'étudiant doit d'abord rendre son emprunt en retard.");
                }

                LocalDate today = LocalDate.now();
                Loan loan = new Loan(0, studentId, bookId, today, today.plusDays(14), null, 0);
                loanDao.save(connection, loan);
                bookDao.decrementAvailableCopies(connection, bookId);
                connection.commit();
                return loan;
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                if (e instanceof RuntimeException runtimeException) throw runtimeException;
                throw new DaoException("Impossible d'enregistrer l'emprunt", e);
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ouvrir la transaction d'emprunt", e);
        }
    }

    public int returnBook(int loanId) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Loan loan = loanDao.findById(connection, loanId)
                        .orElseThrow(() -> new BusinessRuleException("Emprunt introuvable."));
                if (loan.getReturnDate() != null) {
                    throw new BusinessRuleException("Cet emprunt a déjà été rendu.");
                }
                int daysLate = (int) Math.max(0, ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now()));
                int penalty = daysLate * 100;
                loanDao.closeLoan(connection, loanId, penalty);
                bookDao.incrementAvailableCopies(connection, loan.getBookId());
                connection.commit();
                return penalty;
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                if (e instanceof RuntimeException runtimeException) throw runtimeException;
                throw new DaoException("Impossible d'enregistrer le retour", e);
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ouvrir la transaction de retour", e);
        }
    }

    public List<Loan> findOpenLoans() { return loanDao.findOpenLoans(); }
    public List<Loan> findOverdueLoans() { return loanDao.findOverdueLoans(); }
    public Optional<Loan> findById(int id) { return loanDao.findById(id); }

    private void rollback(Connection connection, Exception originalError) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            originalError.addSuppressed(rollbackError);
        }
    }
}
