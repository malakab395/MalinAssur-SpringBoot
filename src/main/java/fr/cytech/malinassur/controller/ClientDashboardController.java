package fr.cytech.malinassur.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.Claim;
import fr.cytech.malinassur.model.ClaimStatus;
import fr.cytech.malinassur.model.Contract;
import fr.cytech.malinassur.model.ContractStatus;
import fr.cytech.malinassur.model.Payment;
import fr.cytech.malinassur.model.PaymentStatus;
import fr.cytech.malinassur.service.ClaimService;
import fr.cytech.malinassur.service.ContractService;
import fr.cytech.malinassur.service.PaymentService;
import jakarta.servlet.ServletException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import fr.cytech.malinassur.model.UserRole;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Contrôleur du tableau de bord client (/client/dashboard).
 * Récupère en lecture seule les contrats, sinistres et paiements du seul client connecté.
 */
@Controller
public class ClientDashboardController {
    public ClientDashboardController(
            ContractService contractService,
            ClaimService claimService,
            PaymentService paymentService) {

        this.contractService = contractService;
        this.claimService = claimService;
        this.paymentService = paymentService;
    }


    
    private static final int MAX_RECENT_ITEMS = 4;
    private static final DateTimeFormatter DATE_FR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ContractService contractService;
    private final ClaimService claimService;
    private final PaymentService paymentService;

    @GetMapping("/client/dashboard")
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        AppUser user = getAuthenticatedUser(req, resp);
        if (user == null) {
            return;
        }

        Long clientId = user.getId();
        LocalDate today = LocalDate.now();

        List<Contract> contracts = contractService.findByClient(clientId);
        List<Claim> claims = claimService.findByClient(clientId);
        List<Payment> payments = paymentService.findByClient(clientId);

        long activeContractsCount = contracts.stream()
                .filter(c -> resolveEffectiveStatus(c, today) == ContractStatus.ACTIF)
                .count();

        long pendingClaimsCount = claims.stream()
                .filter(c -> c.getStatus() != ClaimStatus.REFUSE && c.getStatus() != ClaimStatus.INDEMNISE)
                .count();

        Payment nextPayment = findNextPendingPayment(payments);
        String nextPaymentDateLabel = (nextPayment != null && nextPayment.getDueDate() != null)
                ? nextPayment.getDueDate().format(DATE_FR)
                : "Aucune";
        BigDecimal nextPaymentAmount = (nextPayment != null) ? nextPayment.getAmount() : null;

        List<ContractSummary> recentContracts = buildRecentContracts(contracts, today);
        List<ActivityItem> recentActivities = buildRecentActivities(contracts, claims, payments, today);

        req.setAttribute("activeContractsCount", activeContractsCount);
        req.setAttribute("pendingClaimsCount", pendingClaimsCount);
        req.setAttribute("nextPaymentDateLabel", nextPaymentDateLabel);
        req.setAttribute("nextPaymentAmount", nextPaymentAmount);
        req.setAttribute("recentContracts", recentContracts);
        req.setAttribute("recentActivities", recentActivities);

        req.getRequestDispatcher("/WEB-INF/views/client/dashboard.jsp").forward(req, resp);
    }

    private AppUser getAuthenticatedUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") instanceof AppUser user && user.getId() != null && user.isActive() && (user.getRole() == UserRole.CLIENT || user.getRole() == UserRole.AGENT)) {
            Object sessionUserId = session.getAttribute("userId");
            if (sessionUserId instanceof Long id && !id.equals(user.getId())) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return null;
            }
            return user;
        }
        resp.sendRedirect(req.getContextPath() + "/login");
        return null;
    }

    private ContractStatus resolveEffectiveStatus(Contract contract, LocalDate today) {
        ContractStatus status = contract.getStatus();
        if (status == ContractStatus.ACTIF && contract.getEndDate() != null && contract.getEndDate().isBefore(today)) {
            return ContractStatus.EXPIRE;
        }
        return status;
    }

    private Payment findNextPendingPayment(List<Payment> payments) {
        return payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.EN_ATTENTE && p.getDueDate() != null)
                .min(Comparator.comparing(Payment::getDueDate))
                .orElse(null);
    }

    private List<ContractSummary> buildRecentContracts(List<Contract> contracts, LocalDate today) {
        int limit = Math.min(contracts.size(), MAX_RECENT_ITEMS);
        List<ContractSummary> list = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            Contract c = contracts.get(i);
            ContractStatus effectiveStatus = resolveEffectiveStatus(c, today);
            String typeName = (c.getInsuranceType() != null) ? c.getInsuranceType().getName() : "Contrat";
            String endDateStr = (c.getEndDate() != null) ? c.getEndDate().format(DATE_FR) : "—";
            list.add(new ContractSummary(
                    c.getId(),
                    c.getContractNumber(),
                    typeName,
                    effectiveStatus.name(),
                    formatContractStatusLabel(effectiveStatus),
                    endDateStr,
                    c.getPremiumAmount()
            ));
        }
        return list;
    }

    private List<ActivityItem> buildRecentActivities(
            List<Contract> contracts,
            List<Claim> claims,
            List<Payment> payments,
            LocalDate today) {

        List<ActivityItem> items = new ArrayList<>();

        for (Contract c : contracts) {
            LocalDateTime sortDate = (c.getCreatedAt() != null)
                    ? c.getCreatedAt().toLocalDateTime()
                    : (c.getStartDate() != null ? c.getStartDate().atStartOfDay() : LocalDateTime.MIN);
            ContractStatus effectiveStatus = resolveEffectiveStatus(c, today);
            String typeName = (c.getInsuranceType() != null) ? c.getInsuranceType().getName() : "Assurance";
            items.add(new ActivityItem(
                    "Contrat " + c.getContractNumber(),
                    typeName + " · " + formatContractStatusLabel(effectiveStatus),
                    sortDate.toLocalDate().format(DATE_FR),
                    "/client/contracts/details?id=" + c.getId(),
                    sortDate
            ));
        }

        for (Claim cl : claims) {
            LocalDateTime sortDate = (cl.getDeclarationDate() != null)
                    ? cl.getDeclarationDate()
                    : (cl.getIncidentDate() != null ? cl.getIncidentDate().atStartOfDay() : LocalDateTime.MIN);
            items.add(new ActivityItem(
                    "Sinistre " + cl.getClaimNumber(),
                    cl.getClaimType() + " · " + formatClaimStatusLabel(cl.getStatus()),
                    sortDate.toLocalDate().format(DATE_FR),
                    "/client/claims?id=" + cl.getId(),
                    sortDate
            ));
        }

        for (Payment p : payments) {
            LocalDateTime sortDate = (p.getPaymentDate() != null)
                    ? p.getPaymentDate()
                    : (p.getCreatedAt() != null ? p.getCreatedAt() : LocalDateTime.MIN);
            String title = (p.getStatus() == PaymentStatus.EFFECTUE)
                    ? "Paiement " + p.getTransactionReference()
                    : "Échéance " + p.getTransactionReference();
            String dateLabel = (p.getStatus() == PaymentStatus.EN_ATTENTE && p.getDueDate() != null)
                    ? "Éch. " + p.getDueDate().format(DATE_FR)
                    : sortDate.toLocalDate().format(DATE_FR);
            items.add(new ActivityItem(
                    title,
                    p.getAmount() + " € · " + formatPaymentStatusLabel(p.getStatus()),
                    dateLabel,
                    "/client/payments",
                    sortDate
            ));
        }

        items.sort(Comparator.comparing(ActivityItem::getSortDate).reversed());
        if (items.size() > MAX_RECENT_ITEMS) {
            return items.subList(0, MAX_RECENT_ITEMS);
        }
        return items;
    }

    private String formatContractStatusLabel(ContractStatus status) {
        return switch (status) {
            case EN_ATTENTE -> "En attente";
            case ACTIF -> "Actif";
            case SUSPENDU -> "Suspendu";
            case EXPIRE -> "Expiré";
            case RESILIE -> "Résilié";
        };
    }

    private String formatClaimStatusLabel(ClaimStatus status) {
        return switch (status) {
            case DECLARE -> "Déclaré";
            case EN_ANALYSE -> "En analyse";
            case ACCEPTE -> "Accepté";
            case REFUSE -> "Refusé";
            case INDEMNISE -> "Indemnisé";
        };
    }

    private String formatPaymentStatusLabel(PaymentStatus status) {
        return switch (status) {
            case EN_ATTENTE -> "En attente";
            case EFFECTUE -> "Effectué";
            case ECHOUE -> "Échoué";
        };
    }

    public static class ContractSummary {
        private final Long id;
        private final String contractNumber;
        private final String typeName;
        private final String statusCode;
        private final String statusLabel;
        private final String endDate;
        private final BigDecimal premiumAmount;

        public ContractSummary(Long id, String contractNumber, String typeName,
                               String statusCode, String statusLabel, String endDate, BigDecimal premiumAmount) {
            this.id = id;
            this.contractNumber = contractNumber;
            this.typeName = typeName;
            this.statusCode = statusCode;
            this.statusLabel = statusLabel;
            this.endDate = endDate;
            this.premiumAmount = premiumAmount;
        }

        public Long getId() { return id; }
        public String getContractNumber() { return contractNumber; }
        public String getTypeName() { return typeName; }
        public String getStatusCode() { return statusCode; }
        public String getStatusLabel() { return statusLabel; }
        public String getEndDate() { return endDate; }
        public BigDecimal getPremiumAmount() { return premiumAmount; }
    }

    public static class ActivityItem {
        private final String title;
        private final String detail;
        private final String dateLabel;
        private final String targetPath;
        private final LocalDateTime sortDate;

        public ActivityItem(String title, String detail, String dateLabel, String targetPath, LocalDateTime sortDate) {
            this.title = title;
            this.detail = detail;
            this.dateLabel = dateLabel;
            this.targetPath = targetPath;
            this.sortDate = sortDate;
        }

        public String getTitle() { return title; }
        public String getDetail() { return detail; }
        public String getDateLabel() { return dateLabel; }
        public String getTargetPath() { return targetPath; }
        public LocalDateTime getSortDate() { return sortDate; }
    }
}
