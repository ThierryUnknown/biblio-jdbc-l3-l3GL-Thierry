package sn.isi.biblio.dao;

import sn.isi.biblio.model.Statistic;

import java.util.List;

public interface StatisticsDao {
    List<Statistic> findMostBorrowedBooks();
    List<Statistic> findLoansByCategory();
    List<Statistic> findMostActiveStudents();
    double getOccupancyRate();
}
