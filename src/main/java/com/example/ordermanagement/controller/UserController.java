package com.example.ordermanagement.controller;

import com.example.ordermanagement.entity.User;
import com.example.ordermanagement.entity.Role;
import com.example.ordermanagement.service.UserService;
import com.example.ordermanagement.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    
    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @GetMapping
    public String listUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "users/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        User user = new User();
        model.addAttribute("user", user);
        model.addAttribute("allRoles", roleService.getAllRoles());
        model.addAttribute("selectedRoles", new HashSet<Long>());
        return "users/form";
    }

    @PostMapping("/create")
    public String createUser(@ModelAttribute User user,
                            @RequestParam(value = "roleIds", required = false) List<Long> roleIds,
                            RedirectAttributes redirectAttributes) {
        try {
            // 设置角色
            if (roleIds != null && !roleIds.isEmpty()) {
                Set<Role> roles = new HashSet<>();
                for (Long roleId : roleIds) {
                    roleService.getRoleById(roleId).ifPresent(roles::add);
                }
                user.setRoles(roles);
            }
            
            userService.createUser(user);
            redirectAttributes.addFlashAttribute("successMessage", "用户创建成功！");
            return "redirect:/users";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "创建用户失败: " + e.getMessage());
            redirectAttributes.addFlashAttribute("allRoles", roleService.getAllRoles());
            return "redirect:/users/new";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
            model.addAttribute("user", user);
            model.addAttribute("allRoles", roleService.getAllRoles());
            
            // 获取用户已选择的角色ID
            Set<Long> selectedRoles = new HashSet<>();
            for (Role role : user.getRoles()) {
                selectedRoles.add(role.getId());
            }
            model.addAttribute("selectedRoles", selectedRoles);
            
            return "users/form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/users";
        }
    }

    @PostMapping("/update")
    public String updateUser(@ModelAttribute User user,
                            @RequestParam(value = "roleIds", required = false) List<Long> roleIds,
                            @RequestParam(value = "password", required = false) String password,
                            RedirectAttributes redirectAttributes) {
        try {
            // 设置角色
            Set<Role> roles = new HashSet<>();
            if (roleIds != null && !roleIds.isEmpty()) {
                for (Long roleId : roleIds) {
                    roleService.getRoleById(roleId).ifPresent(roles::add);
                }
            }
            user.setRoles(roles);
            
            // 如果没有提供新密码，设置为null，让service保持原密码
            if (password != null && !password.isEmpty()) {
                user.setPassword(password);
            } else {
                user.setPassword(null); // 设置为null，让service保持原密码
            }
            
            userService.updateUser(user);
            redirectAttributes.addFlashAttribute("successMessage", "用户更新成功！");
            return "redirect:/users";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "更新用户失败: " + e.getMessage());
            return "redirect:/users/edit/" + user.getId();
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "用户删除成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "删除用户失败: " + e.getMessage());
        }
        return "redirect:/users";
    }

    @GetMapping("/toggle-status/{id}")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
            user.setEnabled(!user.isEnabled());
            userService.updateUser(user);
            redirectAttributes.addFlashAttribute("successMessage", 
                "用户" + (user.isEnabled() ? "启用" : "禁用") + "成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "操作失败: " + e.getMessage());
        }
        return "redirect:/users";
    }
}

