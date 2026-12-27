
package com.benevenuto.tech.challenge.service;

import com.benevenuto.tech.challenge.entity.User;
import com.benevenuto.tech.challenge.entity.UserType;
import com.benevenuto.tech.challenge.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User createUser(
            String name,
            String email,
            String login,
            String password,
            UserType userType,
            String address
    ) {
        // 1. Validar campos obrigatórios
        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || login == null || login.isBlank()
                || password == null || password.isBlank()
                || userType == null
                || address == null || address.isBlank()) {
            throw new IllegalArgumentException(
                    "Todos os campos são obrigatórios."
            );
        }

        // 2. Normalizar os dados
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        String normalizedLogin = login.trim().toLowerCase(Locale.ROOT);

        // 3. Verificar e-mail duplicado
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Este e-mail já está cadastrado."
            );
        }

        // 4. Verificar login duplicado
        if (userRepository.existsByLogin(normalizedLogin)) {
            throw new IllegalArgumentException(
                    "Este login já está cadastrado."
            );
        }

        // 5. Gerar hash da senha
        String passwordHash = passwordEncoder.encode(password);

        // 6. Criar entidade
        User user = new User(
                name.trim(),
                normalizedEmail,
                normalizedLogin,
                passwordHash,
                userType,
                address.trim()
        );

        // 7. Persistir no banco
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findUserById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido.");
        }

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuário não encontrado."
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<User> findUsersByName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome para pesquisa é obrigatório."
            );
        }

        return userRepository.findByNameContainingIgnoreCase(
                name.trim()
        );
    }

    @Transactional
    public User updateUser(
            Long id,
            String name,
            String email,
            String login,
            String address
    ) {
        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || login == null || login.isBlank()
                || address == null || address.isBlank()) {
            throw new IllegalArgumentException(
                    "Todos os campos são obrigatórios."
            );
        }

        User user = findUserById(id);

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        String normalizedLogin =
                login.trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailAndIdNot(
                normalizedEmail, id)) {
            throw new IllegalArgumentException(
                    "Este e-mail já está cadastrado."
            );
        }

        if (userRepository.existsByLoginAndIdNot(
                normalizedLogin, id)) {
            throw new IllegalArgumentException(
                    "Este login já está cadastrado."
            );
        }

        user.updateRegistrationData(
                name.trim(),
                normalizedEmail,
                normalizedLogin,
                address.trim()
        );

        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {

        User user = findUserById(id);

        userRepository.delete(user);
    }

    @Transactional
    public void changePassword(
            Long id,
            String currentPassword,
            String newPassword
    ) {
        if (currentPassword == null || currentPassword.isBlank()
                || newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "As senhas são obrigatórias."
            );
        }

        User user = findUserById(id);

        // Verifica a senha atual
        if (!passwordEncoder.matches(
                currentPassword,
                user.getPasswordHash()
        )) {
            throw new IllegalArgumentException(
                    "Senha atual incorreta."
            );
        }

        // Valida a nova senha
        if (newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "A nova senha deve possuir pelo menos 8 caracteres."
            );
        }

        // Impede reutilização da senha atual
        if (passwordEncoder.matches(
                newPassword,
                user.getPasswordHash()
        )) {
            throw new IllegalArgumentException(
                    "A nova senha deve ser diferente da atual."
            );
        }

        // Gera novo hash
        String newPasswordHash = passwordEncoder.encode(newPassword);

        user.updatePasswordHash(newPasswordHash);

        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User authenticate(String login, String password) {

        if (login == null || login.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Login e senha são obrigatórios."
            );
        }

        String normalizedLogin =
                login.trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByLogin(normalizedLogin)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Login ou senha inválidos."
                        )
                );

        if (!passwordEncoder.matches(
                password,
                user.getPasswordHash()
        )) {
            throw new IllegalArgumentException(
                    "Login ou senha inválidos."
            );
        }

        return user;
    }
}
