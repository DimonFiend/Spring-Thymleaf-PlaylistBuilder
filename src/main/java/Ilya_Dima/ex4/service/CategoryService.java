package Ilya_Dima.ex4.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import Ilya_Dima.ex4.models.Category;
import Ilya_Dima.ex4.models.CategoryRepository;
import jakarta.transaction.Transactional;

/**
 * Service to handle song categories (genres, dont ask why categories).
 */
@Service
public class CategoryService {
    @Autowired
    CategoryRepository categoryRepository;

    /**
     * @return A list of all categories in the database.
     */
    public List<String> getCategoryStrings() {
        List<String> result = new ArrayList<>();

        for (Category cat : categoryRepository.findAll()) {
            result.add(cat.getName());
        }

        return result;
    }

    /**
     * Adds a new category to the database.
     * 
     * @param cat category to add.
     */
    public void newCategory(String cat) {
        if (categoryRepository.existsByName(cat))
            return;

        Category category = new Category();
        category.setName(cat);
        categoryRepository.save(category);
    }

    /**
     * Deletes a category from the db.
     * 
     * @param name name of the category to delete
     */
    @Transactional
    public void deleteByName(String name) {
        categoryRepository.deleteByName(name);
    }

}
