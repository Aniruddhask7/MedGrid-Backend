package com.example.controller;

import com.example.entity.Roles;
import com.example.service.RolesServices;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/role")
public class RolesController {

    public RolesServices rolesServices;
    public RolesController( RolesServices rolesServices){
        this.rolesServices = rolesServices;
    }


    @PostMapping
    public ResponseEntity<String>createRoles(@RequestBody Roles roles){
        rolesServices.createRoles(roles);
        return ResponseEntity.status(HttpStatus.CREATED).body("Roles created successfully");
    }


    @GetMapping("/{id}")
    public ResponseEntity<Roles>getRoleById(@PathVariable long id){
      Roles roles = rolesServices.getRoleById(id);
        return ResponseEntity.ok(roles);
    }




}
