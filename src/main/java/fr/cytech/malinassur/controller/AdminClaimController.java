
package fr.cytech.malinassur.controller;

import java.util.List;

import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.Claim;
import fr.cytech.malinassur.model.ClaimStatus;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.service.ClaimService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class AdminClaimController {

    public AdminClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    private final ClaimService claimService;

    @GetMapping("/admin/claims")
    public String claims(HttpServletRequest req, Model model) {

        HttpSession session = req.getSession(false);

        if (session == null ||
            !(session.getAttribute("user") instanceof AppUser user)) {

            return "redirect:/login";
        }

        if (user.getRole() != UserRole.ADMIN || !user.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        String statusParam = req.getParameter("status");

        List<Claim> claims;

        if (statusParam != null && !statusParam.isBlank()) {

            try {
                ClaimStatus status = ClaimStatus.valueOf(statusParam);

                claims = claimService.findByStatus(status);

                model.addAttribute("selectedStatus", statusParam);

            } catch (IllegalArgumentException e) {

                model.addAttribute("error", "Statut invalide.");
                claims = claimService.findAll();
            }

        } else {
            claims = claimService.findAll();
        }

        model.addAttribute("claims", claims);
        model.addAttribute("statuses", ClaimStatus.values());

        return "admin/claims";
    }
}
