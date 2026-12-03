package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;

import java.util.List;

public class AuthorService {
    private final AuthorDao authorDao;

    public AuthorService(AuthorDao authorDao) {
        this.authorDao = authorDao;
    }

    public Author add(String lastName, String firstName, String nationality) {
        requireName(lastName);
        return authorDao.save(new Author(0, lastName.trim(), blankToNull(firstName), blankToNull(nationality)));
    }

    public boolean update(int id, String lastName, String firstName, String nationality) {
        requireName(lastName);
        return authorDao.update(new Author(id, lastName.trim(), blankToNull(firstName), blankToNull(nationality)));
    }

    public boolean delete(int id) { return authorDao.deleteById(id); }
    public List<Author> findAll() { return authorDao.findAll(); }
    public List<Author> findByName(String keyword) { return authorDao.findByName(keyword); }
    public List<Book> findBooksByAuthor(int id) { return authorDao.findBooksByAuthor(id); }

    private void requireName(String value) {
        if (value == null || value.isBlank()) throw new BusinessRuleException("Le nom de l'auteur est obligatoire.");
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
