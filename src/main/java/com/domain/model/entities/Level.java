package com.domain.model.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "LEVELS")
@Getter
@Setter
@NoArgsConstructor
public class Level {
    
    @Id
    //@GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LEVEL_ID")
    private Long id;

    @Column(name = "LEVEL_NUMBER", nullable = false, unique = true)
    private Integer levelNumber;

    @Column(name = "REQUIRED_XP", nullable = false)
    private Integer requiredXp;

    @Column(name = "LEVEL_NAME", length = 20)
    private String levelName;

    // MANUEL KURUCU: Hata veren "The constructor Level(...) is undefined" sorununu bu bitirecek
    public Level(Long id, Integer levelNumber, Integer requiredXp, String levelName) {
        this.id = id;
        this.levelNumber = levelNumber;
        this.requiredXp = requiredXp;
        this.levelName = levelName;
    }
}