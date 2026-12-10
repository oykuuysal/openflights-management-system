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
public class AirlineController {

    private final AirlineRepository repository;
    private final AirportRepository airportRepository;

    public AirlineController(
            AirlineRepository repository,
            AirportRepository airportRepository) {

        this.repository = repository;
        this.airportRepository = airportRepository;
    }


    // READ
    @GetMapping("/airlines")
    public String airlines(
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

        model.addAttribute("airlines",
            repository.findAll(
                search,
                pageSize,
                (page - 1) * pageSize
            ));

        model.addAttribute("search", search);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalRecords", totalRecords);

        return "airlines";
    }


    // Show create form
    @GetMapping("/airlines/new")
    public String newAirline(Model model)
            throws SQLException {

        model.addAttribute("airline", new Airline(
            null, "", "", "", "",
            "", null, null, "Y"
        ));

        return showForm(model, false);
    }


    // CREATE
    @PostMapping("/airlines/add")
    public String addAirline(
        @ModelAttribute("airline") Airline airline,
        BindingResult binding,
        Model model,
        RedirectAttributes redirect
    ) throws SQLException {

        try {

            if (binding.hasErrors()) {
                throw new IllegalArgumentException(
                    "Please check the entered values.");
            }

            validate(airline);

            if (airline.airlineId() <= 0) {
                throw new IllegalArgumentException(
                    "New airline ID must be positive.");
            }

            repository.insert(airline);

            redirect.addFlashAttribute(
                "message", "Airline added successfully!");

            redirect.addAttribute(
                "search", airline.airlineName());

            return "redirect:/airlines";

        } catch (SQLException | IllegalArgumentException e) {

            model.addAttribute("error", errorMessage(e));

            return showForm(model, false);
        }
    }


    // Show edit form
    @GetMapping("/airlines/edit/{id}")
    public String editAirline(
        @PathVariable int id,
        Model model
    ) throws SQLException {

        Airline airline = repository.findById(id);

        if (airline == null) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Airline not found");
        }

        model.addAttribute("airline", airline);
        model.addAttribute("editId", id);

        return showForm(model, true);
    }


    // UPDATE
    @PostMapping("/airlines/update/{id}")
    public String updateAirline(
        @PathVariable int id,
        @ModelAttribute("airline") Airline airline,
        BindingResult binding,
        Model model,
        RedirectAttributes redirect
    ) throws SQLException {

        try {

            if (binding.hasErrors()) {
                throw new IllegalArgumentException(
                    "Please check the entered values.");
            }

            validate(airline);

            if (airline.airlineId() != id) {

                throw new IllegalArgumentException(
                    "Airline ID cannot be changed.");
            }

            if (repository.findById(id) == null) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Airline not found");
            }

            repository.update(airline);

            redirect.addFlashAttribute(
                "message", "Airline updated successfully!");

            redirect.addAttribute(
                "search", airline.airlineName());

            return "redirect:/airlines";

        } catch (SQLException | IllegalArgumentException e) {

            model.addAttribute("error", errorMessage(e));
            model.addAttribute("editId", id);

            return showForm(model, true);
        }
    }


    // DELETE
    @PostMapping("/airlines/delete/{id}")
    public String deleteAirline(
        @PathVariable int id,
        RedirectAttributes redirect
    ) {

        try {

            if (repository.delete(id) > 0) {

                redirect.addFlashAttribute(
                    "message", "Airline deleted successfully!");

            } else {

                redirect.addFlashAttribute(
                    "error", "Airline not found.");
            }

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                "error", errorMessage(e));
        }

        return "redirect:/airlines";
    }


    private String showForm(Model model, boolean editing)
            throws SQLException {

        model.addAttribute("editing", editing);

        model.addAttribute("countries",
            airportRepository.findCountries());

        return "airline-form";
    }


    // Input validation
    private void validate(Airline airline) {

        if (airline.airlineId() == null) {
            throw new IllegalArgumentException(
                "Airline ID is required.");
        }

        if (airline.airlineName() == null
                || airline.airlineName().isBlank()) {

            throw new IllegalArgumentException(
                "Airline name is required.");
        }

        checkLength(airline.airlineName(), 255);
        checkLength(airline.alias(), 255);
        checkLength(airline.iataCode(), 10);
        checkLength(airline.icaoCode(), 10);
        checkLength(airline.callsign(), 150);

        String active = airline.active();

        if (active != null && !active.isBlank()
                && !active.equals("Y")
                && !active.equals("N")) {

            throw new IllegalArgumentException(
                "Invalid active status.");
        }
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
                return "This airline ID already exists.";
            }

            if (sqlError.getErrorCode() == 1451) {
                return "Cannot delete an airline linked to flight routes.";
            }

            if (sqlError.getErrorCode() == 1452) {
                return "The selected country does not exist.";
            }

            return "Database operation failed.";
        }

        return e.getMessage();
    }
}