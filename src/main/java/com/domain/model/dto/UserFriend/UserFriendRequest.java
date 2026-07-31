package com.domain.model.dto.UserFriend;

import com.domain.model.enums.FriendStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserFriendRequest {

    private Long userId;

    private Long friendId;

    private FriendStatus status;

}