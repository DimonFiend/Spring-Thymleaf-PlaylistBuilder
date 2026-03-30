package Ilya_Dima.ex4;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import Ilya_Dima.ex4.service.CustomOAuth2UserService;
import Ilya_Dima.ex4.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomOAuth2UserService oAuth2UserService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(
                        authorizeHttp -> {
                            authorizeHttp.requestMatchers("/register").permitAll();
                            authorizeHttp.requestMatchers("/login").permitAll();
                            authorizeHttp.requestMatchers("/newUser").permitAll();
                            authorizeHttp.requestMatchers("/img/MusicNotes.jpg").permitAll();
                            authorizeHttp.requestMatchers("/favicon.ico").permitAll();
                            authorizeHttp.requestMatchers("/Shop/delete/**").hasRole("ADMIN");
                            authorizeHttp.requestMatchers("/Shop/upload/**").hasRole("ADMIN");
                            authorizeHttp.requestMatchers("/Admin/**").hasRole("ADMIN");
                            authorizeHttp.anyRequest().authenticated();
                        })

                .formLogin(form -> form
                        .loginPage("/login")
                        .failureUrl("/login?error=true")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .oauth2Login(oauth2 -> oauth2.loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo.userService(oAuth2UserService))
                        .failureUrl("/login?error=true")
                        .defaultSuccessUrl("/", true))

                .logout(logout -> logout
                        .logoutSuccessUrl("/login")
                        .permitAll()
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll())
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/no-access"))
                .userDetailsService(userDetailsService)
                .build();
    }

    public WebSecurityConfig(CustomUserDetailsService userDetailsService, CustomOAuth2UserService oAuth2UserService) {
        this.userDetailsService = userDetailsService;
        this.oAuth2UserService = oAuth2UserService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
