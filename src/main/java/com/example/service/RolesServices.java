package com.example.service;

import com.example.entity.Roles;
import com.example.repository.RolesRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RolesServices {

    public RolesRepository rolesRepository;

    public RolesServices(RolesRepository rolesRepository){
        this.rolesRepository =rolesRepository;
    }

    @Transactional
    public void createRoles(Roles roles){
        rolesRepository.save(roles);
    }

    @Transactional
    public Roles getRoleById(Long id){
      Optional<Roles>roleOptional =  rolesRepository.findById(id);

     return roleOptional.get();
    }

}
