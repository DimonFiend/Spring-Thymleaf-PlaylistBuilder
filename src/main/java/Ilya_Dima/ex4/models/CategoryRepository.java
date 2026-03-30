package Ilya_Dima.ex4.models;

import org.springframework.data.repository.CrudRepository;

/**
 * Repository interface for {@link Category} entities.
 * <p>
 * Extends Spring Data’s {@code CrudRepository} to provide basic
 * CRUD operations, plus a few custom finder methods by category name.
 * </p>
 */
public interface CategoryRepository extends CrudRepository<Category, Long> {
    boolean existsByName(String name);

    Category findByName(String name);

    void deleteByName(String name);
}
