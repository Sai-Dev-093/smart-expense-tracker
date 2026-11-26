
package com.expensetracker.expensetracker.controller;

import com.expensetracker.expensetracker.dto.RegisterRequestDTO;
import com.expensetracker.expensetracker.dto.RegisterResponseDTO;
import com.expensetracker.expensetracker.dto.LoginRequestDTO;
import com.expensetracker.expensetracker.dto.LoginResponseDTO;

import com.expensetracker.expensetracker.entity.User;
import com.expensetracker.expensetracker.service.UserService;
import com.expensetracker.expensetracker.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(
            UserService userService,
            AuthService authService) {

        this.userService = userService;
        this.authService = authService;
    }

    // Registration API
    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDTO> registerUser(
            @Valid @RequestBody RegisterRequestDTO dto) {

        User savedUser = userService.registerUser(dto);

        RegisterResponseDTO response = new RegisterResponseDTO(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Login API
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> loginUser(
            @Valid @RequestBody LoginRequestDTO dto) {

        String token = authService.login(dto);

        LoginResponseDTO response =
                new LoginResponseDTO(token, "Bearer");

        return ResponseEntity.ok(response);
    }
}
