package edu.utsa.cs3773.shoppingwebappteam9.admin;

/** The admin's "set a new password" form for an existing account. Checked by {@link UserAdminService#passwordProblem}. */
public class PasswordForm {

    private String password;

    private String confirmPassword;

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
