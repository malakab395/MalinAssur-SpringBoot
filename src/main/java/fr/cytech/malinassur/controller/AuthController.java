
package fr.cytech.malinassur.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.ui.Model;

import fr.cytech.malinassur.exception.BusinessException;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.service.AuthService;

@Controller
public class AuthController {

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    private final AuthService authService;

    // ==================== CONNEXION ====================

    @GetMapping("/login")
    public String login(HttpServletRequest req) {

        HttpSession session = req.getSession(false);

        if (session != null &&
            session.getAttribute("user") instanceof AppUser user) {

            return redirectByRole(user);
        }

        return "common/login";
    }

    @PostMapping("/login")
    public String authenticate(HttpServletRequest req, Model model) {

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        try {
            AppUser user = authService.authenticate(email, password);

            HttpSession oldSession = req.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = req.getSession(true);

            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("userRole", user.getRole().name());

            return redirectByRole(user);

        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "common/login";
        }
    }

    // ==================== DECONNEXION ====================

    @GetMapping("/logout")
    public String logout(HttpServletRequest req) {

        HttpSession session = req.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return "redirect:/login";
    }

    // ==================== INSCRIPTION ====================

    @GetMapping("/register")
    public String register() {
        return "common/register";
    }

    @PostMapping("/register")
    public String registerClient(HttpServletRequest req, Model model) {

        String firstName = req.getParameter("firstName");
        String lastName = req.getParameter("lastName");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        try {
            authService.registerClient(
                firstName, lastName, email, password, confirmPassword
            );

            model.addAttribute("success",
                "Votre compte a bien été créé. Vous pouvez maintenant vous connecter.");

            return "common/login";

        } catch (BusinessException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("firstName", firstName);
            model.addAttribute("lastName", lastName);
            model.addAttribute("email", email);

            return "common/register";
        }
    }

    // ==================== REDIRECTION ====================

    private String redirectByRole(AppUser user) {

        if (user.getRole() == UserRole.ADMIN) {
            return "redirect:/admin/users";
        }

        if (user.getRole() == UserRole.AGENT) {
            return "redirect:/agent/claims";
        }

        return "redirect:/client/dashboard";
    }
}
