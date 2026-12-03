package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Statistic;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;
import sn.isi.biblio.service.LoanService;
import sn.isi.biblio.service.StatisticsService;
import sn.isi.biblio.service.StudentService;

import java.util.List;
import java.util.Scanner;

public class LibraryConsole {
    private final Scanner scanner = new Scanner(System.in);
    private final CategoryService categoryService;
    private final AuthorService authorService;
    private final BookService bookService;
    private final StudentService studentService;
    private final LoanService loanService;
    private final StatisticsService statisticsService;

    public LibraryConsole(CategoryService categoryService, AuthorService authorService, BookService bookService,
                          StudentService studentService, LoanService loanService, StatisticsService statisticsService) {
        this.categoryService = categoryService;
        this.authorService = authorService;
        this.bookService = bookService;
        this.studentService = studentService;
        this.loanService = loanService;
        this.statisticsService = statisticsService;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Bibliothèque universitaire ===");
            System.out.println("1. Catégories  2. Auteurs  3. Livres  4. Étudiants");
            System.out.println("5. Emprunts  6. Statistiques  0. Quitter");
            int choice = readInt("Choix : ");
            try {
                switch (choice) {
                    case 1 -> categoryMenu();
                    case 2 -> authorMenu();
                    case 3 -> bookMenu();
                    case 4 -> studentMenu();
                    case 5 -> loanMenu();
                    case 6 -> statisticsMenu();
                    case 0 -> running = false;
                    default -> System.out.println("Choix invalide.");
                }
            } catch (BusinessRuleException | DaoException | IllegalStateException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
        System.out.println("Au revoir.");
    }

    private void categoryMenu() {
        System.out.println("\n-- Catégories -- 1. Liste  2. Ajouter  3. Modifier  4. Supprimer  0. Retour");
        switch (readInt("Choix : ")) {
            case 1 -> printList(categoryService.findAllWithBookCount());
            case 2 -> System.out.println("Ajoutée : " + categoryService.add(readText("Libellé : ")));
            case 3 -> showResult(categoryService.update(readInt("ID : "), readText("Nouveau libellé : ")));
            case 4 -> showResult(categoryService.delete(readInt("ID : ")));
            case 0 -> { }
            default -> System.out.println("Choix invalide.");
        }
    }

    private void authorMenu() {
        System.out.println("\n-- Auteurs -- 1. Liste  2. Ajouter  3. Modifier  4. Supprimer  5. Rechercher  6. Livres d'un auteur  0. Retour");
        switch (readInt("Choix : ")) {
            case 1 -> printList(authorService.findAll());
            case 2 -> System.out.println("Ajouté : " + authorService.add(readText("Nom : "), readText("Prénom : "), readText("Nationalité : ")));
            case 3 -> {
                int id = readInt("ID : ");
                showResult(authorService.update(id, readText("Nom : "), readText("Prénom : "), readText("Nationalité : ")));
            }
            case 4 -> showResult(authorService.delete(readInt("ID : ")));
            case 5 -> printList(authorService.findByName(readText("Nom à rechercher : ")));
            case 6 -> printList(authorService.findBooksByAuthor(readInt("ID de l'auteur : ")));
            case 0 -> { }
            default -> System.out.println("Choix invalide.");
        }
    }

    private void bookMenu() {
        System.out.println("\n-- Livres -- 1. Liste  2. Ajouter  3. Modifier  4. Supprimer  5. Rechercher  6. Détail  0. Retour");
        switch (readInt("Choix : ")) {
            case 1 -> printList(bookService.findAll());
            case 2 -> System.out.println("Ajouté : " + bookService.add(readBook(0)));
            case 3 -> showResult(bookService.update(readBook(readInt("ID du livre : "))));
            case 4 -> showResult(bookService.delete(readInt("ID : ")));
            case 5 -> printList(bookService.findByKeyword(readText("Titre, ISBN, auteur ou catégorie : ")));
            case 6 -> bookService.findDetailedById(readInt("ID : ")).ifPresentOrElse(
                    System.out::println, () -> System.out.println("Livre introuvable."));
            case 0 -> { }
            default -> System.out.println("Choix invalide.");
        }
    }

    private void studentMenu() {
        System.out.println("\n-- Étudiants -- 1. Liste  2. Ajouter  3. Modifier  4. Supprimer  5. Rechercher  6. Historique  0. Retour");
        switch (readInt("Choix : ")) {
            case 1 -> printList(studentService.findAll());
            case 2 -> System.out.println("Ajouté : " + studentService.add(readStudent(0)));
            case 3 -> showResult(studentService.update(readStudent(readInt("ID de l'étudiant : "))));
            case 4 -> showResult(studentService.delete(readInt("ID : ")));
            case 5 -> printList(studentService.findByKeyword(readText("Matricule ou nom : ")));
            case 6 -> printList(studentService.findLoanHistory(readInt("ID de l'étudiant : ")));
            case 0 -> { }
            default -> System.out.println("Choix invalide.");
        }
    }

    private void loanMenu() {
        System.out.println("\n-- Emprunts -- 1. Emprunter  2. Retourner  3. En cours  4. En retard  0. Retour");
        switch (readInt("Choix : ")) {
            case 1 -> {
                Loan loan = loanService.borrowBook(readInt("ID étudiant : "), readInt("ID livre : "));
                System.out.println("Emprunt enregistré : " + loan);
            }
            case 2 -> {
                int penalty = loanService.returnBook(readInt("ID de l'emprunt : "));
                System.out.println("Retour enregistré. Pénalité : " + penalty + " FCFA.");
            }
            case 3 -> printList(loanService.findOpenLoans());
            case 4 -> printList(loanService.findOverdueLoans());
            case 0 -> { }
            default -> System.out.println("Choix invalide.");
        }
    }

    private void statisticsMenu() {
        System.out.println("\n-- Statistiques (calculées en SQL) --");
        printStatistics("Livres les plus empruntés", statisticsService.mostBorrowedBooks());
        printStatistics("Emprunts par catégorie", statisticsService.loansByCategory());
        printStatistics("Étudiants les plus actifs", statisticsService.mostActiveStudents());
        System.out.printf("Taux d'occupation du fonds : %.1f %%\n", statisticsService.occupancyRate());
    }

    private Book readBook(int id) {
        String isbn = readText("ISBN : ");
        String title = readText("Titre : ");
        Integer year = readOptionalInt("Année de publication (vide si inconnue) : ");
        String publisher = readText("Éditeur : ");
        Integer pages = readOptionalInt("Nombre de pages (vide si inconnu) : ");
        int total = readInt("Nombre total d'exemplaires : ");
        int categoryId = readInt("ID catégorie : ");
        int authorId = readInt("ID auteur : ");
        return new Book(id, isbn, title, year, publisher, pages, total, total, categoryId, authorId);
    }

    private Student readStudent(int id) {
        return new Student(id, readText("Matricule : "), readText("Nom : "), readText("Prénom : "),
                readText("E-mail : "), readText("Filière : "), readText("Niveau (L1-L2-L3-M1-M2) : ").toUpperCase());
    }

    private String readText(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }

    private int readInt(String label) {
        while (true) {
            String value = readText(label);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Entrez un nombre entier.");
            }
        }
    }

    private Integer readOptionalInt(String label) {
        while (true) {
            String value = readText(label);
            if (value.isBlank()) return null;
            try {
                return Integer.valueOf(value);
            } catch (NumberFormatException e) {
                System.out.println("Entrez un nombre entier ou laissez vide.");
            }
        }
    }

    private void showResult(boolean updated) {
        System.out.println(updated ? "Opération effectuée." : "Aucun élément trouvé avec cet identifiant.");
    }

    private void printList(List<?> values) {
        if (values.isEmpty()) {
            System.out.println("Aucun résultat.");
            return;
        }
        values.forEach(System.out::println);
    }

    private void printStatistics(String title, List<Statistic> values) {
        System.out.println("\n" + title + " :");
        for (Statistic statistic : values) {
            System.out.println("- " + statistic.getLabel() + " : " + statistic.getCount());
        }
    }
}
