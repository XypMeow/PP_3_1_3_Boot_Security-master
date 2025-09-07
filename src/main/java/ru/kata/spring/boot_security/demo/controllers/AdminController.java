// AdminController.java
package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.models.Role;
import ru.kata.spring.boot_security.demo.models.User;
import ru.kata.spring.boot_security.demo.services.RoleService;
import ru.kata.spring.boot_security.demo.services.UserService;

import java.util.HashSet;
import java.util.Set;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    @Autowired
    public AdminController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping
    public String showAdminPage(Model model, @AuthenticationPrincipal User currentUser) {
        model.addAttribute("allRoles", roleService.findAllRoles());
        model.addAttribute("users", userService.index());
        model.addAttribute("currentUser", currentUser);
        return "admin";
    }

    @PostMapping("/users")
    public String createUser(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam int age,
            @RequestParam String password,
            @RequestParam(required = false) Long[] roles,
            Model model) {

        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setAge(age);
        user.setPassword(password); // Пароль должен шифроваться в сервисе или через @PrePersist

        Set<Role> userRoles = new HashSet<>();
        if (roles != null) {
            for (Long roleId : roles) {
                userRoles.add(roleService.findRoleById(roleId));
            }
        }
        user.setRoles(userRoles);

        userService.save(user);

        return "redirect:/admin?success";
    }

    // Обновление пользователя
    @PostMapping("/users/{id}/update")
    public String updateUser(
            @PathVariable Long id,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam int age,
            @RequestParam(required = false) Long[] roles) {

        User user = userService.show(id.intValue());
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setAge(age);

        Set<Role> userRoles = new HashSet<>();
        if (roles != null) {
            for (Long roleId : roles) {
                userRoles.add(roleService.findRoleById(roleId));
            }
        }
        user.setRoles(userRoles);

        userService.update(id.intValue(), user);

        return "redirect:/admin?updated";
    }

    // Удаление пользователя
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userService.delete(id.intValue());
        return "redirect:/admin?deleted";
    }
}