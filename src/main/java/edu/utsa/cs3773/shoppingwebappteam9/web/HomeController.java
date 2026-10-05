package edu.utsa.cs3773.shoppingwebappteam9.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the home page.
 *
 * <p>Only {@code /} lives here. Sign-in and account moved to {@code
 * auth/AuthController} (Emily) so that each route sits with the person who
 * owns the page it renders.
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("appName", "Team 9 Shop");
        return "index";
    }
}
