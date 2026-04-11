package ru.kpfu.itis.sorokin.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kpfu.itis.sorokin.dto.NoteFormDto;
import ru.kpfu.itis.sorokin.dto.NoteViewDto;
import ru.kpfu.itis.sorokin.model.Note;
import ru.kpfu.itis.sorokin.model.User;
import ru.kpfu.itis.sorokin.repository.NoteRepository;
import ru.kpfu.itis.sorokin.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NoteService noteService;

    @Test
    void getMyNotes() {
        User user = new User();
        user.setId(1L);
        user.setUsername("egor");

        Note note = new Note();
        note.setId(10L);
        note.setTitle("title");
        note.setContent("content");
        note.setCreatedAt(LocalDateTime.of(2026, 4, 11, 12, 0));
        note.setPublic(true);
        note.setAuthor(user);

        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(noteRepository.findByAuthor(user)).willReturn(List.of(note));

        List<NoteViewDto> result = noteService.getMyNotes(1L);

        assertEquals(1, result.size());

        NoteViewDto dto = result.get(0);
        assertEquals(10L, dto.getId());
        assertEquals("title", dto.getTitle());
        assertEquals("content", dto.getContent());
        assertEquals(LocalDateTime.of(2026, 4, 11, 12, 0), dto.getCreatedAt());
        assertTrue(dto.getPublicNote());
        assertNotNull(dto.getAuthor());
        assertEquals(1L, dto.getAuthor().getId());
        assertEquals("egor", dto.getAuthor().getUsername());
    }

    @Test
    void getMyNotesShouldThrowExceptionIfUserNotFound() {
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.getMyNotes(1L));

        assertEquals("User not found, id: 1", exception.getMessage());
        then(noteRepository).should(never()).findByAuthor(any(User.class));
    }

    @Test
    void getPublicNotes() {
        User author = new User();
        author.setId(2L);
        author.setUsername("ivan");

        Note note = new Note();
        note.setId(20L);
        note.setTitle("public title");
        note.setContent("public content");
        note.setCreatedAt(LocalDateTime.of(2026, 4, 11, 13, 0));
        note.setPublic(true);
        note.setAuthor(author);

        given(noteRepository.findByIsPublicTrue()).willReturn(List.of(note));

        List<NoteViewDto> result = noteService.getPublicNotes();

        assertEquals(1, result.size());

        NoteViewDto dto = result.get(0);
        assertEquals(20L, dto.getId());
        assertEquals("public title", dto.getTitle());
        assertEquals("public content", dto.getContent());
        assertEquals(LocalDateTime.of(2026, 4, 11, 13, 0), dto.getCreatedAt());
        assertTrue(dto.getPublicNote());
        assertNotNull(dto.getAuthor());
        assertEquals(2L, dto.getAuthor().getId());
        assertEquals("ivan", dto.getAuthor().getUsername());
    }

    @Test
    void create() {
        User user = new User();
        user.setId(1L);
        user.setUsername("egor");

        NoteFormDto formDto = new NoteFormDto("title", "content", true);

        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        noteService.create(1L, formDto);

        ArgumentCaptor<Note> captor = ArgumentCaptor.forClass(Note.class);
        then(noteRepository).should().save(captor.capture());

        Note savedNote = captor.getValue();
        assertEquals("title", savedNote.getTitle());
        assertEquals("content", savedNote.getContent());
        assertTrue(savedNote.getPublic());
        assertSame(user, savedNote.getAuthor());
        assertNotNull(savedNote.getCreatedAt());
    }

    @Test
    void createShouldThrowExceptionIfUserNotFound() {
        NoteFormDto formDto = new NoteFormDto("title", "content", true);

        given(userRepository.findById(1L)).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.create(1L, formDto));

        assertEquals("User not found, id: 1", exception.getMessage());
        then(noteRepository).should(never()).save(any(Note.class));
    }

    @Test
    void update() {
        User user = new User();
        user.setId(1L);
        user.setUsername("egor");

        Note note = new Note();
        note.setId(5L);
        note.setTitle("old title");
        note.setContent("old content");
        note.setPublic(false);
        note.setAuthor(user);

        NoteFormDto formDto = new NoteFormDto("new title", "new content", true);

        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(noteRepository.findById(5L)).willReturn(Optional.of(note));

        noteService.update(5L, 1L, formDto);

        assertEquals("new title", note.getTitle());
        assertEquals("new content", note.getContent());
        assertTrue(note.getPublic());
    }

    @Test
    void updateShouldThrowExceptionIfUserNotFound() {
        NoteFormDto formDto = new NoteFormDto("new title", "new content", true);

        given(userRepository.findById(1L)).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.update(5L, 1L, formDto));

        assertEquals("User not found, id: 1", exception.getMessage());
        then(noteRepository).should(never()).findById(any(Long.class));
    }

    @Test
    void updateShouldThrowExceptionIfNoteNotFound() {
        User user = new User();
        user.setId(1L);
        user.setUsername("egor");

        NoteFormDto formDto = new NoteFormDto("new title", "new content", true);

        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(noteRepository.findById(5L)).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.update(5L, 1L, formDto));

        assertEquals("Note not found, id: 5", exception.getMessage());
    }

    @Test
    void updateShouldThrowExceptionIfUserHasNoRights() {
        User requestUser = new User();
        requestUser.setId(1L);
        requestUser.setUsername("egor");

        User author = new User();
        author.setId(2L);
        author.setUsername("ivan");

        Note note = new Note();
        note.setId(5L);
        note.setTitle("old title");
        note.setContent("old content");
        note.setPublic(false);
        note.setAuthor(author);

        NoteFormDto formDto = new NoteFormDto("new title", "new content", true);

        given(userRepository.findById(1L)).willReturn(Optional.of(requestUser));
        given(noteRepository.findById(5L)).willReturn(Optional.of(note));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.update(5L, 1L, formDto));

        assertEquals("User don't have enough rights for edit note", exception.getMessage());
        assertEquals("old title", note.getTitle());
        assertEquals("old content", note.getContent());
        assertFalse(note.getPublic());
    }

    @Test
    void getByIdForEdit() {
        User user = new User();
        user.setId(1L);
        user.setUsername("egor");

        Note note = new Note();
        note.setId(5L);
        note.setTitle("title");
        note.setContent("content");
        note.setPublic(true);
        note.setAuthor(user);

        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(noteRepository.findById(5L)).willReturn(Optional.of(note));

        NoteFormDto result = noteService.getByIdForEdit(5L, 1L);

        assertEquals("title", result.getTitle());
        assertEquals("content", result.getContent());
        assertTrue(result.isPublicNote());
    }

    @Test
    void getByIdForEditShouldThrowExceptionIfUserNotFound() {
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.getByIdForEdit(5L, 1L));

        assertEquals("User not found, id: 1", exception.getMessage());
        then(noteRepository).should(never()).findById(any(Long.class));
    }

    @Test
    void getByIdForEditShouldThrowExceptionIfNoteNotFound() {
        User user = new User();
        user.setId(1L);
        user.setUsername("egor");

        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(noteRepository.findById(5L)).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.getByIdForEdit(5L, 1L));

        assertEquals("Note not found, id: 5", exception.getMessage());
    }

    @Test
    void getByIdForEditShouldThrowExceptionIfUserHasNoRights() {
        User requestUser = new User();
        requestUser.setId(1L);
        requestUser.setUsername("egor");

        User author = new User();
        author.setId(2L);
        author.setUsername("ivan");

        Note note = new Note();
        note.setId(5L);
        note.setTitle("title");
        note.setContent("content");
        note.setPublic(true);
        note.setAuthor(author);

        given(userRepository.findById(1L)).willReturn(Optional.of(requestUser));
        given(noteRepository.findById(5L)).willReturn(Optional.of(note));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.getByIdForEdit(5L, 1L));

        assertEquals("User don't have enough rights for edit note", exception.getMessage());
    }

    @Test
    void deleteById() {
        User author = new User();
        author.setId(1L);
        author.setUsername("egor");

        Note note = new Note();
        note.setId(5L);
        note.setAuthor(author);

        given(noteRepository.findById(5L)).willReturn(Optional.of(note));

        noteService.deleteById(5L, 1L);

        then(noteRepository).should().deleteById(5L);
    }

    @Test
    void deleteByIdShouldThrowExceptionIfNoteNotFound() {
        given(noteRepository.findById(5L)).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.deleteById(5L, 1L));

        assertEquals("Note not found, id: 5", exception.getMessage());
        then(noteRepository).should(never()).deleteById(any(Long.class));
    }

    @Test
    void deleteByIdShouldThrowExceptionIfUserHasNoRights() {
        User author = new User();
        author.setId(2L);
        author.setUsername("ivan");

        Note note = new Note();
        note.setId(5L);
        note.setAuthor(author);

        given(noteRepository.findById(5L)).willReturn(Optional.of(note));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.deleteById(5L, 1L));

        assertEquals("User don't have enough rights for delete note", exception.getMessage());
        then(noteRepository).should(never()).deleteById(any(Long.class));
    }

    @Test
    void getAllNotes() {
        User author = new User();
        author.setId(1L);
        author.setUsername("egor");

        Note note = new Note();
        note.setId(7L);
        note.setTitle("title");
        note.setContent("content");
        note.setCreatedAt(LocalDateTime.of(2026, 4, 11, 14, 0));
        note.setPublic(false);
        note.setAuthor(author);

        given(noteRepository.findAll()).willReturn(List.of(note));

        List<NoteViewDto> result = noteService.getAllNotes();

        assertEquals(1, result.size());

        NoteViewDto dto = result.get(0);
        assertEquals(7L, dto.getId());
        assertEquals("title", dto.getTitle());
        assertEquals("content", dto.getContent());
        assertEquals(LocalDateTime.of(2026, 4, 11, 14, 0), dto.getCreatedAt());
        assertFalse(dto.getPublicNote());
        assertNotNull(dto.getAuthor());
        assertEquals(1L, dto.getAuthor().getId());
        assertEquals("egor", dto.getAuthor().getUsername());
    }

    @Test
    void deleteByIdAsAdmin() {
        Note note = new Note();
        note.setId(9L);

        given(noteRepository.findById(9L)).willReturn(Optional.of(note));

        noteService.deleteByIdAsAdmin(9L);

        then(noteRepository).should().delete(note);
    }

    @Test
    void deleteByIdAsAdminShouldThrowExceptionIfNoteNotFound() {
        given(noteRepository.findById(9L)).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> noteService.deleteByIdAsAdmin(9L));

        assertEquals("Note not found: 9", exception.getMessage());
        then(noteRepository).should(never()).delete(any(Note.class));
    }
}