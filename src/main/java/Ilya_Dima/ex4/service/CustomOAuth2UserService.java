package Ilya_Dima.ex4.service;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import Ilya_Dima.ex4.models.User;
import Ilya_Dima.ex4.models.UserRepository;

/**
 * Custom implementation of UserDetailsService.
 * Used for registration with Google auth.
 */
@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    @Autowired
    private UserRepository userRepository;

    /**
     * Translates google auth user information into database user and then Spring
     * security user.
     */
    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User user = new DefaultOAuth2UserService().loadUser(request);

        String email = user.getAttribute("email");
        String name = user.getAttribute("name");

        User existingUser = userRepository.findByMail(email);

        if (existingUser == null) {
            User newUser = new User();
            newUser.setMail(email);
            newUser.setName(name);
            newUser.setRole("ROLE_USER");
            newUser.setPassword(UUID.randomUUID().toString()); // dummy password, wont be used.
            userRepository.save(newUser);

            existingUser = userRepository.findByMail(email);
        }

        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority(existingUser.getRole())),
                user.getAttributes(),
                "email" // the attribute used as principal name
        );
    }
}
