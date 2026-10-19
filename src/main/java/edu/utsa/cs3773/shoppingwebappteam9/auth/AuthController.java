package edu.utsa.cs3773.shoppingwebappteam9.auth;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import edu.utsa.cs3773.shoppingwebappteam9.domain.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import edu.utsa.cs3773.shoppingwebappteam9.domain.User;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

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

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register(){
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
        @RequestParam String firstName,
        @RequestParam String lastName,
        @RequestParam String username,
        @RequestParam String password,
        @RequestParam String confirmPassword,
        Model model) {

        if(firstName.isBlank() || lastName.isBlank() || username.isBlank() || password.isBlank() || confirmPassword.isBlank()){
            model.addAttribute("error", "All fields are required.");
            return "register";
        }

        String fullName = firstName.trim() + " " + lastName.trim();

        if(username.length() > 50 || fullName.length() >100){
            model.addAttribute("error", "Username or name is too long.");
            return "register";
        }

        if (userRepository.existsByUsername((username))) {
            model.addAttribute("error", "Username already exists.");
            return "register";
        }

        if(!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "register";
        }

        String encryptedPassword = passwordEncoder.encode(password);

        User newUser = new User(username, encryptedPassword, fullName, Role.USER);
        userRepository.save(newUser);

            return "redirect:/login";
    }

    @GetMapping("/account")
    public String account(Model model, Authentication authentication) {

        String username = authentication.getName();

        User user = userRepository.findByUsername(username).orElseThrow();

        model.addAttribute("user", user);

        String[] nameParts = user.getName().trim().split("\\s+", 2);

        String firstName = nameParts[0];
        String lastName = nameParts.length > 1 ? nameParts[1] : "";

        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);

        return "account";

    }

    @PostMapping("/account")
    public String updateAccount(@RequestParam String firstName,
                                @RequestParam String lastName,
                                @RequestParam String username,
                                Authentication authentication,
                                Model model,
                                HttpServletRequest request,
                                HttpServletResponse response){

        String currentUsername = authentication.getName();
        String newUsername = username.trim();
        String fullName = firstName.trim() + " " + lastName.trim();

        User user = userRepository.findByUsername(currentUsername).orElseThrow();

        if(firstName.isBlank() || lastName.isBlank() || username.isBlank()) {
            model.addAttribute("error", "Name and username are required.");
            model.addAttribute("user", user);
            model.addAttribute("firstName", firstName);
            model.addAttribute("lastName", lastName);
            return "account";
        }

        if(fullName.length() > 100 || newUsername.length() > 50){
            model.addAttribute("error", "Name or username is too long.");
            model.addAttribute("user", user);
            model.addAttribute("firstName", firstName);
            model.addAttribute("lastName", lastName);
            return "account";
        }

        if(!username.equals(currentUsername) && userRepository.existsByUsername(newUsername)) {
            model.addAttribute("error", "Username already exists.");
            model.addAttribute("user", user);
            model.addAttribute("firstName", firstName);
            model.addAttribute("lastName", lastName);
            return "account";
        }

        user.setName(fullName);
        user.setUsername(newUsername);
        userRepository.save(user);

        if(!newUsername.equals(currentUsername)) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);

            return "redirect:/logout";
        }

        return "redirect:/account";
    }

    @PostMapping("/account/password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmNewPassword,
            Authentication authentication,
            RedirectAttributes redirectAttributes){

      String username = authentication.getName();
      User user = userRepository.findByUsername(username).orElseThrow();

      if(!passwordEncoder.matches(currentPassword, user.getPassword())){
          redirectAttributes.addFlashAttribute("passwordError", "Your current password is incorrect.");

          return "redirect:/account";
      }

      if(!newPassword.equals(confirmNewPassword)) {
          redirectAttributes.addFlashAttribute("passwordError", "New password and Confirm new password do not match.");
          return "redirect:/account";
      }

      if(newPassword.length() < 8){
          redirectAttributes.addFlashAttribute("passwordError", "Your new password must be at least 8 characters long.");
          return "redirect:/account";
      }

      if(newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
          redirectAttributes.addFlashAttribute("passwordError", "Your password is too long. Please choose a shorter password.");
          return "redirect:/account";
      }

      String encryptedPassword = passwordEncoder.encode(newPassword);
      user.setPassword(encryptedPassword);
      userRepository.save(user);

      redirectAttributes.addFlashAttribute("passwordSuccess", "Your password has been changed successfully!");

        return "redirect:/account";
    }

}
