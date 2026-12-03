package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.util.List;

public interface StudentDao extends GenericDao<Student, Integer> {
    List<Student> findByKeyword(String keyword);
    List<Loan> findLoanHistory(int studentId);
}
