package com.benevenuto.tech.challenge.service;

import com.benevenuto.tech.challenge.entity.User;
import com.benevenuto.tech.challenge.entity.UserType;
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

}