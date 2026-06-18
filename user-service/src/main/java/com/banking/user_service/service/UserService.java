package com.banking.user_service.service;
import com.banking.user_service.dto.AuthUserRequest;
import com.banking.user_service.entity.User;
import com.banking.user_service.exception.ResourceNotFoundException;
import com.banking.user_service.feign.AuthFeignClient;
import com.banking.user_service.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AuthFeignClient authFeignClient;

    public User saveUser(User user){
        System.out.println("SAVE USER START");

        if(userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
            User saved = userRepository.save(user);
        System.out.println("USER SAVED");

            AuthUserRequest request = new AuthUserRequest();
            request.setName(user.getName());
            request.setEmail(user.getEmail());
            request.setPassword("12345678");
            request.setRole("ROLE_USER");
        System.out.println("BEFORE FEIGN");

        try {
            authFeignClient.registerUser(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("AFTER FEIGN");
            return saved;

    }

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    public User getUserById(Long id){
        return userRepository.findById(id).orElseThrow(
                ()->new ResourceNotFoundException("User not found with id : " + id));
    }

    public User updateUser(Long id,User updatedUser){
                User user=userRepository.findById(id)
                        .orElseThrow(()->new ResourceNotFoundException("User not found with id : " + id));
                user.setName(updatedUser.getName());
                user.setEmail(updatedUser.getEmail());
                user.setMobile(updatedUser.getMobile());
                user.setAddress(updatedUser.getAddress());

                return userRepository.save(user);
    }

    public String deleteUser(Long id){
        User user=userRepository.findById(id).orElseThrow(
                ()->new RuntimeException("User not found with id : " + id));

        userRepository.delete(user);
        return "User Deleted successfully";
    }
}
