package com.example.ordermanagement.controller;

import com.example.ordermanagement.entity.Role;
import com.example.ordermanagement.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/roles")
@PreAuthorize("hasRole('ADMIN')")
public class RoleController {
    
    @Autowired
    private RoleService roleService;

    @GetMapping
    public String listRoles(Model model) {
        List<Role> roles = roleService.getAllRoles();
        model.addAttribute("roles", roles);
        return "roles/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("role", new Role());
        return "roles/form";
    }

    @PostMapping("/create")
    public String createRole(@ModelAttribute Role role, RedirectAttributes redirectAttributes) {
        try {
            roleService.createRole(role);
            redirectAttributes.addFlashAttribute("successMessage", "角色创建成功！");
            return "redirect:/roles";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "创建角色失败: " + e.getMessage());
            return "redirect:/roles/new";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Role role = roleService.getRoleById(id)
                .orElseThrow(() -> new RuntimeException("角色不存在"));
            model.addAttribute("role", role);
            return "roles/form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/roles";
        }
    }

    @PostMapping("/update")
    public String updateRole(@ModelAttribute Role role, RedirectAttributes redirectAttributes) {
        try {
            roleService.updateRole(role);
            redirectAttributes.addFlashAttribute("successMessage", "角色更新成功！");
            return "redirect:/roles";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "更新角色失败: " + e.getMessage());
            return "redirect:/roles/edit/" + role.getId();
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteRole(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            roleService.deleteRole(id);
            redirectAttributes.addFlashAttribute("successMessage", "角色删除成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "删除角色失败: " + e.getMessage());
        }
        return "redirect:/roles";
    }
}

