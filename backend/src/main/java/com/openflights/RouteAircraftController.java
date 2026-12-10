package com.openflights;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class RouteAircraftController {

    private final RouteAircraftRepository repository;
    private final RouteRepository routeRepository;

    public RouteAircraftController(
        RouteAircraftRepository repository,
        RouteRepository routeRepository
    ) {

        this.repository = repository;
        this.routeRepository = routeRepository;
    }

    // Display assigned aircraft

    @GetMapping("/routes/{routeId}/aircraft")
    public String showAircraft(
        @PathVariable int routeId,
        Model model
    ) throws SQLException {

        Route route = routeRepository.findById(routeId);

        if (route == null) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Route not found"
            );
        }

        model.addAttribute("route", route);

        model.addAttribute(
            "assignedAircraft",
            repository.findAssigned(routeId)
        );

        model.addAttribute(
            "availableAircraft",
            repository.findAvailable(routeId)
        );

        return "route-aircraft";
    }

    // Assign aircraft

    @PostMapping("/routes/{routeId}/aircraft/add")
    public String assignAircraft(
        @PathVariable int routeId,
        @RequestParam int aircraftId,
        RedirectAttributes redirect
    ) {

        try {

            repository.assign(routeId, aircraftId);

            redirect.addFlashAttribute(
                "message",
                "Aircraft assigned successfully!"
            );

        } catch (SQLIntegrityConstraintViolationException e) {

            redirect.addFlashAttribute(
                "error",
                "Aircraft is already assigned or the selected record does not exist."
            );

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                "error",
                "Could not assign aircraft."
            );
        }

        return "redirect:/routes/" + routeId + "/aircraft";
    }

    // Remove aircraft association

    @PostMapping("/routes/{routeId}/aircraft/remove")
    public String removeAircraft(
        @PathVariable int routeId,
        @RequestParam int aircraftId,
        RedirectAttributes redirect
    ) {

        try {

            int affected = repository.remove(
                routeId,
                aircraftId
            );

            if (affected > 0) {

                redirect.addFlashAttribute(
                    "message",
                    "Aircraft association removed successfully!"
                );

            } else {

                redirect.addFlashAttribute(
                    "error",
                    "Aircraft association not found."
                );
            }

        } catch (SQLException e) {

            redirect.addFlashAttribute(
                "error",
                "Could not remove aircraft association."
            );
        }

        return "redirect:/routes/" + routeId + "/aircraft";
    }
}