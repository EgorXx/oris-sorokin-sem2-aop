package ru.kpfu.itis.sorokin.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.kpfu.itis.sorokin.service.HelloService;
import ru.kpfu.itis.sorokin.service.UserService;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HelloController.class)
@AutoConfigureMockMvc(addFilters = false)
class HelloControllerTest {

    @MockitoBean
    private HelloService helloService;

    @MockitoBean
    private UserService userService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void helloWithNameParam() throws Exception {
        given(helloService.sayHello("egor")).willReturn("Hello, egor");

        mockMvc.perform(get("/hello").param("name", "egor"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, egor"));

        then(helloService).should().sayHello("egor");
    }

    @Test
    void helloWithDefaultName() throws Exception {
        given(helloService.sayHello("labubu")).willReturn("Hello, labubu");

        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, labubu"));

        then(helloService).should().sayHello("labubu");
    }
}