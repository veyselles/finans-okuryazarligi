package com.domain.model.dto.Level;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LevelResponse {

    private Long id;

    private Integer levelNumber;

    private Integer requiredXp;

    private String levelName;

}