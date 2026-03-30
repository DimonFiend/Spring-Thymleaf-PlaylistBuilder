package Ilya_Dima.ex4.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import Ilya_Dima.ex4.models.User;
import Ilya_Dima.ex4.models.UserRepository;

/**
 * Custom implementation of UserDetailsService.
 * Used for registration with Spring Security.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    UserRepository userRepository;

    /**
     * loads user details from database into Spring Secuirty system.
     * Throws UserNotFound if didnt find user in the database.
     */
    @Override
    public UserDetails loadUserByUsername(String mail) throws UsernameNotFoundException {
        User user = userRepository.findByMail(mail);
        if (user == null) {
            throw new UsernameNotFoundException("No user found with mail: " + mail);
        }

        return new org.springframework.security.core.userdetails.User(
                user.getMail(), user.getPassword(), getAuthorities(Arrays.asList(user.getRole())));
    }

    /**
     * Helper function to convert user String role to Spring Secuirty Role.
     * 
     * @param roles list of roles the user has (in the database).
     * @return list of spring security roles.
     */
    private List<GrantedAuthority> getAuthorities(List<String> roles) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String role : roles) {
            authorities.add(new SimpleGrantedAuthority(role));
        }
        return authorities;
    }

}
