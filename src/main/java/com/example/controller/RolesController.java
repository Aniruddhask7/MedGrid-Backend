package com.example.controller;

import com.example.entity.Roles;
import com.example.service.RolesServices;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/role")
public class RolesController {

    public RolesServices rolesServices;

    public RolesController(RolesServices rolesServices) {
        this.rolesServices = rolesServices;
    }




    // CREATE ROLE
    @PostMapping
    public ResponseEntity<Roles> createRoles(@RequestBody Roles roles) {

        Roles savedRole = rolesServices.createRoles(roles);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedRole);
    }

    // GET ROLE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Optional<Roles>> getRoleById(@PathVariable long id) {

        Optional<Roles> roles = rolesServices.getRoleById(id);

        return ResponseEntity.ok(roles);
    }

    // GET ALL ROLES
    @GetMapping("/get")
    public ResponseEntity<List<Roles>> getAllRoles() {

        List<Roles> roles = rolesServices.getAllRoles();

        return ResponseEntity.ok(roles);
    }

    // UPDATE ROLE
    @PutMapping("/{id}")
    public ResponseEntity<Roles> updateRole(
            @PathVariable long id,
            @RequestBody Roles roles) {

        Roles updatedRole = rolesServices.updateRole(id, roles);

        return ResponseEntity.ok(updatedRole);
    }

    // DELETE ROLE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRole(@PathVariable long id) {

        rolesServices.deleteRole(id);

        return ResponseEntity.ok("Role deleted successfully");
    }
}