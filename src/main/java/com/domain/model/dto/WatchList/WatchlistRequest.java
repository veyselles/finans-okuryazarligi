package com.domain.model.dto.WatchList;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WatchlistRequest {

    private Long userId;
    private String instrumentName;
    private Long instrumentId;
}
