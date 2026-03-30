package Ilya_Dima.ex4.models;

import Ilya_Dima.ex4.validators.UniqueEmail;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object for user registration.
 * <p>
 * Carries the minimal set of fields required to create a new User,
 * along with validation annotations to enforce input rules.
 */
@Getter
@Setter
public class UserDto {

    @NotEmpty
    @NotNull
    @Pattern(regexp = "^[a-zA-Z]{3,32}$", message = "Name must contain only letters.")
    private String name;

    @NotEmpty
    @NotNull
    @Email
    @UniqueEmail
    private String mail;

    @NotEmpty
    @NotNull
    @Pattern(regexp = "^[a-zA-Z]{3,32}$", message = "password must contain only letters.")
    private String password;

}
