package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.domain.User;
import edu.utsa.cs3773.shoppingwebappteam9.domain.UserRepository;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A5 — the admin's user management. Passwords are only ever written as BCrypt
 * hashes and never sent back to a page. Customers editing their own profile is
 * Emily's /account page (U2); this is the admin's view of everyone.
 */
@Service
public class UserAdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;

    public UserAdminService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                            EntityManager entityManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll(Sort.by("username"));
    }

    @Transactional(readOnly = true)
    public User find(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    /** User id → number of orders they've placed (users with none are absent). */
    @Transactional(readOnly = true)
    public Map<Long, Long> orderCounts() {
        Map<Long, Long> counts = new HashMap<>();
        entityManager.createQuery(
                        "select o.customer.id, count(o) from Order o group by o.customer.id", Object[].class)
                .getResultList()
                .forEach(row -> counts.put((Long) row[0], (Long) row[1]));
        return counts;
    }

    public boolean usernameTaken(String username, Long exceptUserId) {
        return userRepository.findByUsername(username.trim())
                .filter(u -> !u.getId().equals(exceptUserId))
                .isPresent();
    }

    /** Null when the password is acceptable, otherwise the message to show. Same rules as registration. */
    public static String passwordProblem(String password, String confirmPassword) {
        if (password == null || password.length() < 8) {
            return "Password must be at least 8 characters long.";
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return "Password is too long. Please choose a shorter password.";
        }
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        return null;
    }

    @Transactional
    public User create(UserForm form) {
        User user = new User(form.getUsername().trim(), passwordEncoder.encode(form.getPassword()),
                form.getName().trim(), form.getRole());
        return userRepository.save(user);
    }

    @Transactional
    public User update(long id, UserForm form) {
        User user = find(id);
        user.setName(form.getName().trim());
        user.setUsername(form.getUsername().trim());
        user.setRole(form.getRole());
        return user;
    }

    @Transactional
    public User setPassword(long id, String password) {
        User user = find(id);
        user.setPassword(passwordEncoder.encode(password));
        return user;
    }

    /** Only accounts with no orders can go: orders keep a reference to their customer. */
    @Transactional
    public User delete(long id) {
        User user = find(id);
        if (orderCounts().getOrDefault(id, 0L) > 0) {
            throw new IllegalStateException(user.getUsername() + " has placed orders, so the account can't be deleted.");
        }
        userRepository.delete(user);
        return user;
    }
}
