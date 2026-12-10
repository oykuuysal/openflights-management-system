package com.openflights;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/favorites")
public class FavoriteRouteController {

    private final FavoriteRouteRepository repository;

    public FavoriteRouteController(
            FavoriteRouteRepository repository
    ) {
        this.repository = repository;
    }

    private boolean isAdmin(Authentication authentication) {

        return authentication != null
                && authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN")
                );
    }

    private int currentUserId(Authentication authentication)
            throws SQLException {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Login required."
            );
        }

        Integer userId = repository.findUserIdByUsername(
            authentication.getName()
        );

        if (userId == null) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Active user not found."
            );
        }

        return userId;
    }

    private int resolveUserId(
            Integer requestedUserId,
            Authentication authentication
    ) throws SQLException {

        int loggedInUserId = currentUserId(authentication);

        if (isAdmin(authentication)) {

            if (requestedUserId == null
                    || requestedUserId <= 0) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a valid user."
                );
            }

            return requestedUserId;
        }

        return loggedInUserId;
    }

    private FavoriteRoute authorizedFavorite(
            int id,
            Authentication authentication
    ) throws SQLException {

        int userId = currentUserId(authentication);

        FavoriteRoute favorite;

        if (isAdmin(authentication)) {

            favorite = repository.findById(id);

        } else {

            favorite = repository.findByIdAndUserId(
                id,
                userId
            );
        }

        if (favorite == null) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Favorite route not found."
            );
        }

        return favorite;
    }

    private void loadForm(
            Model model,
            FavoriteRoute favorite,
            boolean editing,
            Authentication authentication
    ) throws SQLException {

        boolean admin = isAdmin(authentication);

        int userId = currentUserId(authentication);

        model.addAttribute("isAdmin", admin);
        model.addAttribute("currentUserId", userId);

        model.addAttribute(
            "currentUsername",
            authentication.getName()
        );

        if (admin) {

            model.addAttribute(
                "users",
                repository.findUsers()
            );

        } else {

            model.addAttribute(
                "users",
                List.of(
                    new FavoriteRouteRepository.UserOption(
                        userId,
                        authentication.getName()
                    )
                )
            );
        }

        model.addAttribute("favorite", favorite);
        model.addAttribute("editing", editing);
    }

    @GetMapping
    public String listFavorites(
        @RequestParam(
            name = "search",
            defaultValue = ""
        ) String search,
        Authentication authentication,
        Model model
    ) throws SQLException {

        search = search.trim();

        boolean admin = isAdmin(authentication);

        int userId = currentUserId(authentication);

        List<FavoriteRoute> favorites;

        if (admin) {

            favorites = repository.findAll(search);

        } else {

            favorites = repository.findByUserId(
                userId,
                search
            );
        }

        model.addAttribute("favorites", favorites);
        model.addAttribute("search", search);

        model.addAttribute(
            "totalRecords",
            favorites.size()
        );

        model.addAttribute("isAdmin", admin);

        return "favorites";
    }

    @GetMapping("/new")
    public String newFavorite(
        Authentication authentication,
        Model model
    ) throws SQLException {

        int userId = currentUserId(authentication);

        FavoriteRoute favorite = new FavoriteRoute(
            null,
            userId,
            authentication.getName(),
            null,
            null,
            null,
            null,
            "",
            "",
            3,
            "",
            null
        );

        loadForm(
            model,
            favorite,
            false,
            authentication
        );

        return "favorite-form";
    }

    @PostMapping("/add")
    public String addFavorite(
        @RequestParam(
            name = "userId",
            required = false
        ) Integer userId,

        @RequestParam("routeId") int routeId,

        @RequestParam(
            name = "favoriteName",
            defaultValue = ""
        ) String favoriteName,

        @RequestParam(
            name = "notes",
            defaultValue = ""
        ) String notes,

        @RequestParam(
            name = "priority",
            defaultValue = "3"
        ) int priority,

        @RequestParam(
            name = "travelPurpose",
            defaultValue = ""
        ) String travelPurpose,

        @RequestParam(
            name = "plannedTravelDate",
            required = false
        )
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate plannedTravelDate,

        Authentication authentication,
        RedirectAttributes redirect

    ) throws SQLException {

        int ownerId = resolveUserId(
            userId,
            authentication
        );

        String error = validate(
            routeId,
            favoriteName,
            priority,
            travelPurpose
        );

        if (error != null) {

            redirect.addFlashAttribute("error", error);

            return "redirect:/favorites/new";
        }

        try {

            repository.insert(
                ownerId,
                routeId,
                favoriteName.trim(),
                notes.trim(),
                priority,
                travelPurpose.trim(),
                plannedTravelDate
            );

            redirect.addFlashAttribute(
                "message",
                "Favorite route added successfully!"
            );

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                "error",
                databaseError(e)
            );

            return "redirect:/favorites/new";
        }

        return "redirect:/favorites";
    }

    @GetMapping("/edit/{id}")
    public String editFavorite(
        @PathVariable("id") int id,
        Authentication authentication,
        Model model
    ) throws SQLException {

        FavoriteRoute favorite = authorizedFavorite(
            id,
            authentication
        );

        loadForm(
            model,
            favorite,
            true,
            authentication
        );

        return "favorite-form";
    }

    @PostMapping("/update/{id}")
    public String updateFavorite(
        @PathVariable("id") int id,

        @RequestParam(
            name = "userId",
            required = false
        ) Integer userId,

        @RequestParam("routeId") int routeId,

        @RequestParam(
            name = "favoriteName",
            defaultValue = ""
        ) String favoriteName,

        @RequestParam(
            name = "notes",
            defaultValue = ""
        ) String notes,

        @RequestParam(
            name = "priority",
            defaultValue = "3"
        ) int priority,

        @RequestParam(
            name = "travelPurpose",
            defaultValue = ""
        ) String travelPurpose,

        @RequestParam(
            name = "plannedTravelDate",
            required = false
        )
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate plannedTravelDate,

        Authentication authentication,
        RedirectAttributes redirect

    ) throws SQLException {

        authorizedFavorite(id, authentication);

        int ownerId = resolveUserId(
            userId,
            authentication
        );

        String error = validate(
            routeId,
            favoriteName,
            priority,
            travelPurpose
        );

        if (error != null) {

            redirect.addFlashAttribute("error", error);

            return "redirect:/favorites/edit/" + id;
        }

        try {

            int updated;

            if (isAdmin(authentication)) {

                updated = repository.update(
                    id,
                    ownerId,
                    routeId,
                    favoriteName.trim(),
                    notes.trim(),
                    priority,
                    travelPurpose.trim(),
                    plannedTravelDate
                );

            } else {

                updated = repository.updateOwned(
                    id,
                    ownerId,
                    routeId,
                    favoriteName.trim(),
                    notes.trim(),
                    priority,
                    travelPurpose.trim(),
                    plannedTravelDate
                );
            }

            if (updated == 0) {

                redirect.addFlashAttribute(
                    "error",
                    "Favorite route not found or unchanged."
                );

            } else {

                redirect.addFlashAttribute(
                    "message",
                    "Favorite route updated successfully!"
                );
            }

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                "error",
                databaseError(e)
            );

            return "redirect:/favorites/edit/" + id;
        }

        return "redirect:/favorites";
    }

    @PostMapping("/delete/{id}")
    public String deleteFavorite(
        @PathVariable("id") int id,
        Authentication authentication,
        RedirectAttributes redirect

    ) throws SQLException {

        authorizedFavorite(id, authentication);

        int userId = currentUserId(authentication);

        try {

            int deleted;

            if (isAdmin(authentication)) {

                deleted = repository.delete(id);

            } else {

                deleted = repository.deleteOwned(
                    id,
                    userId
                );
            }

            if (deleted == 0) {

                redirect.addFlashAttribute(
                    "error",
                    "Favorite route not found."
                );

            } else {

                redirect.addFlashAttribute(
                    "message",
                    "Favorite route deleted successfully!"
                );
            }

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                "error",
                "Could not delete favorite route."
            );
        }

        return "redirect:/favorites";
    }

    private String validate(
        int routeId,
        String favoriteName,
        int priority,
        String travelPurpose
    ) {

        if (routeId <= 0) {

            return "Please enter a valid route ID.";
        }

        if (priority < 1 || priority > 5) {

            return "Priority must be between 1 and 5.";
        }

        if (favoriteName.trim().length() > 150) {

            return "Favorite name cannot exceed 150 characters.";
        }

        if (travelPurpose.trim().length() > 100) {

            return "Travel purpose cannot exceed 100 characters.";
        }

        return null;
    }

    private String databaseError(SQLException e) {

        if (e.getErrorCode() == 1062) {

            return "This route is already in the user's favorites.";
        }

        if (e.getErrorCode() == 1452) {

            return "Please enter a valid user and route ID.";
        }

        if (e.getErrorCode() == 3819) {

            return "Priority must be between 1 and 5.";
        }

        return "Database operation failed. Please check the entered values.";
    }
}