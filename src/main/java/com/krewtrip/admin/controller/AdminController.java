package com.krewtrip.admin.controller;

import com.krewtrip.user.dto.PasswordResetRequest;
import com.krewtrip.user.dto.UpdateUserAccountStatusRequest;
import com.krewtrip.user.dto.UserResponse;
import com.krewtrip.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/user")
@Validated
public class AdminController {

    public final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        List<UserResponse> users = userService.getAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @GetMapping("{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id){
        UserResponse user = userService.getUserById(id);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PatchMapping("{id}/status")
    public ResponseEntity<UserResponse> changeUserAccountStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserAccountStatusRequest request
    ){
        UserResponse user = userService.changeAccountStatus(id,request);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @PatchMapping("{id}/reset-password")
    public ResponseEntity<Void> resetUserPassword(
            @PathVariable Long id,
            @Valid @RequestBody PasswordResetRequest request){

        userService.resetPassword(id,request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteUserAccount(@PathVariable Long id){
        userService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }
}
