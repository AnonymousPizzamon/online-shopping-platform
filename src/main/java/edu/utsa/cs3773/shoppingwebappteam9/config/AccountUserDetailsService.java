package edu.utsa.cs3773.shoppingwebappteam9.config;

import edu.utsa.cs3773.shoppingwebappteam9.repository.SellerRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.stereotype.Service;

/**
 * Resolves logins against two sources: the placeholder demo accounts
 * (shopper / admin) and seller accounts created through /register.
 *
 * <p>Replace the in-memory half with a JPA-backed lookup once the User entity lands.
 */
@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final InMemoryUserDetailsManager demoAccounts;
    private final SellerRepository sellerRepository;

    public AccountUserDetailsService(PasswordEncoder passwordEncoder, SellerRepository sellerRepository) {
        this.sellerRepository = sellerRepository;
        this.demoAccounts = new InMemoryUserDetailsManager(
                User.withUsername("shopper")
                        .password(passwordEncoder.encode("password"))
                        .roles("USER")
                        .build(),
                User.withUsername("admin")
                        .password(passwordEncoder.encode("password"))
                        .roles("USER", "ADMIN")
                        .build());
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (demoAccounts.userExists(username)) {
            return demoAccounts.loadUserByUsername(username);
        }
        return sellerRepository.findByUsername(username)
                .map(seller -> User.withUsername(seller.getUsername())
                        .password(seller.getPasswordHash())
                        .roles("USER", "SELLER")
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("No account found with username: " + username));
    }

    /** True if the username belongs to a demo account or an existing seller. */
    public boolean isTaken(String username) {
        return demoAccounts.userExists(username) || sellerRepository.existsByUsername(username);
    }
}
