package Ilya_Dima.ex4.models;

import org.springframework.data.repository.CrudRepository;

/**
 * Repository interface for accessing UserRole entities.
 * Extends CrudRepository to provide standard CRUD operations.
 * Additional query method allows checking existence of a role.
 */
public interface UserRoleRepository extends CrudRepository<UserRole, String> {

    boolean existsByRole(String roleName);
}
