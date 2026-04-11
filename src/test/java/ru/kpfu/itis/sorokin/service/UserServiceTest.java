package ru.kpfu.itis.sorokin.service;

import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.kpfu.itis.sorokin.dto.UserCreateDto;
import ru.kpfu.itis.sorokin.dto.UserDto;
import ru.kpfu.itis.sorokin.dto.UserRegisterDto;
import ru.kpfu.itis.sorokin.model.Role;
import ru.kpfu.itis.sorokin.model.User;
import ru.kpfu.itis.sorokin.properties.MailProperties;
import ru.kpfu.itis.sorokin.repository.RoleRepository;
import ru.kpfu.itis.sorokin.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private JavaMailSender javaMailSender;

    @Mock
    private MailProperties mailProperties;

    @InjectMocks
    private UserService userService;

    @Test
    void getAllUsers() {
        User user1 = new User();
        user1.setId(1L);
        user1.setUsername("egor");

        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("ivan");

        given(userRepository.findAll()).willReturn(List.of(user1, user2));

        List<UserDto> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals(new UserDto(1L, "egor"), result.get(0));
        assertEquals(new UserDto(2L, "ivan"), result.get(1));
    }

    @Test
    void register() throws Exception {
        UserRegisterDto dto = new UserRegisterDto("egor", "12345");
        Role role = mock(Role.class);

        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));

        given(userRepository.findByUsername("egor")).willReturn(Optional.empty());
        given(roleRepository.findByName("ROLE_USER")).willReturn(Optional.of(role));
        given(passwordEncoder.encode("12345")).willReturn("encoded-password");
        given(javaMailSender.createMimeMessage()).willReturn(mimeMessage);

        given(mailProperties.getFrom()).willReturn("test@gmail.com");
        given(mailProperties.getSender()).willReturn("Test Sender");
        given(mailProperties.getSubject()).willReturn("Verify account");
        given(mailProperties.getBaseUrl()).willReturn("http://localhost:8080");
        given(mailProperties.getContent()).willReturn("Hello $name, click $url");

        given(userRepository.save(any(User.class))).willAnswer(invocation -> invocation.getArgument(0));

        userService.register(dto);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        then(userRepository).should().save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals("egor", savedUser.getUsername());
        assertEquals("encoded-password", savedUser.getPassword());
        assertNotNull(savedUser.getVerificationToken());
        assertFalse(savedUser.getVerified());
        assertEquals(1, savedUser.getRoles().size());
        assertSame(role, savedUser.getRoles().get(0));

        then(javaMailSender).should().send(mimeMessage);

        assertEquals("Verify account", mimeMessage.getSubject());
        assertEquals("egor@gmail.com", mimeMessage.getRecipients(Message.RecipientType.TO)[0].toString());
    }

    @Test
    void registerShouldThrowExceptionIfUsernameAlreadyExists() {
        UserRegisterDto dto = new UserRegisterDto("egor", "12345");

        given(userRepository.findByUsername("egor")).willReturn(Optional.of(new User()));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.register(dto));

        assertEquals("Username already exists", exception.getMessage());
        then(userRepository).should(never()).save(any(User.class));
        then(javaMailSender).should(never()).send(any(MimeMessage.class));
    }

    @Test
    void registerShouldThrowExceptionIfRoleNotFound() {
        UserRegisterDto dto = new UserRegisterDto("egor", "12345");

        given(userRepository.findByUsername("egor")).willReturn(Optional.empty());
        given(roleRepository.findByName("ROLE_USER")).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.register(dto));

        assertEquals("Role not found", exception.getMessage());
        then(userRepository).should(never()).save(any(User.class));
        then(javaMailSender).should(never()).send(any(MimeMessage.class));
    }

    @Test
    void registerShouldThrowExceptionIfSaveFails() {
        UserRegisterDto dto = new UserRegisterDto("egor", "12345");
        Role role = mock(Role.class);

        given(userRepository.findByUsername("egor")).willReturn(Optional.empty());
        given(roleRepository.findByName("ROLE_USER")).willReturn(Optional.of(role));
        given(passwordEncoder.encode("12345")).willReturn("encoded-password");
        given(userRepository.save(any(User.class))).willThrow(new RuntimeException("db error"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.register(dto));

        assertTrue(exception.getMessage().contains("Ошибка сохранения пользователя"));
        then(javaMailSender).should(never()).send(any(MimeMessage.class));
    }

    @Test
    void verify() {
        User user = new User();
        user.setId(1L);
        user.setUsername("egor");
        user.setVerified(false);
        user.setVerificationToken("token-123");

        given(userRepository.findByVerificationToken("token-123")).willReturn(Optional.of(user));

        userService.verify("token-123");

        assertTrue(user.getVerified());
        then(userRepository).should().save(user);
    }

    @Test
    void verifyShouldThrowExceptionIfUserNotFound() {
        given(userRepository.findByVerificationToken("bad-token")).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.verify("bad-token"));

        assertEquals("Пользователь с таким токеном не найден", exception.getMessage());
        then(userRepository).should(never()).save(any(User.class));
    }

    @Test
    void create() {
        UserCreateDto dto = new UserCreateDto("egor");

        given(userRepository.save(any(User.class))).willAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserDto result = userService.create(dto);

        assertEquals(new UserDto(1L, "egor"), result);
    }

    @Test
    void read() {
        User user = new User();
        user.setId(1L);
        user.setUsername("egor");

        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        UserDto result = userService.read(1L);

        assertEquals(new UserDto(1L, "egor"), result);
    }

    @Test
    void readShouldThrowExceptionIfUserNotFound() {
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.read(1L));

        assertEquals("Пользователь не существует", exception.getMessage());
    }

    @Test
    void update() {
        UserDto dto = new UserDto(1L, "new-name");

        given(userRepository.existsById(1L)).willReturn(true);
        given(userRepository.save(any(User.class))).willAnswer(invocation -> invocation.getArgument(0));

        UserDto result = userService.update(dto);

        assertEquals(new UserDto(1L, "new-name"), result);
    }

    @Test
    void updateShouldThrowExceptionIfUserNotExists() {
        UserDto dto = new UserDto(1L, "new-name");

        given(userRepository.existsById(1L)).willReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.update(dto));

        assertEquals("Пользователь с таким id не существует", exception.getMessage());
        then(userRepository).should(never()).save(any(User.class));
    }

    @Test
    void delete() {
        given(userRepository.existsById(1L)).willReturn(true);

        userService.delete(1L);

        then(userRepository).should().deleteById(1L);
    }

    @Test
    void deleteShouldThrowExceptionIfUserNotExists() {
        given(userRepository.existsById(1L)).willReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.delete(1L));

        assertEquals("Пользователь с таким id не существует", exception.getMessage());
        then(userRepository).should(never()).deleteById(any(Long.class));
    }
}