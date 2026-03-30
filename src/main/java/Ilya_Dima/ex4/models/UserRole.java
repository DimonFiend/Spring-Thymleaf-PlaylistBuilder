package Ilya_Dima.ex4.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a user role in the system.
 * <p>
 * Each role is identified by its name (e.g., "ROLE_USER", "ROLE_ADMIN").
 * This entity is used for role-based authorization.
 * </p>
 */
@Entity
@Getter
@Setter
public class UserRole {
    @Id
    @NotEmpty
    @NotNull
    String role;
}
