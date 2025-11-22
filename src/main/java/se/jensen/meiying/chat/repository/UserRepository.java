package se.jensen.meiying.chat.repository;

import se.jensen.meiying.chat.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    List<User> findByIsOnlineTrue();

    List<User> findByIsDeletedFalse();

    Optional<User> findByUsernameAndIsDeletedFalse(String username);

    @Modifying
    @Query("UPDATE User u SET u.isOnline = :status WHERE u.id = :userId")
    void updateOnlineStatus(@Param("userId") Long userId, @Param("status") Boolean status);

    @Modifying
    @Query("UPDATE User u SET u.isDeleted = true, u.isOnline = false, u.username = CONCAT('deleted_user_', u.id) WHERE u.id = :userId")
    void softDeleteUser(@Param("userId") Long userId);

    boolean existsByUsernameAndIsDeletedFalse(String username);
}