package com.example.controller;

import com.example.entity.Roles;
import com.example.entity.User;
import com.example.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    public UserService userService;
    public UserController(UserService userService){
        this.userService = userService;
    }


    @PostMapping
    public ResponseEntity<String>createUser(@RequestBody User user){
        userService.createUser(user);

        return ResponseEntity.status(HttpStatus.CREATED).body("User created successfully");
    }


    @GetMapping("/{id}")
    public ResponseEntity<User>getUserById(@PathVariable  Long id){
       User user =  userService.getUserById(id);

       return ResponseEntity.ok(user);

    }


    @PostMapping("/{user_id}/roles/{role_id}")
    public ResponseEntity<String>addInfo(@PathVariable long user_id , @PathVariable long role_id) {
        userService.addnewInfo(user_id ,role_id );

        return ResponseEntity.status(HttpStatus.CREATED).body("Connected successfully");
    }



}
