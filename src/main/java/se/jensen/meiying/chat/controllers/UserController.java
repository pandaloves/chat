package se.jensen.meiying.chat.controllers;

import se.jensen.meiying.chat.dto.LoginRequestDTO;
import se.jensen.meiying.chat.model.User;
import se.jensen.meiying.chat.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody User user) {
        try {
            User registeredUser = userService.register(user);
            return ResponseEntity.ok(registeredUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        try {
            User loggedInUser = userService.login(loginRequest.getUsername(), loginRequest.getPassword());
            return ResponseEntity.ok(loggedInUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/logout/{userId}")
    public ResponseEntity<?> logout(@PathVariable Long userId) {
        try {
            userService.logout(userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Logout failed");
        }
    }

    @GetMapping("/online")
    public ResponseEntity<List<User>> getOnlineUsers() {
        return ResponseEntity.ok(userService.getOnlineUsers());
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deleteUser(
            @PathVariable Long userId,
            @RequestHeader("X-User-Id") Long requestingUserId) {
        try {
            boolean deleted = userService.deleteUser(userId, requestingUserId);
            if (deleted) {
                return ResponseEntity.ok().body("User account deleted successfully");
            } else {
                return ResponseEntity.badRequest().body("Failed to delete user account");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{userId}/hard")
    public ResponseEntity<?> hardDeleteUser(
            @PathVariable Long userId,
            @RequestHeader("X-User-Id") Long requestingUserId) {
        try {
            boolean deleted = userService.hardDeleteUser(userId, requestingUserId);
            if (deleted) {
                return ResponseEntity.ok().body("User account permanently deleted");
            } else {
                return ResponseEntity.badRequest().body("Failed to delete user account");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}