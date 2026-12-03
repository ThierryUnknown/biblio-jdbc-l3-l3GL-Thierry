package sn.isi.biblio.model;

import java.time.LocalDate;

public class Loan {
    private int id;
    private int studentId;
    private int bookId;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int penalty;
    private int lateDays;
    private String studentName;
    private String bookTitle;

    public Loan() {
    }

    public Loan(int id, int studentId, int bookId, LocalDate loanDate, LocalDate dueDate,
                LocalDate returnDate, int penalty) {
        this.id = id;
        this.studentId = studentId;
        this.bookId = bookId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.penalty = penalty;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public LocalDate getLoanDate() { return loanDate; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public int getPenalty() { return penalty; }
    public void setPenalty(int penalty) { this.penalty = penalty; }
    public int getLateDays() { return lateDays; }
    public void setLateDays(int lateDays) { this.lateDays = lateDays; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    @Override
    public String toString() {
        return "Emprunt " + id + " | étudiant : " + (studentName == null ? studentId : studentName)
                + " | livre : " + (bookTitle == null ? bookId : bookTitle) + " | du " + loanDate
                + " au " + dueDate + " | retour : " + (returnDate == null ? "en cours" : returnDate)
                + (lateDays > 0 ? " | retard : " + lateDays + " jour(s)" : "")
                + (penalty > 0 ? " | pénalité : " + penalty + " FCFA" : "");
    }
}
