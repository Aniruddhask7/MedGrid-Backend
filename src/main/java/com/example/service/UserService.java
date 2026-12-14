package com.example.service;

import com.example.entity.Roles;
import com.example.entity.User;
import com.example.exception.EmailAlreadyExistsException;
import com.example.exception.UserNotFoundException;
import com.example.repository.RolesRepository;
import com.example.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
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
    public void createUser(User user) {

        if (userRepository.countByEmail(user.getEmail()) > 0) {
            throw new EmailAlreadyExistsException("Email already exists");
        }
        userRepository.save(user);
    }


    @Transactional
    public User getUserById(long id){
      User UserOptional =  userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found"));

       return UserOptional;

    }


    @Transactional
    public List<User> getAllUser() {
        return userRepository.findAll();
    }


    @Transactional
    public void deleteUser(long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        userRepository.delete(user);
    }



    @Transactional
    public User updateUser(long id , User user){
         User Existinguser =  userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found with Id "));

        Existinguser.setName(user.getName());
        Existinguser.setEmail(user.getEmail());
        Existinguser.setPassword(user.getPassword());
        Existinguser.setAddress(user.getAddress());
        Existinguser.setPhone(user.getPhone());

       return userRepository.save(Existinguser);




    }






@Transactional
    public void addnewInfo(long user_id , long role_id){
       User user =  userRepository.getReferenceById(user_id);
      Roles role =   rolesRepository.getReferenceById(role_id);

      user.addRoles(role);



    }


}
