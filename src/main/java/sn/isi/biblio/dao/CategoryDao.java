package sn.isi.biblio.dao;

import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Statistic;

import java.util.List;

public interface CategoryDao extends GenericDao<Category, Integer> {
    List<Statistic> findAllWithBookCount();
    boolean hasBooks(int categoryId);
}
