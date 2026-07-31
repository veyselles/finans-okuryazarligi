package com.domain.service;

import com.domain.model.dto.Level.LevelResponse;
import java.util.List;

public interface LevelService {

    List<LevelResponse> getAllLevels();
}
