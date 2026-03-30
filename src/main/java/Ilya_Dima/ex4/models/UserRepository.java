package Ilya_Dima.ex4.models;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

/**
 * Repository interface for managing {@link User} entities.
 * Extends Spring Data's CrudRepository to provide basic CRUD operations.
 */
public interface UserRepository extends CrudRepository<User, Long> {

    User findByMail(String mail);

    List<User> findAll();

    boolean existsByMail(String string);
}
