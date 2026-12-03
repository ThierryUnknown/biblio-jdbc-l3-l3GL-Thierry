package sn.isi.biblio.service;

import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.util.List;

public class StudentService {
    private final StudentDao studentDao;

    public StudentService(StudentDao studentDao) {
        this.studentDao = studentDao;
    }

    public Student add(Student student) {
        validate(student);
        return studentDao.save(student);
    }

    public boolean update(Student student) {
        validate(student);
        return studentDao.update(student);
    }

    public boolean delete(int id) { return studentDao.deleteById(id); }
    public List<Student> findAll() { return studentDao.findAll(); }
    public List<Student> findByKeyword(String keyword) { return studentDao.findByKeyword(keyword); }
    public List<Loan> findLoanHistory(int id) { return studentDao.findLoanHistory(id); }

    private void validate(Student student) {
        if (student.getStudentNumber() == null || student.getStudentNumber().isBlank()) throw new BusinessRuleException("Le matricule est obligatoire.");
        if (student.getLastName() == null || student.getLastName().isBlank()) throw new BusinessRuleException("Le nom est obligatoire.");
        if (student.getFirstName() == null || student.getFirstName().isBlank()) throw new BusinessRuleException("Le prénom est obligatoire.");
        if (student.getEmail() == null || student.getEmail().isBlank() || !student.getEmail().contains("@")) throw new BusinessRuleException("L'adresse e-mail est invalide.");
        if (student.getLevel() == null || !List.of("L1", "L2", "L3", "M1", "M2").contains(student.getLevel())) throw new BusinessRuleException("Le niveau doit être L1, L2, L3, M1 ou M2.");
        student.setStudentNumber(student.getStudentNumber().trim());
        student.setLastName(student.getLastName().trim());
        student.setFirstName(student.getFirstName().trim());
        student.setEmail(student.getEmail().trim());
    }
}
