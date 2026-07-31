package com.domain.controller;

import com.domain.model.dto.WatchList.WatchlistRequest;
import com.domain.model.dto.WatchList.WatchlistResponse;
import com.domain.model.entities.Instrument;
import com.domain.model.entities.User;
import com.domain.model.entities.Watchlist;
import com.domain.repository.InstrumentRepository;
import com.domain.repository.WatchlistRepository;
import com.domain.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/watchlist")
@RequiredArgsConstructor
public class WatchlistController {

    private final WatchlistRepository watchlistRepository;
    private final InstrumentRepository instrumentRepository;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<WatchlistResponse>> getUserWatchlist(@RequestParam Long userId) {
        List<Watchlist> items = watchlistRepository.findByUserId(userId);
        List<WatchlistResponse> response = items.stream()
                    .map(w -> new WatchlistResponse(w.getId(), w.getUser().getId(), w.getInstrumentName(), w.getInstrument() != null ? w.getInstrument().getId() : null, w.getAddedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<String> addToWatchlist(@RequestBody WatchlistRequest request) {
        User user = userService.getUserById(request.getUserId());
            Instrument instrument = null;

            if (request.getInstrumentId() != null) {
                instrument = instrumentRepository.findById(request.getInstrumentId())
                        .orElseThrow(() -> new RuntimeException("Instrument not found"));
            } else if (request.getInstrumentName() != null && !request.getInstrumentName().isBlank()) {
                var list = instrumentRepository.findByNameContainingIgnoreCase(request.getInstrumentName());
                if (list.isEmpty()) {
                    return ResponseEntity.badRequest().body("Instrument not found by name");
                }
                instrument = list.get(0);
            }

            // Prevent duplicates by instrument name for the same user
            if (watchlistRepository.findByUserIdAndInstrumentName(user.getId(), request.getInstrumentName()).isPresent()) {
                return ResponseEntity.badRequest().body("Already in watchlist");
            }

            Watchlist item = new Watchlist();
            item.setUser(user);
            item.setInstrument(instrument);
            item.setInstrumentName(request.getInstrumentName() != null ? request.getInstrumentName() : (instrument != null ? instrument.getName() : null));
            item.setAddedAt(LocalDateTime.now());

            watchlistRepository.save(item);
            return ResponseEntity.ok("Added to watchlist");
        }

        @DeleteMapping
        public ResponseEntity<String> removeFromWatchlist(@RequestBody WatchlistRequest request) {
            User user = userService.getUserById(request.getUserId());
            Instrument instrument = null;

            if (request.getInstrumentId() != null) {
                instrument = instrumentRepository.findById(request.getInstrumentId())
                        .orElseThrow(() -> new RuntimeException("Instrument not found"));
            }

            if (request.getInstrumentId() != null && instrument != null) {
                watchlistRepository.findByUserAndInstrument(user, instrument)
                        .ifPresent(watchlistRepository::delete);
            } else if (request.getInstrumentName() != null && !request.getInstrumentName().isBlank()) {
                watchlistRepository.findByUserIdAndInstrumentName(user.getId(), request.getInstrumentName())
                        .ifPresent(watchlistRepository::delete);
            }

            return ResponseEntity.ok("Removed from watchlist");
        }
}
