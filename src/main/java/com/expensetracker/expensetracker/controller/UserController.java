package com.expensetracker.expensetracker.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * User registration is handled by AuthController.
 * Do not expose a generic endpoint that accepts or returns the User entity,
 * because the entity contains the stored password hash.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
}
