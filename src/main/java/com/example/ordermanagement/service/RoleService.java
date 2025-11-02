package com.example.ordermanagement.service;

import com.example.ordermanagement.entity.Role;
import com.example.ordermanagement.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RoleService {
    
    @Autowired
    private RoleRepository roleRepository;

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Optional<Role> getRoleById(Long id) {
        return roleRepository.findById(id);
    }

    public Optional<Role> getRoleByName(String name) {
        return roleRepository.findByName(name);
    }

    public Role createRole(Role role) {
        if (roleRepository.existsByName(role.getName())) {
            throw new RuntimeException("Role already exists: " + role.getName());
        }
        return roleRepository.save(role);
    }

    public Role updateRole(Role role) {
        Role existingRole = roleRepository.findById(role.getId())
            .orElseThrow(() -> new RuntimeException("Role not found"));
        
        if (!existingRole.getName().equals(role.getName()) 
            && roleRepository.existsByName(role.getName())) {
            throw new RuntimeException("Role name already exists: " + role.getName());
        }
        
        return roleRepository.save(role);
    }

    public void deleteRole(Long id) {
        roleRepository.deleteById(id);
    }
}

