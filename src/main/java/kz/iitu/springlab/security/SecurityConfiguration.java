package kz.iitu.springlab.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Lab 10. One SecurityFilterChain: who may reach what, the login form, the logout.
 * Rules are checked from top to bottom and the first match wins, so the last line is denyAll():
 * an endpoint that somebody forgets to mention is closed, not open.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // internal forwards (/ -> /index.html) and error pages (/error) are not new requests
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                // anonymous: home page, login page, static files
                .requestMatchers("/", "/index.html", "/login", "/css/**", "/favicon.ico", "/error").permitAll()
                // browser probes (Chrome DevTools asks for /.well-known/...): let them 404 instead of
                // being saved as the page to return to after login
                .requestMatchers("/.well-known/**").permitAll()
                // the lab showcase on the start page: its script and the saved JaCoCo report of lab 12
                .requestMatchers("/js/**", "/reports/**").permitAll()
                // the lab showcase: read-only demo endpoints of labs 1 to 4 and 8, for any signed-in user
                .requestMatchers(HttpMethod.GET, "/api/hello", "/api/info", "/api/reverse", "/api/lab2/**",
                        "/api/lab3/**", "/api/lab4/**", "/api/lab8/**", "/api/csrf").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/actuator/env/**", "/actuator/metrics/**").hasRole("ADMIN")
                // admin only: the pages that open the add and edit forms (more specific, so first)
                .requestMatchers("/books/new", "/books/*/edit").hasRole("ADMIN")
                // user and admin: read the catalogue (pages and the read-only API)
                .requestMatchers(HttpMethod.GET, "/books/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/books/**").hasAnyRole("USER", "ADMIN")
                // lab 13: borrowing a book triggers the @Async confirmation e-mail
                .requestMatchers(HttpMethod.POST, "/api/loans/**").hasAnyRole("USER", "ADMIN")
                // lab 13: the cache seen from outside, and the health check (read-only)
                .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/caches", "/actuator/caches/**").permitAll()
                // admin only: create, edit, delete
                .requestMatchers("/books/**").hasRole("ADMIN")
                // admin only: the administrator area
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // everything not listed above
                .anyRequest().denyAll())
            .formLogin(form -> form
                .loginPage("/login")                          // variant 1: our own template
                .defaultSuccessUrl("/books")
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")            // variant 1: the login page says "logged out"
                .permitAll());
        // CSRF is on by default: every POST, PUT, PATCH and DELETE must carry the _csrf token.
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();                   // strength 10 -> the $2a$10$ prefix
    }
}
