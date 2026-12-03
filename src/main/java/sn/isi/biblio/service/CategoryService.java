package sn.isi.biblio.service;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Statistic;

import java.util.List;

public class CategoryService {
    private final CategoryDao categoryDao;

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    public Category add(String label) {
        requireText(label, "Le libellé de la catégorie est obligatoire");
        return categoryDao.save(new Category(0, label.trim()));
    }

    public boolean update(int id, String label) {
        requireText(label, "Le libellé de la catégorie est obligatoire");
        return categoryDao.update(new Category(id, label.trim()));
    }

    public boolean delete(int id) {
        if (categoryDao.hasBooks(id)) {
            throw new BusinessRuleException("La catégorie contient encore des livres et ne peut pas être supprimée.");
        }
        return categoryDao.deleteById(id);
    }

    public List<Category> findAll() { return categoryDao.findAll(); }
    public List<Statistic> findAllWithBookCount() { return categoryDao.findAllWithBookCount(); }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) throw new BusinessRuleException(message);
    }
}
