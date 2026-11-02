package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.domain.Role;
import edu.utsa.cs3773.shoppingwebappteam9.domain.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * The admin's create/edit form for an account. The password is only used when
 * creating; existing accounts get a new one through {@link PasswordForm}.
 * Limits match registration in auth/AuthController.
 */
public class UserForm {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
    private String username;

    @NotNull(message = "Pick a role")
    private Role role = Role.USER;

    private String password;

    private String confirmPassword;

    public static UserForm from(User user) {
        UserForm form = new UserForm();
        form.setName(user.getName());
        form.setUsername(user.getUsername());
        form.setRole(user.getRole());
        return form;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
