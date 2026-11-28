package fr.cytech.malinassur.servlet;

import java.io.IOException;

import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.service.StatisticsService;
import fr.cytech.malinassur.service.StatisticsService.DashboardStats;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Contrôleur des tableaux de bord statistiques Administrateur et Agent.
 * Alimente les vues existantes à partir des calculs de StatisticsService.
 */
//@WebServlet({"/admin/dashboard", "/agent/dashboard"})
public class DashboardStatsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String ADMIN_VIEW = "/WEB-INF/views/admin/dashboard.jsp";
    private static final String AGENT_VIEW = "/WEB-INF/views/agent/dashboard.jsp";

    private final StatisticsService statisticsService = new StatisticsService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("user") instanceof AppUser user) || !user.isActive()) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String path = req.getServletPath();
        boolean isAdminRoute = "/admin/dashboard".equals(path);

        if (isAdminRoute && user.getRole() != UserRole.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux administrateurs.");
            return;
        }
        if (!isAdminRoute && user.getRole() != UserRole.AGENT && user.getRole() != UserRole.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux agents et administrateurs.");
            return;
        }

        DashboardStats stats = statisticsService.getDashboardStats();

        if (isAdminRoute) {
            populateAdminAttributes(req, stats);
            req.getRequestDispatcher(ADMIN_VIEW).forward(req, resp);
        } else {
            populateAgentAttributes(req, stats);
            req.getRequestDispatcher(AGENT_VIEW).forward(req, resp);
        }
    }

    private void populateAdminAttributes(HttpServletRequest req, DashboardStats stats) {
        // Clients
        req.setAttribute("clientsCount", stats.getTotalClients());
        req.setAttribute("newClientsCount", stats.getNewClientsThisMonth());
        req.setAttribute("clientsByType", stats.getClientsByInsuranceType());

        // Contrats & sinistres
        req.setAttribute("activeContractsCount", stats.getActiveContracts());
        req.setAttribute("expiredContractsCount", stats.getExpiredContracts());
        req.setAttribute("terminatedContractsCount", stats.getTerminatedContracts());
        req.setAttribute("claimsCount", stats.getTotalClaims());
        req.setAttribute("contractsByType", stats.getContractsByTypeMap());
        req.setAttribute("monthlyContracts", stats.getMonthlyContractsEvolution());

        // Finances (réservées à l'administrateur)
        req.setAttribute("collectedRevenue", stats.getCollectedRevenue());
        req.setAttribute("totalPremiums", stats.getActiveContractsPremiumTotal());
        req.setAttribute("totalIndemnities", stats.getIndemnitiesPaidTotal());
        req.setAttribute("technicalBalance", stats.getNetBalance());
        req.setAttribute("monthlyRevenue", stats.getMonthlyRevenueEvolution());
    }

    private void populateAgentAttributes(HttpServletRequest req, DashboardStats stats) {
        // Indicateurs opérationnels
        req.setAttribute("clientsCount", stats.getTotalClients());
        req.setAttribute("activeContractsCount", stats.getActiveContracts());
        req.setAttribute("pendingClaimsCount", stats.getPendingClaims());
        req.setAttribute("pendingPaymentsCount", stats.getPendingPayments());

        // Statistiques clients et contrats (sans données financières globales)
        req.setAttribute("newClientsCount", stats.getNewClientsThisMonth());
        req.setAttribute("expiredContractsCount", stats.getExpiredContracts());
        req.setAttribute("terminatedContractsCount", stats.getTerminatedContracts());
        req.setAttribute("clientsByType", stats.getClientsByInsuranceType());
        req.setAttribute("monthlyContracts", stats.getMonthlyContractsEvolution());
    }
}
