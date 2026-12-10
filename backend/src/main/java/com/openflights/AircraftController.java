package com.openflights;

import java.sql.SQLException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class AircraftController {

    private final AircraftRepository repository;

    public AircraftController(AircraftRepository repository) {
        this.repository = repository;
    }

    // READ
    @GetMapping("/aircraft")
    public String aircraft(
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
            "aircraftList",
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

        return "aircraft";
    }

    // Show create form
    @GetMapping("/aircraft/new")
    public String newAircraft(Model model) {

        model.addAttribute("aircraft", new Aircraft(
            null, "", "", "", "", null, "", ""
        ));

        model.addAttribute("editing", false);

        return "aircraft-form";
    }

    // CREATE
    @PostMapping("/aircraft/add")
    public String addAircraft(
        @ModelAttribute("aircraft") Aircraft aircraft,
        BindingResult binding,
        Model model,
        RedirectAttributes redirect
    ) {

        try {

            if (binding.hasErrors()) {
                throw new IllegalArgumentException(
                    "Please check the entered values.");
            }

            validate(aircraft);

            repository.insert(aircraft);

            redirect.addFlashAttribute(
                "message", "Aircraft added successfully!");

            redirect.addAttribute(
                "search", aircraft.aircraftName());

            return "redirect:/aircraft";

        } catch (SQLException | IllegalArgumentException e) {

            model.addAttribute("error", errorMessage(e));
            model.addAttribute("editing", false);

            return "aircraft-form";
        }
    }

    // Show edit form
    @GetMapping("/aircraft/edit/{id}")
    public String editAircraft(
        @PathVariable int id,
        Model model
    ) throws SQLException {

        Aircraft aircraft = repository.findById(id);

        if (aircraft == null) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Aircraft not found");
        }

        model.addAttribute("aircraft", aircraft);
        model.addAttribute("editing", true);
        model.addAttribute("editId", id);

        return "aircraft-form";
    }

    // UPDATE
    @PostMapping("/aircraft/update/{id}")
    public String updateAircraft(
        @PathVariable int id,
        @ModelAttribute("aircraft") Aircraft aircraft,
        BindingResult binding,
        Model model,
        RedirectAttributes redirect
    ) {

        try {

            if (binding.hasErrors()) {
                throw new IllegalArgumentException(
                    "Please check the entered values.");
            }

            validate(aircraft);

            if (repository.findById(id) == null) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Aircraft not found");
            }

            repository.update(id, aircraft);

            redirect.addFlashAttribute(
                "message", "Aircraft updated successfully!");

            redirect.addAttribute(
                "search", aircraft.aircraftName());

            return "redirect:/aircraft";

        } catch (SQLException | IllegalArgumentException e) {

            model.addAttribute("error", errorMessage(e));
            model.addAttribute("editing", true);
            model.addAttribute("editId", id);

            return "aircraft-form";
        }
    }

    // DELETE
    @PostMapping("/aircraft/delete/{id}")
    public String deleteAircraft(
        @PathVariable int id,
        RedirectAttributes redirect
    ) {

        try {

            if (repository.delete(id) > 0) {

                redirect.addFlashAttribute(
                    "message", "Aircraft deleted successfully!");

            } else {

                redirect.addFlashAttribute(
                    "error",
                    "Aircraft not found or linked to flight routes.");
            }

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                "error", errorMessage(e));
        }

        return "redirect:/aircraft";
    }

    // VALIDATION
    private void validate(Aircraft aircraft) {

        if (aircraft.aircraftName() == null
                || aircraft.aircraftName().isBlank()) {

            throw new IllegalArgumentException(
                "Aircraft name is required.");
        }

        if (aircraft.passengerCapacity() != null
                && aircraft.passengerCapacity() <= 0) {

            throw new IllegalArgumentException(
                "Passenger capacity must be positive.");
        }

        checkLength(aircraft.aircraftName(), 255);
        checkLength(aircraft.iataCode(), 10);
        checkLength(aircraft.icaoCode(), 10);
        checkLength(aircraft.manufacturer(), 150);
        checkLength(aircraft.aircraftCategory(), 100);
    }

    private void checkLength(String value, int max) {

        if (value != null && value.length() > max) {

            throw new IllegalArgumentException(
                "A field exceeds its maximum length.");
        }
    }

    private String errorMessage(Exception e) {

        if (e instanceof SQLException) {
            return "Database operation failed.";
        }

        return e.getMessage();
    }
}