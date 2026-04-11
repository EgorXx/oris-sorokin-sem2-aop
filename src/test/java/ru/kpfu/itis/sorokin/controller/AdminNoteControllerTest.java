package ru.kpfu.itis.sorokin.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.kpfu.itis.sorokin.dto.NoteViewDto;
import ru.kpfu.itis.sorokin.dto.UserViewDto;
import ru.kpfu.itis.sorokin.service.NoteService;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willDoNothing;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminNoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NoteService noteService;

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getAllNotesAsAdmin() throws Exception {
        UserViewDto author = new UserViewDto(1L, "egor");
        NoteViewDto note = new NoteViewDto(
                10L,
                "title",
                "content",
                LocalDateTime.of(2026, 4, 11, 12, 0),
                true,
                author
        );

        given(noteService.getAllNotes()).willReturn(List.of(note));

        mockMvc.perform(get("/admin/notes"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].title").value("title"))
                .andExpect(jsonPath("$[0].content").value("content"))
                .andExpect(jsonPath("$[0].publicNote").value(true))
                .andExpect(jsonPath("$[0].author.id").value(1))
                .andExpect(jsonPath("$[0].author.username").value("egor"));

        then(noteService).should().getAllNotes();
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void deleteNoteAsAdmin() throws Exception {
        willDoNothing().given(noteService).deleteByIdAsAdmin(5L);

        mockMvc.perform(delete("/admin/notes/{id}", 5L)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        then(noteService).should().deleteByIdAsAdmin(5L);
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void getAllNotesAsUserShouldBeForbidden() throws Exception {
        mockMvc.perform(get("/admin/notes"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void deleteNoteAsUserShouldBeForbidden() throws Exception {
        mockMvc.perform(delete("/admin/notes/{id}", 5L)
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "USER")
    void deleteNoteWithoutCsrfShouldBeForbidden() throws Exception {
        mockMvc.perform(delete("/admin/notes/{id}", 5L))
                .andExpect(status().isForbidden());
    }
}