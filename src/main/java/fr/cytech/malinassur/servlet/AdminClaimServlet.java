package fr.cytech.malinassur.servlet;

import java.io.IOException;
import java.util.List;

import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.Claim;
import fr.cytech.malinassur.model.ClaimStatus;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.service.ClaimService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

//@WebServlet("/admin/claims")
public class AdminClaimServlet extends HttpServlet {

    private final ClaimService claimService = new ClaimService();

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        if (session == null ||
                !(session.getAttribute("user") instanceof AppUser user)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (user.getRole() != UserRole.ADMIN || !user.isActive()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String statusParam = req.getParameter("status");

        List<Claim> claims;

        if (statusParam != null && !statusParam.isBlank()) {
            try {
                ClaimStatus status = ClaimStatus.valueOf(statusParam);

                claims = claimService.findByStatus(status);
                req.setAttribute("selectedStatus", statusParam);

            } catch (IllegalArgumentException e) {
                req.setAttribute("error", "Statut invalide.");
                claims = claimService.findAll();
            }
        } else {
            claims = claimService.findAll();
        }

        req.setAttribute("claims", claims);
        req.setAttribute("statuses", ClaimStatus.values());

        req.getRequestDispatcher(
                "/WEB-INF/views/admin/claims.jsp"
        ).forward(req, resp);
    }
}