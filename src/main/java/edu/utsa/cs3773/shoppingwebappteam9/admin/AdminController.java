package edu.utsa.cs3773.shoppingwebappteam9.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * A1 — the admin dashboard the nav's "Admin" link points to. SecurityConfig
 * limits every /admin/** route to ADMIN users.
 */
@Controller
public class AdminController {

    @GetMapping("/admin")
    public String dashboard() {
        return "admin/dashboard";
    }
}
