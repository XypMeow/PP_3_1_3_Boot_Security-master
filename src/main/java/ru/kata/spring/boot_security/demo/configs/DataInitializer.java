package ru.kata.spring.boot_security.demo.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.models.Role;
import ru.kata.spring.boot_security.demo.models.User;
import ru.kata.spring.boot_security.demo.repositories.UserRepository;
import ru.kata.spring.boot_security.demo.services.UserService;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        Role roleUser = getOrCreateRole("ROLE_USER");
        Role roleAdmin = getOrCreateRole("ROLE_ADMIN");

        // Исправленные вызовы — 6 аргументов
        createUserIfNotExists("User", "Userov", "user@mail.ru", 25, "user", Set.of(roleUser));
        createUserIfNotExists("Admin", "Adminov", "admin@mail.ru", 30, "admin", Set.of(roleAdmin, roleUser));
    }

    private Role getOrCreateRole(String roleName) {
        Role role = userService.findRoleByName(roleName);
        if (role == null) {
            role = new Role(roleName);
            userService.saveRole(role);
        }
        return role;
    }

    private void createUserIfNotExists(String firstName, String lastName, String email, int age, String password, Set<Role> roles) {
        if (!userRepository.existsByEmail(email)) {
            User user = new User();
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email);
            user.setAge(age);
            user.setPassword(passwordEncoder.encode(password));
            user.setRoles(roles);
            userService.save(user);
            System.out.println("✅ Создан пользователь: " + email);
        } else {
            System.out.println("🟨 Пользователь уже существует: " + email);
        }
    }
}