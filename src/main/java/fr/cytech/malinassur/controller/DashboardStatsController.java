
package fr.cytech.malinassur.controller;

import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.service.StatisticsService;
import fr.cytech.malinassur.service.StatisticsService.DashboardStats;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class DashboardStatsController {

    public DashboardStatsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    private final StatisticsService statisticsService;

    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpServletRequest req, Model model) {

        AppUser user = getUser(req);

        if (user == null) {
            return "redirect:/login";
        }

        if (user.getRole() != UserRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        DashboardStats stats = statisticsService.getDashboardStats();

        populateCommonAttributes(model, stats);

        model.addAttribute("claimsCount", stats.getTotalClaims());
        model.addAttribute("contractsByType", stats.getContractsByTypeMap());

        model.addAttribute("collectedRevenue", stats.getCollectedRevenue());
        model.addAttribute("totalPremiums", stats.getActiveContractsPremiumTotal());
        model.addAttribute("totalIndemnities", stats.getIndemnitiesPaidTotal());
        model.addAttribute("technicalBalance", stats.getNetBalance());
        model.addAttribute("monthlyRevenue", stats.getMonthlyRevenueEvolution());

        return "admin/dashboard";
    }

    @GetMapping("/agent/dashboard")
    public String agentDashboard(HttpServletRequest req, Model model) {

        AppUser user = getUser(req);

        if (user == null) {
            return "redirect:/login";
        }

        if (user.getRole() != UserRole.AGENT &&
            user.getRole() != UserRole.ADMIN) {

            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        DashboardStats stats = statisticsService.getDashboardStats();

        populateCommonAttributes(model, stats);

        model.addAttribute("pendingClaimsCount", stats.getPendingClaims());
        model.addAttribute("pendingPaymentsCount", stats.getPendingPayments());

        return "agent/dashboard";
    }

    private void populateCommonAttributes(Model model, DashboardStats stats) {

        model.addAttribute("clientsCount", stats.getTotalClients());
        model.addAttribute("newClientsCount", stats.getNewClientsThisMonth());
        model.addAttribute("clientsByType", stats.getClientsByInsuranceType());

        model.addAttribute("activeContractsCount", stats.getActiveContracts());
        model.addAttribute("expiredContractsCount", stats.getExpiredContracts());
        model.addAttribute("terminatedContractsCount", stats.getTerminatedContracts());
        model.addAttribute("monthlyContracts", stats.getMonthlyContractsEvolution());
    }

    private AppUser getUser(HttpServletRequest req) {

        HttpSession session = req.getSession(false);

        if (session != null &&
            session.getAttribute("user") instanceof AppUser user &&
            user.isActive()) {

            return user;
        }

        return null;
    }
}
