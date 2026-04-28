package com.secondhand.controller;

import com.secondhand.dto.ApiResponse;
import com.secondhand.model.User;
import com.secondhand.storage.InMemoryStorage;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final InMemoryStorage storage;
    
    public UserController(InMemoryStorage storage) {
        this.storage = storage;
    }
    
    @GetMapping
    public ApiResponse<Collection<User>> getAllUsers() {
        return ApiResponse.success(storage.getUsers().values());
    }
    
    @GetMapping("/{userId}")
    public ApiResponse<User> getUserById(@PathVariable String userId) {
        User user = storage.getUsers().get(userId);
        if (user == null) {
            return ApiResponse.error("User not found");
        }
        return ApiResponse.success(user);
    }
    
    @GetMapping("/username/{username}")
    public ApiResponse<User> getUserByUsername(@PathVariable String username) {
        User user = storage.getUsers().values().stream()
                .filter(u -> username.equals(u.getUsername()))
                .findFirst()
                .orElse(null);
        if (user == null) {
            return ApiResponse.error("User not found");
        }
        return ApiResponse.success(user);
    }
}