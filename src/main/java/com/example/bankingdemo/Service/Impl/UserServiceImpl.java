package com.example.bankingdemo.Service.Impl;

import com.example.bankingdemo.Entity.User;
import com.example.bankingdemo.Service.RegistrationService;
import com.example.bankingdemo.Service.UserService;
import com.example.bankingdemo.config.JwtService;
import com.example.bankingdemo.config.TokenService;
import com.example.bankingdemo.dto.AuthRequest;
import com.example.bankingdemo.dto.AuthResponse;
import com.example.bankingdemo.dto.RefreshTokenRequest;
import com.example.bankingdemo.dto.RegisterRequest;
import com.example.bankingdemo.dto.UserDto;
import com.example.bankingdemo.enums.Role;
import com.example.bankingdemo.mapper.UserMapper;
import com.example.bankingdemo.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RegistrationService registrationService;

    @Override
    @Transactional
    public AuthResponse login(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        User dbUser = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        tokenService.revokeAllUserTokens(dbUser);

        String token = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        tokenService.saveUserToken(dbUser, token);
        tokenService.saveUserToken(dbUser, refreshToken);

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .userId(dbUser.getId())
                .role(dbUser.getRole().name())
                .firstName(dbUser.getFirstName())
                .lastName(dbUser.getLastName())
                .email(dbUser.getEmail())
                .build();
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        String username;
        try {
            username = jwtService.extractUsername(refreshToken);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
        }

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!jwtService.isRefreshTokenValid(refreshToken, user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
        }

        if (!tokenService.isTokenValid(refreshToken, user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }

        tokenService.revokeAllUserTokens(user);
        String token = jwtService.generateToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);
        tokenService.saveUserToken(user, token);
        tokenService.saveUserToken(user, newRefreshToken);

        return AuthResponse.builder()
                .token(token)
                .refreshToken(newRefreshToken)
                .userId(user.getId())
                .role(user.getRole().name())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .build();
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        return registrationService.register(request);
    }

    @Transactional(readOnly = true)
    @Override
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        return userMapper.toDto(user);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toDto);
    }

    @Transactional
    @Override
    public UserDto updateUser(Long id, UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));

        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setMiddleName(userDto.getMiddleName());
        user.setRole(Role.valueOf(userDto.getRole()));

        user = userRepository.save(user);
        return userMapper.toDto(user);
    }

    @Transactional
    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsActiveById(id)) {
            throw new EntityNotFoundException("User not found with id: " + id);
        }
        userRepository.softDeleteById(id);
    }
}
