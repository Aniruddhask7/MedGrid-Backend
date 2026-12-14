package com.example.controller;

import com.example.entity.User;
import com.example.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    public UserService userService;
    public UserController(UserService userService){
        this.userService = userService;
    }


    @PostMapping
    public ResponseEntity<String>createUser( @Valid @RequestBody User user){
        userService.createUser(user);

        return ResponseEntity.status(HttpStatus.CREATED).body("User created successfully");
    }


    @GetMapping("/{id}")
    public ResponseEntity<User>getUserById(@PathVariable  Long id){
       User user =  userService.getUserById(id);

       return ResponseEntity.ok(user);

    }



    @GetMapping
    public ResponseEntity<List<User>> getAllUser() {

        List<User> users = userService.getAllUser();

        return ResponseEntity.ok(users);
    }



    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable long id) {
        userService.deleteUser(id);

        return ResponseEntity.status(HttpStatus.OK).body("User Deleted Successfully");
    }



    @PutMapping("/update/{id}")
    public ResponseEntity<User>updateUser(@PathVariable long id , @RequestBody User user){
       User updateUser =  userService.updateUser(id , user);

      return ResponseEntity.ok(updateUser);
    }





    @PostMapping("/{user_id}/roles/{role_id}")
    public ResponseEntity<String>addInfo(@PathVariable long user_id , @PathVariable long role_id) {
        userService.addnewInfo(user_id ,role_id );

        return ResponseEntity.status(HttpStatus.CREATED).body("Connected successfully");
    }



}
