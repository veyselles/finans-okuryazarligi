package com.domain.model.dto.WatchList;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WatchlistResponse {

    private Long id;
    private Long userId;
    private String instrumentName;
    private Long instrumentId;
    private LocalDateTime addedAt;
}
