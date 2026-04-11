package ru.kpfu.itis.sorokin.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.kpfu.itis.sorokin.dto.UserRegisterDto;
import ru.kpfu.itis.sorokin.service.UserService;

import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @MockitoBean
    private UserService userService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerPage() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    @Test
    void registerSuccess() throws Exception {
        willDoNothing().given(userService).register(new UserRegisterDto("egor", "12345"));

        mockMvc.perform(post("/register")
                        .param("username", "egor")
                        .param("password", "12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        then(userService).should().register(new UserRegisterDto("egor", "12345"));
    }

    @Test
    void registerFail() throws Exception {
        willThrow(new RuntimeException("Username already exists"))
                .given(userService).register(new UserRegisterDto("egor", "12345"));

        mockMvc.perform(post("/register")
                        .param("username", "egor")
                        .param("password", "12345"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("errorMessage", "Username already exists"));

        then(userService).should().register(new UserRegisterDto("egor", "12345"));
    }

    @Test
    void verificationSuccess() throws Exception {
        willDoNothing().given(userService).verify("token-123");

        mockMvc.perform(get("/verification")
                        .param("token", "token-123"))
                .andExpect(status().isOk())
                .andExpect(view().name("verify-result"))
                .andExpect(model().attribute("message", "Почта успешно подтверждена"))
                .andExpect(model().attribute("success", true));

        then(userService).should().verify("token-123");
    }

    @Test
    void verificationFail() throws Exception {
        willThrow(new RuntimeException("bad token"))
                .given(userService).verify("token-123");

        mockMvc.perform(get("/verification")
                        .param("token", "token-123"))
                .andExpect(status().isOk())
                .andExpect(view().name("verify-result"))
                .andExpect(model().attribute("message", "Подтверждение не удалось"))
                .andExpect(model().attribute("success", false));

        then(userService).should().verify("token-123");
    }

    @Test
    void loginPageWithoutError() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeDoesNotExist("error"));
    }

    @Test
    void loginPageWithError() throws Exception {
        mockMvc.perform(get("/login")
                        .param("error", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attribute("error", "Неверный username или password"));
    }
}