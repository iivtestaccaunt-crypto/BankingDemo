package com.example.bankingdemo.Service;
import com.example.bankingdemo.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    AuthResponse login(AuthRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    AuthResponse register(RegisterRequest request);

    UserDto getUserById(Long id);

    Page<UserDto> getAllUsers(Pageable pageable);

    UserDto updateUser(Long id, UserDto userDto);

    void deleteUser(Long id);
}
