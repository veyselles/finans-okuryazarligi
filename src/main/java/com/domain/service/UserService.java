package com.domain.service;

import com.domain.model.entities.User;
import com.domain.model.dto.Auth.LoginRequest;
import com.domain.model.dto.Auth.LoginResponse;
import com.domain.model.dto.Auth.RegisterRequest;
import com.domain.model.dto.User.UserResponse;

public interface UserService {
    
    void registerUser(RegisterRequest request);

    LoginResponse login(LoginRequest request);
    
    User getUserById(Long userId);
    
    User getUserByEmail(String email);

    UserResponse getUserResponseById(Long userId);

    void addXpToUser(Long userId, Integer xpAmount);

    void sendFriendRequest(Long senderId, String receiverEmail);
    
    void sendFriendRequestByUsername(Long senderId, String receiverUsername);
    
    void sendFriendRequestById(Long senderId, Long receiverId);
    
    void acceptFriendRequest(Long userId, Long friendId);
}
