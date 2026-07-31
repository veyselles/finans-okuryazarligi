package com.domain.service.impl;

import com.domain.exception.DuplicateResourceException;
import com.domain.exception.InvalidCredentialsException;
import com.domain.exception.InvalidRequestException;
import com.domain.exception.ResourceNotFoundException;
import com.domain.model.dto.Auth.LoginRequest;
import com.domain.model.dto.Auth.LoginResponse;
import com.domain.model.dto.Auth.RegisterRequest;
import com.domain.model.dto.User.UserResponse;
import com.domain.model.entities.Level;
import com.domain.model.entities.User;
import com.domain.model.entities.UserFriend;
import com.domain.model.entities.Wallet; 
import com.domain.model.enums.CurrencyCode; 
import com.domain.model.enums.FriendStatus;
import com.domain.repository.LevelRepository;
import com.domain.repository.UserFriendRepository;
import com.domain.repository.UserRepository;
import com.domain.repository.WalletRepository;
import com.domain.service.UserService;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



import java.math.BigDecimal; 
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final LevelRepository levelRepository;
    private final UserFriendRepository userFriendRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final com.config.JwtUtil jwtUtil;
    private final com.domain.service.NotificationService notificationService;
    
    @PostConstruct
    public void initLevels() {
        if (levelRepository.count() == 0) {
            levelRepository.saveAll(List.of(
                new Level(1L, 1, 0, "Çaylak"),
                new Level(2L, 2, 100, "Acemi Yatırımcı"),
                new Level(3L, 3, 300, "Analist"),
                new Level(4L, 4, 600, "Uzman Yatırımcı"),
                new Level(5L, 5, 1000, "Portföy Yöneticisi"),
                new Level(6L, 6, 5000, "Yavru Balina"),
                new Level(7L, 7, 10000, "Balina"),
                new Level(8L, 8, 15000, "EMİN KRAL KİNGO")
                

            ));
        }
    }

    @Override
    @Transactional
    public void registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("duplicate.email", request.getEmail());
        }
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new InvalidRequestException("auth.username.required");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("duplicate.username", request.getUsername());
        }

        User newUser = new User();
        newUser.setFirstName(request.getFirstName());
        newUser.setLastName(request.getLastName());
        newUser.setBirthDate(request.getBirthDate());
        newUser.setEmail(request.getEmail());
        newUser.setUsername(request.getUsername());
        newUser.setPasswordHash(passwordEncoder.encode(request.getPassword())); 
        newUser.setLiteracyScore(0);
        newUser.setXpPoints(0);
        newUser.setCreatedAt(LocalDateTime.now());
        
        Level beginnerLevel = levelRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("Sistem hatası: Başlangıç seviyesi bulunamadı!"));
        newUser.setLevel(beginnerLevel);
        
        User savedUser = userRepository.saveAndFlush(newUser);
        
        Wallet wallet = new Wallet();
        wallet.setCurrencyCode(CurrencyCode.TRY);
        wallet.setBalance(new BigDecimal("10000.00"));
        wallet.setLastUpdated(LocalDateTime.now());
        wallet.setUser(savedUser);
        
        walletRepository.saveAndFlush(wallet);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            throw new InvalidRequestException("auth.email.password.required");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("invalid.credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("invalid.credentials");
        }

        String token = jwtUtil.generateToken(user);
        return new LoginResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getUsername(),
                token
        );
        
    }

    @Override
    public UserResponse getUserResponseById(Long userId) {
        User user = getUserById(userId);
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setBirthDate(user.getBirthDate());
        response.setEmail(user.getEmail());
        response.setUsername(user.getUsername());
        response.setLiteracyScore(user.getLiteracyScore());
        response.setXpPoints(user.getXpPoints());
        response.setLevelId(user.getLevel() != null ? user.getLevel().getId() : null);
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    @Override
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found", userId));
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("user.by_email.not.found", email));
    }

    @Override
    @Transactional
    public void addXpToUser(Long userId, Integer xpAmount) {
        User user = getUserById(userId);
        int newXp = (user.getXpPoints() == null ? 0 : user.getXpPoints()) + (xpAmount == null ? 0 : xpAmount);
        user.setXpPoints(newXp);

        List<Level> levels = levelRepository.findAll();
        levels.stream()
                .filter(level -> level.getRequiredXp() != null && level.getRequiredXp() <= newXp)
                .max(java.util.Comparator.comparing(Level::getRequiredXp))
                .ifPresent(user::setLevel);

        userRepository.save(user);
    }

    @Override
    @Transactional
    public void sendFriendRequest(Long senderId, String receiverEmail) {
        User sender = getUserById(senderId);
        User receiver = getUserByEmail(receiverEmail);
        
        if (sender.getId().equals(receiver.getId())) {
            throw new InvalidRequestException("friendrequest.cannot_self");
        }

        boolean alreadyExists = userFriendRepository.existsByUserIdAndFriendId(sender.getId(), receiver.getId());
        if (alreadyExists) {
            throw new DuplicateResourceException("friendrequest.already_exists");
        }

        UserFriend friendRequest = new UserFriend();
        friendRequest.setUser(sender);       
        friendRequest.setFriend(receiver);   
        friendRequest.setStatus(FriendStatus.PENDING);
        friendRequest.setCreatedAt(LocalDateTime.now());
        userFriendRepository.save(friendRequest);
        try {
            notificationService.notifyUser(receiver.getId(), "Yeni arkadaş isteği", sender.getFirstName() + " " + sender.getLastName() + " size arkadaşlık isteği gönderdi.");
        } catch (Exception e) {
        }
    }
    
    @Override
    @Transactional
    public void sendFriendRequestByUsername(Long senderId, String receiverUsername) {
        User sender = getUserById(senderId);
        User receiver = userRepository.findByUsername(receiverUsername)
                .orElseThrow(() -> new ResourceNotFoundException("resource.not.found", receiverUsername));
        
        
        if (sender.getId().equals(receiver.getId())) {
            throw new InvalidRequestException("friendrequest.cannot_self");
        }

        boolean alreadyExists = userFriendRepository.existsByUserIdAndFriendId(sender.getId(), receiver.getId());
        if (alreadyExists) {
            throw new DuplicateResourceException("friendrequest.already_exists");
        }

        UserFriend friendRequest = new UserFriend();
        friendRequest.setUser(sender);
        friendRequest.setFriend(receiver);
        friendRequest.setStatus(FriendStatus.PENDING);
        friendRequest.setCreatedAt(LocalDateTime.now());
        userFriendRepository.save(friendRequest);

        try {
            notificationService.notifyUser(receiver.getId(), "Yeni arkadaş isteği", sender.getFirstName() + " " + sender.getLastName() + " size arkadaşlık isteği gönderdi.");
        } catch (Exception e) {
        }
    }

    @Override
    @Transactional
    public void sendFriendRequestById(Long senderId, Long receiverId) {
        User sender = getUserById(senderId);
        User receiver = getUserById(receiverId);

        if (sender.getId().equals(receiver.getId())) {
            throw new InvalidRequestException("friendrequest.cannot_self");
        }

        boolean alreadyExists = userFriendRepository.existsByUserIdAndFriendId(sender.getId(), receiver.getId());
        if (alreadyExists) {
            throw new DuplicateResourceException("friendrequest.already_exists");
        }

        UserFriend friendRequest = new UserFriend();
        friendRequest.setUser(sender);
        friendRequest.setFriend(receiver);
        friendRequest.setStatus(FriendStatus.PENDING);
        friendRequest.setCreatedAt(LocalDateTime.now());
        userFriendRepository.save(friendRequest);

        try {
            notificationService.notifyUser(receiver.getId(), "Yeni arkadaş isteği", sender.getFirstName() + " " + sender.getLastName() + " size arkadaşlık isteği gönderdi.");
        } catch (Exception e) {
           
        }
    }

    @Override
    @Transactional
    public void acceptFriendRequest(Long userId, Long senderId) {
        UserFriend request = userFriendRepository.findByUserIdAndFriendId(senderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("friendrequest.not.found", senderId, userId));

        if (request.getStatus() == FriendStatus.ACCEPTED) {
            throw new DuplicateResourceException("friendrequest.already_accepted");
        }

        request.setStatus(FriendStatus.ACCEPTED);
        userFriendRepository.save(request);

        UserFriend reciprocal = new UserFriend();
        User friendUser = getUserById(senderId); 
        User mainUser = getUserById(userId);     

        reciprocal.setUser(mainUser);
        reciprocal.setFriend(friendUser);
        reciprocal.setStatus(FriendStatus.ACCEPTED);
        reciprocal.setCreatedAt(LocalDateTime.now());
        userFriendRepository.save(reciprocal);
        try {
            notificationService.notifyUser(senderId, "Arkadaşlık kabul edildi", "" + mainUser.getFirstName() + " " + mainUser.getLastName() + " arkadaşlık isteğinizi kabul etti.");
        } catch (Exception e) {
        }
    }
}