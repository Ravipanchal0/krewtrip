package com.krewtrip.user.controller;

import com.krewtrip.auth.service.UserPrincipal;
import com.krewtrip.user.dto.*;
import com.krewtrip.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/me")
@Validated
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<UserResponse> getProfile(@AuthenticationPrincipal UserPrincipal userPrincipal){
        UserResponse user = userService.getUserById(userPrincipal.getId());
        return new ResponseEntity<>(user,HttpStatus.OK);
    }

    @PatchMapping
    public ResponseEntity<UserResponse> updateUserDetails(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody UpdateUserRequest request
    ){
        UserResponse updatedUser = userService.updateUserDetails(userPrincipal.getId(),request);
        return new ResponseEntity<>(updatedUser,HttpStatus.OK);
    }

    @PatchMapping("change-password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request){
        userService.changePassword(userDetails.getUsername(),request);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAccount(
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ){
        userService.deleteUserById(userPrincipal.getId());

        return ResponseEntity.noContent().build();
    }


}
