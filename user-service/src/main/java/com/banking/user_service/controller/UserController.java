package com.banking.user_service.controller;


import com.banking.user_service.dto.AuthUserRequest;
import com.banking.user_service.entity.User;
import com.banking.user_service.feign.AuthFeignClient;
import com.banking.user_service.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    public User saveUser( @RequestBody User user){
        return userService.saveUser(user);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<User> getAllUsers(){
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','USER')")
    public User userByID(@PathVariable Long id){
        return userService.getUserById(id);
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public  User userUpdate(@PathVariable Long id,
                            @RequestBody User user){
        return  userService.updateUser(id,user);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String deleteUser(@PathVariable Long id){
        return userService.deleteUser(id);
    }

}
