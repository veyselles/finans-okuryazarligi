package com.domain.controller;

import com.domain.model.dto.UserFriend.UserFriendResponse;
import com.domain.model.entities.UserFriend;
import com.domain.service.UserService;
import com.domain.repository.UserFriendRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendController {

    private final UserService userService;
    private final UserFriendRepository userFriendRepository;

    // Send friend request: POST /api/friends/request?senderId=...&receiverEmail=...
    @PostMapping("/request")
    public ResponseEntity<String> sendFriendRequest(
            @RequestParam Long senderId,
            @RequestParam(required = false) String receiverEmail,
            @RequestParam(required = false) String receiverUsername,
            @RequestParam(required = false) Long receiverId
    ) {
        if (receiverUsername != null && !receiverUsername.trim().isEmpty()) {
            userService.sendFriendRequestByUsername(senderId, receiverUsername);
        } else if (receiverEmail != null && !receiverEmail.trim().isEmpty()) {
            userService.sendFriendRequest(senderId, receiverEmail);
        } else if (receiverId != null) {
            userService.sendFriendRequestById(senderId, receiverId);
        } else {
            return ResponseEntity.badRequest().body("receiverUsername, receiverEmail or receiverId required");
        }
        return ResponseEntity.ok("Friend request sent");
    }

    // Accept friend request: PUT /api/friends/respond?userId=...&senderId=...
    @PutMapping("/respond")
    public ResponseEntity<String> acceptFriend(@RequestParam Long userId, @RequestParam Long senderId) {
        userService.acceptFriendRequest(userId, senderId);
        return ResponseEntity.ok("Friend request accepted");
    }

    // List friends (accepted) for a user
    @GetMapping
    public ResponseEntity<List<UserFriendResponse>> listFriends(@RequestParam Long userId) {
        List<UserFriend> sentOrAccepted = userFriendRepository.findByUserId(userId);
        List<UserFriend> incoming = userFriendRepository.findByFriendId(userId);

        List<UserFriend> combined = new java.util.ArrayList<>();
        combined.addAll(sentOrAccepted);
        combined.addAll(incoming);

        List<UserFriendResponse> resp = combined.stream()
                .filter(uf -> uf.getStatus() != null)
                .distinct()
                .map(uf -> {
                    UserFriendResponse r = new UserFriendResponse();
                    r.setUserId(uf.getUser().getId());
                    r.setUserUsername(uf.getUser().getUsername());
                    r.setFriendId(uf.getFriend().getId());
                    r.setFriendUsername(uf.getFriend().getUsername());
                    r.setStatus(uf.getStatus());
                    r.setCreatedAt(uf.getCreatedAt());
                    return r;
                }).collect(Collectors.toList());
        return ResponseEntity.ok(resp);
    }
}
