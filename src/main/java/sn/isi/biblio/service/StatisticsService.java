package sn.isi.biblio.service;

import sn.isi.biblio.dao.StatisticsDao;
import sn.isi.biblio.model.Statistic;

import java.util.List;

public class StatisticsService {
    private final StatisticsDao statisticsDao;

    public StatisticsService(StatisticsDao statisticsDao) {
        this.statisticsDao = statisticsDao;
    }

    public List<Statistic> mostBorrowedBooks() { return statisticsDao.findMostBorrowedBooks(); }
    public List<Statistic> loansByCategory() { return statisticsDao.findLoansByCategory(); }
    public List<Statistic> mostActiveStudents() { return statisticsDao.findMostActiveStudents(); }
    public double occupancyRate() { return statisticsDao.getOccupancyRate(); }
}
