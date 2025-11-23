package se.jensen.meiying.chat.service;

import se.jensen.meiying.chat.model.User;
import se.jensen.meiying.chat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        user.setIsOnline(false);
        user.setIsDeleted(false);

        return userRepository.save(user);
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsernameAndIsDeletedFalse(username)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid credentials");
        }

        user.setIsOnline(true);
        return userRepository.save(user);
    }

    public void logout(Long userId) {
        userRepository.updateOnlineStatus(userId, false);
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
            return true;
        }
        return false;
    }
}