package sn.isi.biblio;

import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StatisticsDaoImpl;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;
import sn.isi.biblio.service.LoanService;
import sn.isi.biblio.service.StatisticsService;
import sn.isi.biblio.service.StudentService;
import sn.isi.biblio.ui.LibraryConsole;

public class Main {
    public static void main(String[] args) {
        CategoryDaoImpl categoryDao = new CategoryDaoImpl();
        AuthorDaoImpl authorDao = new AuthorDaoImpl();
        BookDaoImpl bookDao = new BookDaoImpl();
        StudentDaoImpl studentDao = new StudentDaoImpl();
        LoanDaoImpl loanDao = new LoanDaoImpl();

        LibraryConsole console = new LibraryConsole(
                new CategoryService(categoryDao),
                new AuthorService(authorDao),
                new BookService(bookDao),
                new StudentService(studentDao),
                new LoanService(bookDao, studentDao, loanDao),
                new StatisticsService(new StatisticsDaoImpl()));
        console.run();
    }
}
