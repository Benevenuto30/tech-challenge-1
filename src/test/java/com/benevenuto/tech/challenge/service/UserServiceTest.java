package com.benevenuto.tech.challenge.service;

import com.benevenuto.tech.challenge.entity.User;
import com.benevenuto.tech.challenge.entity.UserType;
import com.benevenuto.tech.challenge.exception.DuplicateEmailException;
import com.benevenuto.tech.challenge.exception.InvalidCredentialsException;
import com.benevenuto.tech.challenge.exception.InvalidPasswordException;
import com.benevenuto.tech.challenge.exception.UserNotFoundException;
import com.benevenuto.tech.challenge.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldCreateUserSuccessfully() {
        when(userRepository.existsByEmail("teste@email.com"))
                .thenReturn(false);

        when(userRepository.existsByLogin("teste"))
                .thenReturn(false);

        when(passwordEncoder.encode("12345678"))
                .thenReturn("senha-criptografada");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User user = userService.createUser(
                "Teste",
                "teste@email.com",
                "teste",
                "12345678",
                UserType.CLIENT,
                "Rua de Teste, 123"
        );

        assertNotNull(user);
        assertEquals("Teste", user.getName());
        assertEquals("teste@email.com", user.getEmail());
        assertEquals("teste", user.getLogin());
        assertEquals("senha-criptografada", user.getPasswordHash());
        assertEquals(UserType.CLIENT, user.getUserType());

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("12345678");
    }

    @Test
    void shouldNotCreateUserWithExistingEmail() {
        when(userRepository.existsByEmail("teste@email.com"))
                .thenReturn(true);

        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> userService.createUser(
                        "Teste",
                        "teste@email.com",
                        "teste",
                        "12345678",
                        UserType.CLIENT,
                        "Rua de Teste, 123"
                )
        );

        assertEquals(
                "Este e-mail já está cadastrado.",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void shouldAuthenticateUserSuccessfully() {
        User user = new User(
                "Teste",
                "teste@email.com",
                "teste",
                "senha-criptografada",
                UserType.CLIENT,
                "Rua de Teste, 123"
        );

        when(userRepository.findByLogin("teste"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "12345678",
                "senha-criptografada"
        )).thenReturn(true);

        User authenticatedUser = userService.authenticate(
                "teste",
                "12345678"
        );

        assertNotNull(authenticatedUser);
        assertEquals("teste", authenticatedUser.getLogin());
        assertEquals("Teste", authenticatedUser.getName());

        verify(userRepository).findByLogin("teste");
        verify(passwordEncoder).matches(
                "12345678",
                "senha-criptografada"
        );
    }

    @Test
    void shouldNotAuthenticateUserWithIncorrectPassword() {
        User user = new User(
                "Teste",
                "teste@email.com",
                "teste",
                "senha-criptografada",
                UserType.CLIENT,
                "Rua de Teste, 123"
        );

        when(userRepository.findByLogin("teste"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "senha-errada",
                "senha-criptografada"
        )).thenReturn(false);

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> userService.authenticate("teste", "senha-errada")
        );

        assertEquals(
                "Login ou senha inválidos.",
                exception.getMessage()
        );

        verify(userRepository).findByLogin("teste");
        verify(passwordEncoder).matches(
                "senha-errada",
                "senha-criptografada"
        );
    }

    @Test
    void shouldChangePasswordSuccessfully() {
        User user = new User(
                "Teste",
                "teste@email.com",
                "teste",
                "hash-antigo",
                UserType.CLIENT,
                "Rua de Teste, 123"
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("senha-antiga", "hash-antigo"))
                .thenReturn(true);

        when(passwordEncoder.encode("senha-nova-123"))
                .thenReturn("hash-novo");

        userService.changePassword(
                1L,
                "senha-antiga",
                "senha-nova-123"
        );

        assertEquals("hash-novo", user.getPasswordHash());

        verify(passwordEncoder).encode("senha-nova-123");
        verify(userRepository).save(user);
    }

    @Test
    void shouldNotChangePasswordWithIncorrectCurrentPassword() {
        User user = new User(
                "Teste",
                "teste@email.com",
                "teste",
                "hash-antigo",
                UserType.CLIENT,
                "Rua de Teste, 123"
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("senha-errada", "hash-antigo"))
                .thenReturn(false);

        InvalidPasswordException exception = assertThrows(
                InvalidPasswordException.class,
                () -> userService.changePassword(
                        1L,
                        "senha-errada",
                        "senha-nova-123"
                )
        );

        assertEquals("Senha atual incorreta.", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void shouldNotAuthenticateNonExistingUser() {
        when(userRepository.findByLogin("inexistente"))
                .thenReturn(Optional.empty());

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> userService.authenticate("inexistente", "12345678")
        );

        assertEquals("Login ou senha inválidos.", exception.getMessage());

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.findUserById(99L)
        );

        assertEquals("Usuário não encontrado.", exception.getMessage());
    }

}