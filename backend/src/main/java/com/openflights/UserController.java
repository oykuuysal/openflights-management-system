package com.openflights;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.sql.SQLException;
import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.Arrays;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@Controller
public class UserController {

    private final UserRepository repository;

    private static final int PAGE_SIZE = 20;

    public UserController(UserRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/users")
    public String listUsers(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model
    ) throws SQLException {

        search = search.trim();

        int totalRecords = repository.count(search);

        int totalPages = Math.max(
                1,
                (int) Math.ceil(
                        (double) totalRecords / PAGE_SIZE
                )
        );

        page = Math.max(1, Math.min(page, totalPages));

        int offset = (page - 1) * PAGE_SIZE;

        model.addAttribute(
                "users",
                repository.findAll(search, PAGE_SIZE, offset)
        );

        model.addAttribute("search", search);
        model.addAttribute("totalRecords", totalRecords);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        return "users";
    }

    private void loadForm(
            Model model,
            User user,
            boolean editing
    ) throws SQLException {

        model.addAttribute("user", user);
        model.addAttribute("editing", editing);

        model.addAttribute(
                "countries",
                repository.findCountries()
        );
    }

    @GetMapping("/users/new")
    public String newUser(Model model)
            throws SQLException {

        User user = new User(
                null,
                "",
                "",
                "",
                "",
                "user",
                null,
                null,
                true
        );

        loadForm(model, user, false);

        return "user-form";
    }

    @GetMapping("/users/edit/{id}")
    public String editUser(
            @PathVariable("id") int id,
            Model model
    ) throws SQLException {

        User user = repository.findById(id);

        if (user == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        loadForm(model, user, true);

        return "user-form";
    }

    @PostMapping("/users/save")
    public String saveUser(
            @RequestParam(name = "firstName") String firstName,
            @RequestParam(name = "lastName") String lastName,
            @RequestParam(name = "username") String username,
            @RequestParam(name = "email") String email,
            @RequestParam(name = "password") String password,
            @RequestParam(name = "role", defaultValue = "user") String role,
            @RequestParam(name = "countryId", required = false) Integer countryId,
            @RequestParam(name = "isActive", defaultValue = "false") boolean isActive,
            Model model,
            RedirectAttributes redirect
    ) throws SQLException {

        User user = new User(
                null,
                firstName.trim(),
                lastName.trim(),
                username.trim(),
                email.trim(),
                role,
                countryId,
                null,
                isActive
        );

        String error = validate(user, password, true);

        if (error != null) {

            loadForm(model, user, false);
            model.addAttribute("error", error);

            return "user-form";
        }

        try {

            repository.insert(
                    user,
                    hashPassword(password)
            );

            redirect.addFlashAttribute(
                    "message",
                    "User added successfully!"
            );

            redirect.addAttribute(
                    "search",
                    user.username()
            );

        } catch (SQLException e) {

            loadForm(model, user, false);

            model.addAttribute(
                    "error",
                    databaseError(e)
            );

            return "user-form";
        }

        return "redirect:/users";
    }

    @PostMapping("/users/update/{id}")
    public String updateUser(
            @PathVariable("id") int id,
            @RequestParam(name = "firstName") String firstName,
            @RequestParam(name = "lastName") String lastName,
            @RequestParam(name = "username") String username,
            @RequestParam(name = "email") String email,
            @RequestParam(name = "password", defaultValue = "") String password,
            @RequestParam(name = "role", defaultValue = "user") String role,
            @RequestParam(name = "countryId", required = false) Integer countryId,
            @RequestParam(name = "isActive", defaultValue = "false") boolean isActive,
            Model model,
            RedirectAttributes redirect
    ) throws SQLException {

        if (repository.findById(id) == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        User user = new User(
                id,
                firstName.trim(),
                lastName.trim(),
                username.trim(),
                email.trim(),
                role,
                countryId,
                null,
                isActive
        );

        String error = validate(user, password, false);

        if (error != null) {

            loadForm(model, user, true);
            model.addAttribute("error", error);

            return "user-form";
        }

        try {

            String passwordHash = password.isEmpty()
                    ? null
                    : hashPassword(password);

            int updated = repository.update(
                    user,
                    passwordHash
            );

            if (updated == 0
                    && repository.findById(id) == null) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                );
            }

            redirect.addFlashAttribute(
                    "message",
                    "User updated successfully!"
            );

            redirect.addAttribute(
                    "search",
                    user.username()
            );

        } catch (SQLException e) {

            loadForm(model, user, true);

            model.addAttribute(
                    "error",
                    databaseError(e)
            );

            return "user-form";
        }

        return "redirect:/users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(
            @PathVariable("id") int id,
            RedirectAttributes redirect
    ) {

        try {

            int deleted = repository.delete(id);

            if (deleted > 0) {

                redirect.addFlashAttribute(
                        "message",
                        "User deleted successfully!"
                );

            } else {

                redirect.addFlashAttribute(
                        "error",
                        "User not found."
                );
            }

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                    "error",
                    "Could not delete user."
            );
        }

        return "redirect:/users";
    }

    private String validate(
            User user,
            String password,
            boolean creating
    ) {

        if (user.firstName().isBlank()
                || user.lastName().isBlank()
                || user.username().isBlank()
                || user.email().isBlank()) {

            return "Please fill all required fields.";
        }

        if (user.firstName().length() > 100
                || user.lastName().length() > 100
                || user.username().length() > 100
                || user.email().length() > 255) {

            return "One or more fields are too long.";
        }

        if (!user.email().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
        )) {

            return "Please enter a valid email address.";
        }

        if (!user.role().equals("admin")
                && !user.role().equals("user")) {

            return "Invalid user role.";
        }

        if (creating || !password.isEmpty()) {

            if (password.length() < 8
                    || password.length() > 128) {

                return "Password must contain 8 to 128 characters.";
            }
        }

        return null;
    }

    private String databaseError(SQLException e) {

        if (e.getErrorCode() == 1062) {

            return "Username or email already exists.";
        }

        if (e.getErrorCode() == 1452) {

            return "Selected country does not exist.";
        }

        return "Database operation failed.";
    }

    private String hashPassword(String password) {

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        int iterations = 600000;

        char[] chars = password.toCharArray();

        PBEKeySpec spec = new PBEKeySpec(
                chars,
                salt,
                iterations,
                256
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash =
                    factory.generateSecret(spec).getEncoded();

            return "pbkdf2_sha256$"
                    + iterations + "$"
                    + Base64.getEncoder().encodeToString(salt)
                    + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Password hashing failed.",
                    e
            );

        } finally {

            spec.clearPassword();
            Arrays.fill(chars, '\0');
        }
    }
}