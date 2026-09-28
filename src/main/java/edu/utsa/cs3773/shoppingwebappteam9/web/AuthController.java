package edu.utsa.cs3773.shoppingwebappteam9.web;

import edu.utsa.cs3773.shoppingwebappteam9.config.AccountUserDetailsService;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Seller;
import edu.utsa.cs3773.shoppingwebappteam9.repository.SellerRepository;
import edu.utsa.cs3773.shoppingwebappteam9.web.dto.RegistrationForm;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final SellerRepository sellerRepository;
    private final AccountUserDetailsService accounts;
    private final PasswordEncoder passwordEncoder;

    public AuthController(SellerRepository sellerRepository, AccountUserDetailsService accounts,
                          PasswordEncoder passwordEncoder) {
        this.sellerRepository = sellerRepository;
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String registrationForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult bindingResult) {

        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        if (form.getUsername() != null && accounts.isTaken(form.getUsername().trim())) {
            bindingResult.rejectValue("username", "duplicate", "That username is already taken");
        }
        if (form.getEmail() != null && sellerRepository.existsByEmail(form.getEmail().trim())) {
            bindingResult.rejectValue("email", "duplicate", "That email is already registered");
        }

        if (bindingResult.hasErrors()) {
            return "register";
        }

        Seller seller = new Seller();
        seller.setUsername(form.getUsername().trim());
        seller.setEmail(form.getEmail().trim());
        seller.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        sellerRepository.save(seller);

        return "redirect:/login?registered";
    }
}
