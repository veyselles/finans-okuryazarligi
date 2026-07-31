package com.domain.model.dto.Level;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LevelRequest {

    private Integer levelNumber;

    private Integer requiredXp;

    private String levelName;

}