package com.domain.model.dto.UserFriend;

import com.domain.model.enums.FriendStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class UserFriendResponse {

    private Long userId;

    private String userUsername;

    private Long friendId;

    private String friendUsername;

    private FriendStatus status;

    private LocalDateTime createdAt;

}