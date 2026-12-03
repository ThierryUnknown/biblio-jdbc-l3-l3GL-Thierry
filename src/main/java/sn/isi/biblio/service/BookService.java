package sn.isi.biblio.service;

import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Book;

import java.util.List;
import java.util.Optional;

public class BookService {
    private final BookDao bookDao;

    public BookService(BookDao bookDao) {
        this.bookDao = bookDao;
    }

    public Book add(Book book) {
        validate(book);
        book.setAvailableCopies(book.getTotalCopies());
        return bookDao.save(book);
    }

    public boolean update(Book book) {
        validate(book);
        Book existing = bookDao.findById(book.getId())
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable."));
        int borrowedCopies = existing.getTotalCopies() - existing.getAvailableCopies();
        if (book.getTotalCopies() < borrowedCopies) {
            throw new BusinessRuleException("Le total ne peut pas être inférieur aux exemplaires actuellement empruntés.");
        }
        book.setAvailableCopies(book.getTotalCopies() - borrowedCopies);
        return bookDao.update(book);
    }

    public boolean delete(int id) {
        if (bookDao.hasOpenLoans(id)) {
            throw new BusinessRuleException("Ce livre ne peut pas être supprimé : un emprunt est encore en cours.");
        }
        return bookDao.deleteById(id);
    }

    public List<Book> findAll() { return bookDao.findAll(); }
    public List<Book> findByKeyword(String keyword) { return bookDao.findByKeyword(keyword); }
    public Optional<Book> findDetailedById(int id) { return bookDao.findDetailedById(id); }

    private void validate(Book book) {
        if (book.getIsbn() == null || book.getIsbn().isBlank()) throw new BusinessRuleException("L'ISBN est obligatoire.");
        if (book.getTitle() == null || book.getTitle().isBlank()) throw new BusinessRuleException("Le titre est obligatoire.");
        if (book.getTotalCopies() < 0) throw new BusinessRuleException("Le nombre d'exemplaires ne peut pas être négatif.");
        if (book.getPageCount() != null && book.getPageCount() <= 0) throw new BusinessRuleException("Le nombre de pages doit être positif.");
        book.setIsbn(book.getIsbn().trim());
        book.setTitle(book.getTitle().trim());
    }
}
