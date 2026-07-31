package com.domain.service.impl;

import com.domain.model.dto.Level.LevelResponse;
import com.domain.model.entities.Level;
import com.domain.repository.LevelRepository;
import com.domain.service.LevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LevelServiceImpl implements LevelService {

    private final LevelRepository levelRepository;

    @Override
    public List<LevelResponse> getAllLevels() {
        return levelRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Level::getLevelNumber, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(l -> {
                    LevelResponse response = new LevelResponse();
                    response.setId(l.getId());
                    response.setLevelNumber(l.getLevelNumber());
                    response.setRequiredXp(l.getRequiredXp());
                    response.setLevelName(l.getLevelName());
                    return response;
                })
                .toList();
    }
}
