package com.krewtrip.user.service;

import com.krewtrip.user.dto.PasswordResetRequest;
import com.krewtrip.enums.AccountStatus;
import com.krewtrip.enums.Role;
import com.krewtrip.user.dto.*;
import com.krewtrip.user.entity.User;
import com.krewtrip.user.mapper.UserMapper;
import com.krewtrip.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserResponse registerUser(RegisterRequest request){
        String email = request.email().trim();

        if(userRepository.findByEmail(email).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(){
        List<User> users = userRepository.findAll();
        return users.stream().map(userMapper::toDto).toList();
    }


    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        return userMapper.toDto(user);
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest request){
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        if(user.getAccountStatus() != AccountStatus.ACTIVE){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"User is inactive");
        }

        if(passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Old password doesn't match");
        }
        if(passwordEncoder.matches(request.newPassword(), user.getPasswordHash())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"New password must be different from old password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public UserResponse updateUserDetails(Long id, UpdateUserRequest request){
        User user = userRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        if(user.getAccountStatus() != AccountStatus.ACTIVE){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"User is inactive");
        }

        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim());

        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }

    @Transactional
    public UserResponse changeAccountStatus(Long id, UpdateUserAccountStatusRequest request){
        User user = userRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        if(user.getRole() == Role.ADMIN){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin account status cannot be changed");
        }

        user.setAccountStatus(request.status());
        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }


    @Transactional
    public void deleteUserById(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        if(user.getRole() == Role.ADMIN){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin account can not be deleted");
        }
        userRepository.delete(user);
    }

    @Transactional
    public void resetPassword(Long id, @Valid PasswordResetRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));

        if(user.getRole() == Role.ADMIN){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin account password can not be reset");
        }

        if(passwordEncoder.matches(request.newPassword(), user.getPasswordHash())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"New password must be different from old password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }
}
