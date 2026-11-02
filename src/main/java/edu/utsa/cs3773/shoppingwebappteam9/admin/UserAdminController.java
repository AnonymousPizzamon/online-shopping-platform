package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.domain.Role;
import edu.utsa.cs3773.shoppingwebappteam9.domain.User;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * User accounts (A5). Under /admin/**, so ADMIN only. The signed-in admin
 * can't change their own username or role or delete themselves here — that
 * would end their session or lock them out — so there is always an admin.
 */
@Controller
@RequestMapping("/admin/users")
public class UserAdminController {

    private final UserAdminService userAdminService;

    public UserAdminController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userAdminService.findAll());
        model.addAttribute("orderCounts", userAdminService.orderCounts());
        return "admin/users";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("userForm", new UserForm());
        model.addAttribute("roles", Role.values());
        return "admin/user-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("userForm") UserForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (form.getUsername() != null && userAdminService.usernameTaken(form.getUsername(), null)) {
            bindingResult.rejectValue("username", "taken", "That username is already taken");
        }
        String passwordProblem = UserAdminService.passwordProblem(form.getPassword(), form.getConfirmPassword());
        if (passwordProblem != null) {
            bindingResult.rejectValue("password", "invalid", passwordProblem);
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", Role.values());
            return "admin/user-form";
        }
        User user = userAdminService.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "Account \"" + user.getUsername() + "\" was created.");
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model, Authentication authentication) {
        User user = userAdminService.find(id);
        model.addAttribute("userForm", UserForm.from(user));
        addEditModel(model, user, authentication);
        return "admin/user-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id,
                         @Valid @ModelAttribute("userForm") UserForm form,
                         BindingResult bindingResult,
                         Model model,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        User user = userAdminService.find(id);
        if (isSelf(user, authentication)) {
            // The form disables these for your own account; enforce it here too.
            form.setUsername(user.getUsername());
            form.setRole(user.getRole());
        }
        if (form.getUsername() != null && userAdminService.usernameTaken(form.getUsername(), id)) {
            bindingResult.rejectValue("username", "taken", "That username is already taken");
        }
        if (bindingResult.hasErrors()) {
            addEditModel(model, user, authentication);
            return "admin/user-form";
        }
        userAdminService.update(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "Account \"" + form.getUsername().trim() + "\" was updated.");
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/password")
    public String setPassword(@PathVariable long id,
                              @ModelAttribute("passwordForm") PasswordForm form,
                              RedirectAttributes redirectAttributes) {
        String problem = UserAdminService.passwordProblem(form.getPassword(), form.getConfirmPassword());
        if (problem != null) {
            redirectAttributes.addFlashAttribute("passwordError", problem);
            return "redirect:/admin/users/" + id + "/edit";
        }
        User user = userAdminService.setPassword(id, form.getPassword());
        redirectAttributes.addFlashAttribute("successMessage", "Password for \"" + user.getUsername() + "\" was changed.");
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        User user = userAdminService.find(id);
        if (isSelf(user, authentication)) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can't delete your own account.");
            return "redirect:/admin/users";
        }
        try {
            userAdminService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account \"" + user.getUsername() + "\" was deleted.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    private void addEditModel(Model model, User user, Authentication authentication) {
        model.addAttribute("user", user);
        model.addAttribute("self", isSelf(user, authentication));
        model.addAttribute("roles", Role.values());
        if (!model.containsAttribute("passwordForm")) {
            model.addAttribute("passwordForm", new PasswordForm());
        }
    }

    private static boolean isSelf(User user, Authentication authentication) {
        return user.getUsername().equals(authentication.getName());
    }
}
