package kz.iitu.springlab.security;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** The administrator area. Protected by .requestMatchers("/admin/**").hasRole("ADMIN"). */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppUserRepository users;

    public AdminController(AppUserRepository users) {
        this.users = users;
    }

    @GetMapping
    public String users(Model model) {
        model.addAttribute("users", users.findAll(Sort.by("id")));
        return "admin/users";
    }
}
