package edu.utsa.cs3773.shoppingwebappteam9.auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the sign-in, registration and account pages.
 *
 * <p>Scaffolding, owned by Emily (R1). Each method just renders a template
 * right now — the register form does not submit, there is no profile
 * editing, and the accounts
 * behind the login form are the in-memory placeholders in {@code
 * config/SecurityConfig}. Rename this class, split it, or add to it freely:
 * it is in your package, so nobody else needs to approve the change.
 *
 * <p>Spring Security handles the login <i>POST</i> itself; the {@code /login}
 * mapping here only renders the form for the GET.
 */
@Controller
public class AuthController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/account")
    public String account() {
        return "account";
    }
}
