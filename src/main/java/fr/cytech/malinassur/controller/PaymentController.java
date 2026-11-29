
package fr.cytech.malinassur.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

import fr.cytech.malinassur.dao.ContractDao;
import fr.cytech.malinassur.exception.BusinessException;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.Payment;
import fr.cytech.malinassur.model.PaymentMethod;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.service.PaymentService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class PaymentController {

    public PaymentController(PaymentService paymentService, ContractDao contractDao) {
        this.paymentService = paymentService;
        this.contractDao = contractDao;
    }

    private final PaymentService paymentService;
    private final ContractDao contractDao;

    // ==================== CLIENT ====================

    @GetMapping("/client/payments")
    public String clientPayments(HttpServletRequest req, Model model) {

        AppUser user = getUser(req, UserRole.CLIENT);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("payments",
                paymentService.findByClient(user.getId()));

        model.addAttribute("paymentMethods", PaymentMethod.values());

        return "client/payments";
    }

    @PostMapping("/client/payments")
    public String payInstallment(HttpServletRequest req) {

        AppUser user = getUser(req, UserRole.CLIENT);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            Long paymentId = Long.parseLong(
                    req.getParameter("paymentId"));

            PaymentMethod method = PaymentMethod.valueOf(
                    req.getParameter("paymentMethod"));

            Payment paid = paymentService.payInstallment(
                    paymentId, user.getId(), method);

            req.getSession().setAttribute("success",
                    "Paiement " + paid.getTransactionReference()
                            + " validé.");

        } catch (BusinessException | IllegalArgumentException e) {

            req.getSession().setAttribute("error", e.getMessage());
        }

        return "redirect:/client/payments";
    }

    // ==================== AGENT ====================

    @GetMapping("/agent/payments")
    public String agentPayments(HttpServletRequest req, Model model) {

        if (getUser(req, UserRole.AGENT) == null) {
            return "redirect:/login";
        }

        model.addAttribute("payments", paymentService.findAll());
        model.addAttribute("contracts", contractDao.findAll());
        model.addAttribute("paymentMethods", PaymentMethod.values());

        return "agent/payments";
    }

    @PostMapping("/agent/payments")
    public String managePayments(HttpServletRequest req) {

        if (getUser(req, UserRole.AGENT) == null) {
            return "redirect:/login";
        }

        String action = req.getParameter("action");

        try {

            switch (action) {

                case "createSchedule" -> {

                    Long contractId = Long.parseLong(
                            req.getParameter("contractId"));

                    BigDecimal amount = new BigDecimal(
                            req.getParameter("amount").replace(",", "."));

                    LocalDate dueDate = LocalDate.parse(
                            req.getParameter("dueDate"));

                    paymentService.createSchedule(
                            contractId, amount, dueDate);

                    req.getSession().setAttribute("success",
                            "Échéance de paiement générée.");
                }

                case "recordDirect" -> {

                    Long contractId = Long.parseLong(
                            req.getParameter("contractId"));

                    BigDecimal amount = new BigDecimal(
                            req.getParameter("amount").replace(",", "."));

                    PaymentMethod method = PaymentMethod.valueOf(
                            req.getParameter("paymentMethod"));

                    paymentService.recordDirectPayment(
                            contractId, amount, method);

                    req.getSession().setAttribute("success",
                            "Règlement direct enregistré.");
                }

                case "validate" -> {

                    Long paymentId = Long.parseLong(
                            req.getParameter("paymentId"));

                    PaymentMethod method = PaymentMethod.valueOf(
                            req.getParameter("paymentMethod"));

                    paymentService.payInstallment(
                            paymentId, null, method);

                    req.getSession().setAttribute("success",
                            "Paiement validé manuellement.");
                }

                case "fail" -> {

                    Long paymentId = Long.parseLong(
                            req.getParameter("paymentId"));

                    paymentService.markAsFailed(paymentId);

                    req.getSession().setAttribute("success",
                            "Paiement marqué en échec.");
                }

                default -> throw new BusinessException(
                        "Action de paiement invalide.");
            }

        } catch (Exception e) {

            req.getSession().setAttribute("error", e.getMessage());
        }

        return "redirect:/agent/payments";
    }

    // ==================== SECURITE ====================

    private AppUser getUser(HttpServletRequest req, UserRole role) {

        HttpSession session = req.getSession(false);

        if (session == null ||
            !(session.getAttribute("user") instanceof AppUser user)) {

            return null;
        }

        if ((user.getRole() != role && !(role == UserRole.CLIENT && user.getRole() == UserRole.AGENT)) || !user.isActive() || user.getId() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return user;
    }
}
