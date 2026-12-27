package com.benevenuto.tech.challenge.controller;

import com.benevenuto.tech.challenge.dto.request.ChangePasswordRequest;
import com.benevenuto.tech.challenge.dto.request.CreateUserRequest;
import com.benevenuto.tech.challenge.dto.request.LoginRequest;
import com.benevenuto.tech.challenge.dto.request.UpdateUserRequest;
import com.benevenuto.tech.challenge.dto.response.UserResponse;
import com.benevenuto.tech.challenge.entity.User;
import com.benevenuto.tech.challenge.entity.UserType;
import com.benevenuto.tech.challenge.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        User user = userService.createUser(
                request.name(),
                request.email(),
                request.login(),
                request.password(),
                UserType.CLIENT,
                request.address()
        );

        UserResponse response = UserResponse.fromEntity(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> findUserById(
            @PathVariable Long id) {

        User user = userService.findUserById(id);

        return ResponseEntity.ok(UserResponse.fromEntity(user));
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserResponse>> findUsersByName(
            @RequestParam String name) {

        List<User> users = userService.findUsersByName(name);

        List<UserResponse> response = users.stream()
                .map(UserResponse::fromEntity)
                .toList();

        return ResponseEntity.ok(response);
    }
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {

        User user = userService.updateUser(
                id,
                request.name(),
                request.email(),
                request.login(),
                request.address()
        );

        return ResponseEntity.ok(UserResponse.fromEntity(user));
    }

    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request) {

        userService.changePassword(
                id,
                request.currentPassword(),
                request.newPassword()
        );

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> authenticate(
            @Valid @RequestBody LoginRequest request) {

        User user = userService.authenticate(
                request.login(),
                request.password()
        );

        return ResponseEntity.ok(UserResponse.fromEntity(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}