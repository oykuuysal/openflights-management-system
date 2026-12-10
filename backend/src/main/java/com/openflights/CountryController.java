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
public class CountryController {

    private final CountryRepository repository;

    public CountryController(CountryRepository repository) {
        this.repository = repository;
    }

    // READ
    @GetMapping("/countries")
    public String countries(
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
            "countries",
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

        return "countries";
    }

    // Show create form
    @GetMapping("/countries/new")
    public String newCountry(Model model) {

        model.addAttribute("country", new Country(
            null, "", "", "", ""
        ));

        model.addAttribute("editing", false);

        return "country-form";
    }

    // CREATE
    @PostMapping("/countries/add")
    public String addCountry(
        @ModelAttribute("country") Country country,
        BindingResult binding,
        Model model,
        RedirectAttributes redirect
    ) {

        try {

            if (binding.hasErrors()) {
                throw new IllegalArgumentException(
                    "Please check the entered values.");
            }

            validate(country);

            repository.insert(country);

            redirect.addFlashAttribute(
                "message", "Country added successfully!");

            redirect.addAttribute(
                "search", country.countryName());

            return "redirect:/countries";

        } catch (SQLException | IllegalArgumentException e) {

            model.addAttribute("error", errorMessage(e));
            model.addAttribute("editing", false);

            return "country-form";
        }
    }

    // Show edit form
    @GetMapping("/countries/edit/{id}")
    public String editCountry(
        @PathVariable int id,
        Model model
    ) throws SQLException {

        Country country = repository.findById(id);

        if (country == null) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Country not found");
        }

        model.addAttribute("country", country);
        model.addAttribute("editing", true);
        model.addAttribute("editId", id);

        return "country-form";
    }

    // UPDATE
    @PostMapping("/countries/update/{id}")
    public String updateCountry(
        @PathVariable int id,
        @ModelAttribute("country") Country country,
        BindingResult binding,
        Model model,
        RedirectAttributes redirect
    ) {

        try {

            if (binding.hasErrors()) {
                throw new IllegalArgumentException(
                    "Please check the entered values.");
            }

            validate(country);

            if (repository.findById(id) == null) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Country not found");
            }

            repository.update(id, country);

            redirect.addFlashAttribute(
                "message", "Country updated successfully!");

            redirect.addAttribute(
                "search", country.countryName());

            return "redirect:/countries";

        } catch (SQLException | IllegalArgumentException e) {

            model.addAttribute("error", errorMessage(e));
            model.addAttribute("editing", true);
            model.addAttribute("editId", id);

            return "country-form";
        }
    }

    // DELETE
    @PostMapping("/countries/delete/{id}")
    public String deleteCountry(
        @PathVariable int id,
        RedirectAttributes redirect
    ) {

        try {

            if (repository.delete(id) > 0) {

                redirect.addFlashAttribute(
                    "message", "Country deleted successfully!");

            } else {

                redirect.addFlashAttribute(
                    "error", "Country not found.");
            }

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                "error", errorMessage(e));
        }

        return "redirect:/countries";
    }

    // VALIDATION
    private void validate(Country country) {

        if (country.countryName() == null
                || country.countryName().isBlank()) {

            throw new IllegalArgumentException(
                "Country name is required.");
        }

        checkLength(country.countryName(), 150);
        checkLength(country.isoCode(), 2);
        checkLength(country.dafifCode(), 10);

        if (country.isoCode() != null
                && !country.isoCode().isBlank()
                && !country.isoCode().matches("[A-Za-z]{2}")) {

            throw new IllegalArgumentException(
                "ISO code must contain two letters.");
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

            if (sqlError.getErrorCode() == 1451) {

                return "Cannot delete a country linked to airports or airlines.";
            }

            if (sqlError.getErrorCode() == 1062) {

                return "This country record already exists.";
            }

            return "Database operation failed.";
        }

        return e.getMessage();
    }
}