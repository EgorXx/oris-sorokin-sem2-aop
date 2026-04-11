package ru.kpfu.itis.sorokin.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.kpfu.itis.sorokin.dto.NoteFormDto;
import ru.kpfu.itis.sorokin.dto.NoteViewDto;
import ru.kpfu.itis.sorokin.dto.UserViewDto;
import ru.kpfu.itis.sorokin.service.CustomUserDetails;
import ru.kpfu.itis.sorokin.service.NoteService;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(NoteController.class)
class NoteControllerTest {

    @MockitoBean
    private NoteService noteService;

    @Autowired
    private MockMvc mockMvc;

    private Authentication authenticationWithUserId(Long userId) {
        CustomUserDetails userDetails = mock(CustomUserDetails.class);

        given(userDetails.getId()).willReturn(userId);
        given(userDetails.getUsername()).willReturn("egorik");
        given(userDetails.getAuthorities()).willReturn(List.of());

        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }

    @Test
    void getNotes() throws Exception {
        UserViewDto author = new UserViewDto(1L, "egorik");
        NoteViewDto note = new NoteViewDto(
                10L,
                "title",
                "content",
                LocalDateTime.of(2026, 4, 11, 10, 0),
                false,
                author
        );

        given(noteService.getMyNotes(1L)).willReturn(List.of(note));

        mockMvc.perform(get("/notes")
                        .with(authentication(authenticationWithUserId(1L))))
                .andExpect(status().isOk())
                .andExpect(view().name("notes"))
                .andExpect(model().attributeExists("notes"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attribute("notes", List.of(note)));

        then(noteService).should().getMyNotes(1L);
    }

    @Test
    void getPublicNotes() throws Exception {
        UserViewDto author = new UserViewDto(2L, "public_user");
        NoteViewDto note = new NoteViewDto(
                20L,
                "public title",
                "public content",
                LocalDateTime.of(2026, 4, 11, 11, 0),
                true,
                author
        );

        given(noteService.getPublicNotes()).willReturn(List.of(note));

        mockMvc.perform(get("/notes/public")
                        .with(authentication(authenticationWithUserId(1L))))
                .andExpect(status().isOk())
                .andExpect(view().name("public_notes"))
                .andExpect(model().attributeExists("notes"))
                .andExpect(model().attribute("notes", List.of(note)));

        then(noteService).should().getPublicNotes();
    }

    @Test
    void createNoteForm() throws Exception {
        mockMvc.perform(get("/notes/create")
                        .with(authentication(authenticationWithUserId(1L))))
                .andExpect(status().isOk())
                .andExpect(view().name("note_form"))
                .andExpect(model().attributeExists("note"))
                .andExpect(model().attributeExists("formAction"))
                .andExpect(model().attribute("formAction", "/notes/create"))
                .andExpect(model().attribute("note", hasProperty("publicNote", is(false))));
    }

    @Test
    void create() throws Exception {
        mockMvc.perform(post("/notes/create")
                        .with(authentication(authenticationWithUserId(1L)))
                        .with(csrf())
                        .param("title", "new title")
                        .param("content", "new content")
                        .param("publicNote", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"));

        ArgumentCaptor<NoteFormDto> captor = ArgumentCaptor.forClass(NoteFormDto.class);

        then(noteService).should().create(eq(1L), captor.capture());

        NoteFormDto dto = captor.getValue();
        org.junit.jupiter.api.Assertions.assertEquals("new title", dto.getTitle());
        org.junit.jupiter.api.Assertions.assertEquals("new content", dto.getContent());
        org.junit.jupiter.api.Assertions.assertTrue(dto.isPublicNote());
    }

    @Test
    void edit() throws Exception {
        mockMvc.perform(post("/notes/{id}/edit", 5L)
                        .with(authentication(authenticationWithUserId(1L)))
                        .with(csrf())
                        .param("title", "updated title")
                        .param("content", "updated content")
                        .param("publicNote", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"));

        ArgumentCaptor<NoteFormDto> captor = ArgumentCaptor.forClass(NoteFormDto.class);

        then(noteService).should().update(eq(5L), eq(1L), captor.capture());

        NoteFormDto dto = captor.getValue();
        org.junit.jupiter.api.Assertions.assertEquals("updated title", dto.getTitle());
        org.junit.jupiter.api.Assertions.assertEquals("updated content", dto.getContent());
        org.junit.jupiter.api.Assertions.assertFalse(dto.isPublicNote());
    }

    @Test
    void editForm() throws Exception {
        NoteFormDto noteFormDto = new NoteFormDto("title", "content", true);

        given(noteService.getByIdForEdit(5L, 1L)).willReturn(noteFormDto);

        mockMvc.perform(get("/notes/{id}/edit", 5L)
                        .with(authentication(authenticationWithUserId(1L))))
                .andExpect(status().isOk())
                .andExpect(view().name("note_form"))
                .andExpect(model().attributeExists("note"))
                .andExpect(model().attributeExists("formAction"))
                .andExpect(model().attribute("note", noteFormDto))
                .andExpect(model().attribute("formAction", "/notes/5/edit"));

        then(noteService).should().getByIdForEdit(5L, 1L);
    }

    @Test
    void deleteNote() throws Exception {
        mockMvc.perform(post("/notes/{id}/delete", 5L)
                        .with(authentication(authenticationWithUserId(1L)))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notes"));

        then(noteService).should().deleteById(5L, 1L);
    }
}