package ru.kpfu.itis.sorokin.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.kpfu.itis.sorokin.dto.UserCreateDto;
import ru.kpfu.itis.sorokin.dto.UserDto;
import ru.kpfu.itis.sorokin.service.UserService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @MockitoBean
    private UserService userService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void findAll() throws Exception {
        UserDto userDto = new UserDto(1L, "egorik");

        given(userService.getAllUsers()).willReturn(List.of(userDto));

        mockMvc.perform(get("/users")
                        .with(user("user").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].username").value("egorik"));
    }

    @Test
    void findById() throws Exception {
        UserDto userDto = new UserDto(1L, "egorik");

        given(userService.read(1L)).willReturn(userDto);

        mockMvc.perform(get("/user/{id}", 1L)
                        .with(user("user").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("egorik"));
    }

    @Test
    void create() throws Exception {
        UserCreateDto userCreateDto = new UserCreateDto("egorik");
        UserDto userDto = new UserDto(1L, "egorik");

        given(userService.create(any(UserCreateDto.class))).willReturn(userDto);

        mockMvc.perform(post("/user")
                        .with(user("user").roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userCreateDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("egorik"));
    }

    @Test
    void update() throws Exception {
        UserDto userDto = new UserDto(1L, "egorik_updated");

        given(userService.update(any(UserDto.class))).willReturn(userDto);

        mockMvc.perform(put("/user/{id}", 1L)
                        .with(user("user").roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("egorik_updated"));
    }

    @Test
    void deleteById() throws Exception {
        willDoNothing().given(userService).delete(1L);

        mockMvc.perform(delete("/user/{id}", 1L)
                        .with(user("user").roles("USER"))
                        .with(csrf()))
                .andExpect(status().isOk());

        then(userService).should().delete(1L);
    }
}
