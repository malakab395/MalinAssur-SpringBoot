
package fr.cytech.malinassur.controller;

import java.math.BigDecimal;
import java.util.List;

import fr.cytech.malinassur.exception.BusinessException;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class AgentClaimController {

    public AgentClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    private final ClaimService claimService;

    @GetMapping("/agent/claims")
    public String claims(HttpServletRequest req, Model model) {

        if (getAgent(req) == null) {
            return "redirect:/login";
        }

        String idParam = req.getParameter("id");
        String statusParam = req.getParameter("status");

        try {

            if (idParam != null && !idParam.isBlank()) {

                Long claimId = Long.parseLong(idParam);
                Claim claim = claimService.getWithDocuments(claimId);

                model.addAttribute("claim", claim);

                return "agent/claim-details";
            }

            List<Claim> claims;

            if (statusParam != null && !statusParam.isBlank()) {

                claims = claimService.findByStatus(
                        ClaimStatus.valueOf(statusParam));

                model.addAttribute("selectedStatus", statusParam);

            } else {
                claims = claimService.findAll();
            }

            model.addAttribute("claims", claims);
            model.addAttribute("statuses", ClaimStatus.values());

            return "agent/claims";

        } catch (BusinessException | IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("claims", claimService.findAll());
            model.addAttribute("statuses", ClaimStatus.values());

            return "agent/claims";
        }
    }

    @PostMapping("/agent/claims")
    public String updateClaim(HttpServletRequest req) {

        AppUser agent = getAgent(req);

        if (agent == null) {
            return "redirect:/login";
        }

        Long agentId = agent.getId();

        String claimIdStr = req.getParameter("claimId");
        String action = req.getParameter("action");

        try {

            Long claimId = Long.parseLong(claimIdStr);
            String comment = req.getParameter("agentComment");

            switch (action) {

                case "review" -> {
                    claimService.takeUnderReview(claimId, agentId);

                    req.getSession().setAttribute("success",
                            "Dossier pris en charge (EN_ANALYSE).");
                }

                case "accept" -> {

                    BigDecimal indemnity = new BigDecimal(
                            req.getParameter("indemnityAmount")
                               .replace(",", "."));

                    claimService.acceptClaim(
                            claimId, agentId, indemnity, comment);

                    req.getSession().setAttribute("success",
                            "Sinistre accepté et montant d'indemnisation validé.");
                }

                case "reject" -> {

                    claimService.rejectClaim(claimId, agentId, comment);

                    req.getSession().setAttribute("success",
                            "Sinistre refusé.");
                }

                case "indemnify" -> {

                    claimService.markAsIndemnified(claimId, agentId);

                    req.getSession().setAttribute("success",
                            "Indemnisation versée (dossier clôturé).");
                }

                default -> throw new BusinessException("Action inconnue.");
            }

            return "redirect:/agent/claims?id=" + claimId;

        } catch (Exception e) {

            req.getSession().setAttribute("error", e.getMessage());

            return "redirect:/agent/claims" +
                    (claimIdStr != null && claimIdStr.matches("\\d+")
                            ? "?id=" + claimIdStr : "");
        }
    }

    private AppUser getAgent(HttpServletRequest req) {

        HttpSession session = req.getSession(false);

        if (session == null ||
            !(session.getAttribute("user") instanceof AppUser user)) {

            return null;
        }

        if (user.getRole() != UserRole.AGENT || !user.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return user;
    }
}
