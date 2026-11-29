
package fr.cytech.malinassur.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import fr.cytech.malinassur.exception.BusinessException;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.service.ClientProfileService;

@Controller
public class ClientProfileController {

    public ClientProfileController(ClientProfileService profileService) {
        this.profileService = profileService;
    }

    private final ClientProfileService profileService;

    @GetMapping("/client/profile")
    public String profile(HttpServletRequest req, Model model) {

        AppUser user = getAuthenticatedClient(req);

        if (user == null) {
            return "redirect:/login";
        }

        HttpSession session = req.getSession(false);

        Object success = session.getAttribute("profileSuccess");

        if (success != null) {
            model.addAttribute("success", success);
            session.removeAttribute("profileSuccess");
        }

        return "client/profile";
    }

    @PostMapping("/client/profile")
    public String updateProfile(HttpServletRequest req, Model model) {

        AppUser user = getAuthenticatedClient(req);

        if (user == null) {
            return "redirect:/login";
        }

        String firstName = req.getParameter("firstName");
        String lastName = req.getParameter("lastName");
        String email = req.getParameter("email");

        try {
            AppUser updatedUser = profileService.updateProfile(
                    user.getId(),
                    firstName,
                    lastName,
                    email
            );

            HttpSession session = req.getSession(false);

            session.setAttribute("user", updatedUser);
            session.setAttribute(
                    "profileSuccess",
                    "Votre profil a été modifié avec succès."
            );

            return "redirect:/client/profile";

        } catch (BusinessException e) {

            model.addAttribute("error", e.getMessage());

            return "client/profile";
        }
    }

    private AppUser getAuthenticatedClient(HttpServletRequest req) {

        HttpSession session = req.getSession(false);

        if (session == null ||
            !(session.getAttribute("user") instanceof AppUser user)) {

            return null;
        }

        if ((user.getRole() != UserRole.CLIENT && user.getRole() != UserRole.AGENT) || !user.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Accès réservé aux clients."
            );
        }

        return user;
    }
}
