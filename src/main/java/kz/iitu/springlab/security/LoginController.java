package kz.iitu.springlab.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Variant 1: our own login page. Only GET is mapped here: POST /login is still handled
 * by Spring Security's UsernamePasswordAuthenticationFilter, before any controller.
 */
@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(Authentication authentication) {
        boolean loggedIn = authentication != null
                && !(authentication instanceof AnonymousAuthenticationToken);
        return loggedIn ? "redirect:/books" : "login";      // -> templates/login.html
    }
}
