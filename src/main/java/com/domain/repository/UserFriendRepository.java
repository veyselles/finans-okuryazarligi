package com.domain.repository;

import com.domain.model.entities.UserFriend;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.domain.model.keys.UserFriendId; // Bunu import etmeyi unutma

public interface UserFriendRepository extends JpaRepository<UserFriend, UserFriendId> {
    
    Optional<UserFriend> findByUserIdAndFriendId(Long userId, Long friendId);
    
    boolean existsByUserIdAndFriendId(Long userId, Long friendId);
    
    java.util.List<UserFriend> findByUserId(Long userId);

    java.util.List<UserFriend> findByFriendId(Long friendId);
}