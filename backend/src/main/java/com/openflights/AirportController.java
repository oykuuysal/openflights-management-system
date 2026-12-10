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
public class AirportController {

    private final AirportRepository repository;

    public AirportController(AirportRepository repository) {
        this.repository = repository;
    }


    // READ: List airports
    @GetMapping("/airports")
    public String airports(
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

        int offset = (page - 1) * pageSize;

        model.addAttribute("airports",
            repository.findAll(search, pageSize, offset));

        model.addAttribute("search", search);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalRecords", totalRecords);

        return "airports";
    }


    // Show create form
    @GetMapping("/airports/new")
    public String newAirport(Model model)
            throws SQLException {

        AirportForm airport = new AirportForm(
            null, "", "", null, "", "",
            null, null, null, null,
            "", "", "airport", "Manual entry"
        );

        model.addAttribute("airport", airport);
        model.addAttribute("editing", false);
        model.addAttribute("countries",
            repository.findCountries());

        return "airport-form";
    }


    // CREATE
    @PostMapping("/airports/add")
    public String addAirport(
        @ModelAttribute("airport") AirportForm airport,
        BindingResult binding,
        Model model,
        RedirectAttributes redirect
    ) throws SQLException {

        try {

            if (binding.hasErrors()) {
                throw new IllegalArgumentException(
                    "Please check the numeric fields.");
            }

            validate(airport);

            repository.insert(airport);

            redirect.addFlashAttribute(
                "message", "Airport added successfully!");

            return "redirect:/airports?search="
                + java.net.URLEncoder.encode(
                    airport.airportName(),
                    java.nio.charset.StandardCharsets.UTF_8);

        } catch (SQLException | IllegalArgumentException e) {

            model.addAttribute("error",
                errorMessage(e));

            model.addAttribute("editing", false);

            model.addAttribute("countries",
                repository.findCountries());

            return "airport-form";
        }
    }


    // Show edit form
    @GetMapping("/airports/edit/{id}")
    public String editAirport(
        @PathVariable int id,
        Model model
    ) throws SQLException {

        AirportForm airport = repository.findById(id);

        if (airport == null) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Airport not found");
        }

        model.addAttribute("airport", airport);
        model.addAttribute("editing", true);

        model.addAttribute("countries",
            repository.findCountries());

        return "airport-form";
    }


    // UPDATE
    @PostMapping("/airports/update/{id}")
    public String updateAirport(
        @PathVariable int id,
        @ModelAttribute("airport") AirportForm airport,
        BindingResult binding,
        Model model,
        RedirectAttributes redirect
    ) throws SQLException {

        try {

            if (binding.hasErrors()) {
                throw new IllegalArgumentException(
                    "Please check the numeric fields.");
            }

            if (airport.airportId() == null
                    || airport.airportId() != id) {

                throw new IllegalArgumentException(
                    "Airport ID cannot be changed.");
            }

            validate(airport);

            if (repository.findById(id) == null) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Airport not found");
            }

            repository.update(airport);

            redirect.addFlashAttribute(
                "message", "Airport updated successfully!");

            return "redirect:/airports?search="
                + java.net.URLEncoder.encode(
                    airport.airportName(),
                    java.nio.charset.StandardCharsets.UTF_8);

        } catch (SQLException | IllegalArgumentException e) {

            model.addAttribute("error",
                errorMessage(e));

            model.addAttribute("editing", true);
            model.addAttribute("editId", id);

            model.addAttribute("countries",
                repository.findCountries());

            return "airport-form";
        }
    }


    // DELETE
    @PostMapping("/airports/delete/{id}")
    public String deleteAirport(
        @PathVariable int id,
        RedirectAttributes redirect
    ) throws SQLException {

        try {

            int deleted = repository.delete(id);

            if (deleted > 0) {

                redirect.addFlashAttribute(
                    "message", "Airport deleted successfully!");

            } else {

                redirect.addFlashAttribute(
                    "error", "Airport not found.");
            }

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                "error", errorMessage(e));
        }

        return "redirect:/airports";
    }


    // Input validation
    private void validate(AirportForm airport) {

        if (airport.airportId() == null
                || airport.airportId() <= 0) {

            throw new IllegalArgumentException(
                "Airport ID must be positive.");
        }

        if (airport.airportName() == null
                || airport.airportName().isBlank()) {

            throw new IllegalArgumentException(
                "Airport name is required.");
        }

        if (airport.latitude() != null
                && (!Double.isFinite(airport.latitude())
                || airport.latitude() < -90
                || airport.latitude() > 90)) {

            throw new IllegalArgumentException(
                "Latitude must be between -90 and 90.");
        }

        if (airport.longitude() != null
                && (!Double.isFinite(airport.longitude())
                || airport.longitude() < -180
                || airport.longitude() > 180)) {

            throw new IllegalArgumentException(
                "Longitude must be between -180 and 180.");
        }

        checkLength(airport.airportName(), 255);
        checkLength(airport.city(), 150);
        checkLength(airport.iataCode(), 3);
        checkLength(airport.icaoCode(), 4);
        checkLength(airport.dst(), 1);
        checkLength(airport.timezoneName(), 100);
        checkLength(airport.airportType(), 50);
        checkLength(airport.source(), 100);
    }


    private void checkLength(String value, int max) {

        if (value != null && value.length() > max) {

            throw new IllegalArgumentException(
                "A field exceeds its maximum length.");
        }
    }


    private String errorMessage(Exception e) {

        if (e instanceof SQLException sqlError) {

            if (sqlError.getErrorCode() == 1062) {
                return "This airport ID already exists.";
            }

            if (sqlError.getErrorCode() == 1451) {
                return "Cannot delete an airport linked to flight routes.";
            }

            if (sqlError.getErrorCode() == 1452) {
                return "The selected country does not exist.";
            }

            return "Database operation failed. Check the entered values.";
        }

        return e.getMessage();
    }
}