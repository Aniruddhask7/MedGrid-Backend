package com.example.service;

import com.example.controller.UserController;
import com.example.entity.Roles;
import com.example.entity.User;
import com.example.repository.RolesRepository;
import com.example.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@Service
public class UserService {

    public UserRepository userRepository;
    public RolesRepository rolesRepository;

    public UserService(UserRepository userRepository ,RolesRepository rolesRepository ){
        this.userRepository = userRepository;
        this.rolesRepository = rolesRepository;
    }



    @Transactional
    public void createUser(User user){
        userRepository.save(user);
    }


    @Transactional
    public User getUserById(long id){
      Optional<User> UserOptional =  userRepository.findById(id);

      return UserOptional.get();

    }



@Transactional
    public void addnewInfo(long user_id , long role_id){
       User user =  userRepository.getReferenceById(user_id);
      Roles role =   rolesRepository.getReferenceById(role_id);

      user.addRoles(role);





    }


}
