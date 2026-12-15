package com.example.service;

import com.example.entity.Roles;
import com.example.repository.RolesRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RolesServices {

    private final RolesRepository rolesRepository;

    public RolesServices(RolesRepository rolesRepository) {
        this.rolesRepository = rolesRepository;
    }

    // CREATE ROLE
    @Transactional
    public Roles createRoles(Roles roles) {
        return rolesRepository.save(roles);
    }

    // GET ROLE BY ID
    @Transactional
    public Optional<Roles> getRoleById(Long id) {

        return rolesRepository.findById(id);

    }

    // GET ALL ROLES
    @Transactional
    public List<Roles> getAllRoles() {

        return rolesRepository.findAll();
    }

    // UPDATE ROLE
    @Transactional
    public Roles updateRole(Long id, Roles roles) {

        Roles existingRole = rolesRepository.findById(id).orElseThrow(() -> new RuntimeException("Role not found"));

        existingRole.setRoll_name(roles.getRoll_name());
        existingRole.setDescription(roles.getDescription());

        return rolesRepository.save(existingRole);
    }

    // DELETE ROLE
    @Transactional
    public void deleteRole(Long id) {

        Roles existingRole = rolesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        if (!existingRole.getUsers().isEmpty()) {
            throw new RuntimeException(
                    "Cannot delete role because users are assigned to it"
            );
        }

        rolesRepository.delete(existingRole);
    }
}