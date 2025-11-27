package se.jensen.meiying.chat.service;

import se.jensen.meiying.chat.model.User;
import se.jensen.meiying.chat.repository.UserRepository;
import se.jensen.meiying.chat.controllers.UserEventController;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserEventController userEventController;

    public UserService(UserRepository userRepository, UserEventController userEventController) {
        this.userRepository = userRepository;
        this.userEventController = userEventController;
    }

    public User register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        user.setIsOnline(true);
        user.setIsDeleted(false);
        User saved = userRepository.save(user);
        userEventController.broadcastUserUpdate(saved);
        return saved;
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsernameAndIsDeletedFalse(username)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid credentials");
        }

        user.setIsOnline(true);
        User saved = userRepository.save(user);
        userEventController.broadcastUserOnline(saved);
        return saved;
    }

    public void logout(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setIsOnline(false);
            User savedUser = userRepository.save(user);
            userEventController.broadcastUserOffline(savedUser);
        }
    }

    public List<User> getOnlineUsers() {
        return userRepository.findByIsOnlineTrue();
    }

    public List<User> getAllUsers() {
        return userRepository.findByIsDeletedFalse();
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsernameAndIsDeletedFalse(username);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id).filter(user -> !user.getIsDeleted());
    }

    public boolean deleteUser(Long userId, Long requestingUserId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent() && !user.get().getIsDeleted()) {
            if (userId.equals(requestingUserId)) {
                userRepository.softDeleteUser(userId);
                userEventController.broadcastUserDelete(userId);
                return true;
            }
        }
        return false;
    }

    @Transactional
    public boolean hardDeleteUser(Long userId, Long requestingUserId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            userRepository.deleteById(userId);
            userEventController.broadcastUserDelete(userId);
            return true;
        }
        return false;
    }
}