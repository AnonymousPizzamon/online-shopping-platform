package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.TestcontainersConfiguration;
import edu.utsa.cs3773.shoppingwebappteam9.domain.Role;
import edu.utsa.cs3773.shoppingwebappteam9.domain.User;
import edu.utsa.cs3773.shoppingwebappteam9.domain.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class UserAdminFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void listShowsAccountsWithoutPasswords() throws Exception {
        mockMvc.perform(get("/admin/users").with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Taylor Nguyen")))
                .andExpect(content().string(containsString("Store Admin")))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void adminCreatesEditsAndDeletesAnAccount() throws Exception {
        // Validation: taken username, short password.
        mockMvc.perform(post("/admin/users").with(csrf()).with(admin())
                        .param("name", "Casey Clerk").param("username", "taylor").param("role", "USER")
                        .param("password", "short").param("confirmPassword", "short"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("already taken")))
                .andExpect(content().string(containsString("at least 8 characters")));

        mockMvc.perform(post("/admin/users").with(csrf()).with(admin())
                        .param("name", "Casey Clerk").param("username", "casey").param("role", "ADMIN")
                        .param("password", "longenough").param("confirmPassword", "longenough"))
                .andExpect(redirectedUrl("/admin/users"));
        User casey = userRepository.findByUsername("casey").orElseThrow();
        assertThat(casey.getRole()).isEqualTo(Role.ADMIN);
        assertThat(passwordEncoder.matches("longenough", casey.getPassword())).isTrue();

        // The new account can sign in.
        mockMvc.perform(post("/login").with(csrf()).param("username", "casey").param("password", "longenough"))
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(post("/admin/users/" + casey.getId()).with(csrf()).with(admin())
                        .param("name", "Casey Q. Clerk").param("username", "caseyq").param("role", "USER"))
                .andExpect(redirectedUrl("/admin/users"));
        User edited = userRepository.findById(casey.getId()).orElseThrow();
        assertThat(edited.getName()).isEqualTo("Casey Q. Clerk");
        assertThat(edited.getUsername()).isEqualTo("caseyq");
        assertThat(edited.getRole()).isEqualTo(Role.USER);

        mockMvc.perform(post("/admin/users/" + casey.getId() + "/password").with(csrf()).with(admin())
                        .param("password", "brandnew1").param("confirmPassword", "different"))
                .andExpect(redirectedUrl("/admin/users/" + casey.getId() + "/edit"))
                .andExpect(flash().attribute("passwordError", "Passwords do not match."));
        mockMvc.perform(post("/admin/users/" + casey.getId() + "/password").with(csrf()).with(admin())
                        .param("password", "brandnew1").param("confirmPassword", "brandnew1"))
                .andExpect(redirectedUrl("/admin/users"));
        assertThat(passwordEncoder.matches("brandnew1",
                userRepository.findById(casey.getId()).orElseThrow().getPassword())).isTrue();

        mockMvc.perform(post("/admin/users/" + casey.getId() + "/delete").with(csrf()).with(admin()))
                .andExpect(redirectedUrl("/admin/users"));
        assertThat(userRepository.findById(casey.getId())).isEmpty();
    }

    @Test
    void accountsWithOrdersCantBeDeleted() throws Exception {
        // taylor has seeded demo orders.
        User taylor = userRepository.findByUsername("taylor").orElseThrow();
        mockMvc.perform(post("/admin/users/" + taylor.getId() + "/delete").with(csrf()).with(admin()))
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attribute("errorMessage", containsString("has placed orders")));
        assertThat(userRepository.findById(taylor.getId())).isPresent();
    }

    @Test
    void adminCantDemoteRenameOrDeleteThemselves() throws Exception {
        User admin = userRepository.findByUsername("admin").orElseThrow();

        mockMvc.perform(get("/admin/users/" + admin.getId() + "/edit").with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("This is your own account")));

        // Even a hand-made request can't change your own role or username; the name still updates.
        mockMvc.perform(post("/admin/users/" + admin.getId()).with(csrf()).with(admin())
                        .param("name", "Head Admin").param("username", "boss").param("role", "USER"))
                .andExpect(redirectedUrl("/admin/users"));
        User after = userRepository.findById(admin.getId()).orElseThrow();
        assertThat(after.getRole()).isEqualTo(Role.ADMIN);
        assertThat(after.getUsername()).isEqualTo("admin");
        assertThat(after.getName()).isEqualTo("Head Admin");

        mockMvc.perform(post("/admin/users/" + admin.getId() + "/delete").with(csrf()).with(admin()))
                .andExpect(flash().attribute("errorMessage", "You can't delete your own account."));
        assertThat(userRepository.findById(admin.getId())).isPresent();

        after.setName("Store Admin");
        userRepository.save(after);
    }

    @Test
    void shoppersCantManageAccounts() throws Exception {
        mockMvc.perform(get("/admin/users").with(user("shopper")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/users").with(csrf()).with(user("shopper"))
                        .param("name", "Sneaky").param("username", "sneaky").param("role", "ADMIN")
                        .param("password", "longenough").param("confirmPassword", "longenough"))
                .andExpect(status().isForbidden());
        assertThat(userRepository.findByUsername("sneaky")).isEmpty();
    }

    private static RequestPostProcessor admin() {
        return user("admin").roles("USER", "ADMIN");
    }
}
