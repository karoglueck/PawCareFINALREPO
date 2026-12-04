package com.pawcare.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sends real HTTP requests to the application (without opening a browser) and checks what comes
 * back: the status code and the JSON error message the website shows to the user.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    private static final String LAURA = "{\"username\":\"laura\",\"password\":\"secret123\","
            + "\"name\":\"Laura\",\"email\":\"laura@example.com\",\"budgetLimit\":400}";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void register_returns201AndTheNewUser() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(LAURA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("laura"))
                .andExpect(jsonPath("$.role").value("CLIENT"));
    }

    @Test
    void registeringTwice_returns409WithAClearMessage() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(LAURA));

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(LAURA))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("The username 'laura' is already registered. Please log in instead."));
    }

    @Test
    void wrongPassword_returns401() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(LAURA));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"laura\",\"password\":\"nope\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Wrong username or password"));
    }

    @Test
    void pagesThatNeedALogin_return401WhenNobodyIsLoggedIn() throws Exception {
        mockMvc.perform(get("/api/client/pets"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Please log in first"));
    }

    @Test
    void aClient_cannotOpenTheStaffPages() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/api/auth/register").session(session).contentType(MediaType.APPLICATION_JSON)
                .content(LAURA));

        mockMvc.perform(get("/api/admin/owners").session(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("This page is only for clinic staff"));

        mockMvc.perform(get("/api/client/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laura"));
    }
}
