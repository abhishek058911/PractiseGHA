package com.example.loginapp;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RegistrationFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerPageIsPublic() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Create your account")));
    }

    @Test
    void validRegistrationCreatesUserWhoCanLogIn() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Priya Sharma")
                        .param("username", "priya")
                        .param("email", "priya@example.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        mockMvc.perform(get("/login").param("registered", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Account created successfully")));

        mockMvc.perform(formLogin("/login").user("priya").password("secret123"))
                .andExpect(authenticated().withUsername("priya"))
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void mismatchedPasswordsShowError() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Test User")
                        .param("username", "mismatch_user")
                        .param("email", "mismatch@example.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "different"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registrationForm", "confirmPassword"))
                .andExpect(content().string(Matchers.containsString("Passwords do not match")));
    }

    @Test
    void duplicateUsernameIsRejected() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Another Admin")
                        .param("username", "admin")
                        .param("email", "admin2@example.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registrationForm", "username"))
                .andExpect(content().string(Matchers.containsString("already taken")));
    }

    @Test
    void invalidFieldsAreRejected() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "")
                        .param("username", "ab")
                        .param("email", "not-an-email")
                        .param("password", "123")
                        .param("confirmPassword", "123"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registrationForm",
                        "fullName", "username", "email", "password"));
    }
}
