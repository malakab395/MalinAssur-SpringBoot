
package fr.cytech.malinassur.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import fr.cytech.malinassur.dao.ContractDao;
import fr.cytech.malinassur.exception.BusinessException;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.Claim;
import fr.cytech.malinassur.model.Contract;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.service.ClaimService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class ClientClaimController {

    public ClientClaimController(ClaimService claimService, ContractDao contractDao) {
        this.claimService = claimService;
        this.contractDao = contractDao;
    }

    private final ClaimService claimService;
    private final ContractDao contractDao;

    @GetMapping("/client/claims")
    public String claims(HttpServletRequest req, Model model) {

        Long clientId = resolveClientId(req);

        if (clientId == null) {
            return "redirect:/login";
        }

        String action = req.getParameter("action");
        String idParam = req.getParameter("id");

        try {

            if ("new".equals(action)) {

                List<Contract> contracts =
                        contractDao.findByClient(clientId);

                model.addAttribute("contracts", contracts);

                return "client/claim-form";
            }

            if (idParam != null && !idParam.isBlank()) {

                Long claimId = Long.parseLong(idParam);

                Claim claim = claimService.getWithDocuments(claimId);

                if (!claim.getContract().getClientId().equals(clientId)) {
                    throw new BusinessException(
                            "Accès refusé à ce sinistre.");
                }

                model.addAttribute("claim", claim);

                return "client/claim-details";
            }

            model.addAttribute("claims",
                    claimService.findByClient(clientId));

            return "client/claims";

        } catch (BusinessException | NumberFormatException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("claims",
                    claimService.findByClient(clientId));

            return "client/claims";
        }
    }

    @PostMapping("/client/claims")
    public String declareClaim(HttpServletRequest req, Model model) {

        Long clientId = resolveClientId(req);

        if (clientId == null) {
            return "redirect:/login";
        }

        try {

            Long contractId = Long.parseLong(
                    req.getParameter("contractId"));

            LocalDate incidentDate = LocalDate.parse(
                    req.getParameter("incidentDate"));

            String claimType = req.getParameter("claimType");
            String description = req.getParameter("description");

            BigDecimal estimatedAmount = new BigDecimal(
                    req.getParameter("estimatedAmount")
                       .replace(",", "."));

            Part filePart = req.getPart("document");

            Claim createdClaim = claimService.declareClaim(
                    clientId,
                    contractId,
                    incidentDate,
                    claimType,
                    description,
                    estimatedAmount
            );

            if (filePart != null && filePart.getSize() > 0) {

                String uploadDir = req.getServletContext()
                                      .getRealPath("/uploads");

                if (uploadDir == null) {
                    uploadDir = System.getProperty("user.dir")
                            + "/uploads";
                }

                claimService.attachDocument(
                        createdClaim.getId(),
                        filePart,
                        uploadDir
                );
            }

            req.getSession().setAttribute(
                    "success",
                    "Sinistre " + createdClaim.getClaimNumber()
                            + " déclaré avec succès."
            );

            return "redirect:/client/claims";

        } catch (Exception e) {

            model.addAttribute("error",
                    "Erreur lors de la déclaration : " + e.getMessage());

            model.addAttribute("contracts",
                    contractDao.findByClient(clientId));

            return "client/claim-form";
        }
    }

    private Long resolveClientId(HttpServletRequest req) {

        HttpSession session = req.getSession(false);

        if (session == null ||
            !(session.getAttribute("user") instanceof AppUser user)) {

            return null;
        }

        if ((user.getRole() != UserRole.CLIENT && user.getRole() != UserRole.AGENT) || !user.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return user.getId();
    }
}
