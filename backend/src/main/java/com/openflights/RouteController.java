package com.openflights;

import java.sql.SQLException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class RouteController {

    private final RouteRepository repository;

    public RouteController(RouteRepository repository) {
        this.repository = repository;
    }

    // READ
    @GetMapping("/routes")
    public String routes(
        @RequestParam(defaultValue = "") String search,
        @RequestParam(defaultValue = "1") int page,
        Model model
    ) throws SQLException {

        int pageSize = 20;

        long totalRecords = repository.countAll(search);

        int totalPages = Math.max(
            1,
            (int) Math.ceil((double) totalRecords / pageSize)
        );

        page = Math.max(1, Math.min(page, totalPages));

        model.addAttribute(
            "routes",
            repository.findAll(
                search,
                pageSize,
                (page - 1) * pageSize
            )
        );

        model.addAttribute("search", search);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalRecords", totalRecords);

        return "routes";
    }

    // Dropdown options
    private void loadOptions(Model model)
            throws SQLException {

        model.addAttribute(
            "airlines", repository.findAirlines());

        model.addAttribute(
            "airports", repository.findAirports());
    }

    // ADD FORM
    @GetMapping("/routes/new")
    public String newRoute(Model model)
            throws SQLException {

        loadOptions(model);
        model.addAttribute("editing", false);

        return "route-form";
    }

    // VALIDATION
    private void validateRoute(
            int sourceAirportId,
            int destinationAirportId,
            String codeshare,
            int stops) {

        if (sourceAirportId == destinationAirportId) {
            throw new IllegalArgumentException(
                "Departure and arrival airports must be different.");
        }

        if (stops < 0) {
            throw new IllegalArgumentException(
                "Stops cannot be negative.");
        }

        if (!codeshare.equals("Y") && !codeshare.equals("N")) {
            throw new IllegalArgumentException(
                "Invalid codeshare value.");
        }
    }

    // CREATE
    @PostMapping("/routes/add")
    public String addRoute(
        @RequestParam int airlineId,
        @RequestParam int sourceAirportId,
        @RequestParam int destinationAirportId,
        @RequestParam(defaultValue = "N") String codeshare,
        @RequestParam(defaultValue = "0") int stops,
        Model model,
        RedirectAttributes redirect
    ) throws SQLException {

        try {

            validateRoute(
                sourceAirportId,
                destinationAirportId,
                codeshare,
                stops
            );

            int routeId = repository.insert(
                airlineId,
                sourceAirportId,
                destinationAirportId,
                codeshare,
                stops
            );

            redirect.addFlashAttribute(
                "message",
                "Route added successfully! ID: " + routeId
            );

            long count = repository.countAll("");

            redirect.addAttribute(
                "page", Math.max(1, (count + 19) / 20)
            );

            return "redirect:/routes";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

        } catch (SQLException e) {

            model.addAttribute(
                "error",
                "Could not add route. Please check your selections."
            );
        }

        loadOptions(model);

        model.addAttribute("editing", false);
        model.addAttribute("selectedAirline", airlineId);
        model.addAttribute("selectedSource", sourceAirportId);
        model.addAttribute("selectedDestination", destinationAirportId);
        model.addAttribute("selectedCodeshare", codeshare);
        model.addAttribute("selectedStops", stops);

        return "route-form";
    }

    // EDIT FORM
    @GetMapping("/routes/edit/{id}")
    public String editRoute(
        @PathVariable int id,
        Model model
    ) throws SQLException {

        Route route = repository.findById(id);

        if (route == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Route not found"
            );
        }

        loadOptions(model);

        model.addAttribute("editing", true);
        model.addAttribute("editId", id);
        model.addAttribute("selectedAirline", route.airlineId());
        model.addAttribute("selectedSource", route.sourceAirportId());
        model.addAttribute("selectedDestination", route.destinationAirportId());
        model.addAttribute("selectedCodeshare", route.codeshare());
        model.addAttribute("selectedStops", route.stops());

        return "route-form";
    }

    // UPDATE
    @PostMapping("/routes/update/{id}")
    public String updateRoute(
        @PathVariable int id,
        @RequestParam int airlineId,
        @RequestParam int sourceAirportId,
        @RequestParam int destinationAirportId,
        @RequestParam(defaultValue = "N") String codeshare,
        @RequestParam(defaultValue = "0") int stops,
        Model model,
        RedirectAttributes redirect
    ) throws SQLException {

        try {

            validateRoute(
                sourceAirportId,
                destinationAirportId,
                codeshare,
                stops
            );

            int affected = repository.update(
                id,
                airlineId,
                sourceAirportId,
                destinationAirportId,
                codeshare,
                stops
            );

            if (affected == 0) {
                throw new IllegalArgumentException(
                    "Route could not be updated.");
            }

            redirect.addFlashAttribute(
                "message",
                "Route updated successfully!"
            );

            Route updated = repository.findById(id);

            if (updated != null) {
                redirect.addAttribute(
                    "search",
                    updated.destinationAirportCode()
                );
            }

            return "redirect:/routes";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

        } catch (SQLException e) {

            model.addAttribute(
                "error",
                "Could not update route."
            );
        }

        loadOptions(model);

        model.addAttribute("editing", true);
        model.addAttribute("editId", id);
        model.addAttribute("selectedAirline", airlineId);
        model.addAttribute("selectedSource", sourceAirportId);
        model.addAttribute("selectedDestination", destinationAirportId);
        model.addAttribute("selectedCodeshare", codeshare);
        model.addAttribute("selectedStops", stops);

        return "route-form";
    }

    // DELETE
    @PostMapping("/routes/delete/{id}")
    public String deleteRoute(
        @PathVariable int id,
        RedirectAttributes redirect
    ) {

        try {

            if (repository.delete(id) > 0) {

                redirect.addFlashAttribute(
                    "message",
                    "Route deleted successfully!"
                );

            } else {

                redirect.addFlashAttribute(
                    "error",
                    "Route not found."
                );
            }

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                "error",
                "Could not delete route."
            );
        }

        return "redirect:/routes";
    }
}