
package fr.cytech.malinassur.controller;

import fr.cytech.malinassur.exception.BusinessException;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.service.UserAdminService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class AdminUserController {

    public AdminUserController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    private final UserAdminService userAdminService;

    @GetMapping("/admin/users")
    public String users(HttpServletRequest req, Model model) {

        AppUser admin = getAuthenticatedAdmin(req);

        if (admin == null) {
            return "redirect:/login";
        }

        String action = req.getParameter("action");

        try {

            model.addAttribute("roles", UserRole.values());

            if ("new".equals(action)) {

                model.addAttribute("defaultRole",
                        req.getParameter("role") != null
                        ? req.getParameter("role") : "CLIENT");

                return "admin/user-form";
            }

            if ("edit".equals(action)) {

                Long id = parseLong(req.getParameter("id"));

                model.addAttribute("targetUser",
                        userAdminService.getById(id));

                return "admin/user-form";
            }

            String keyword = req.getParameter("q");
            String roleFilter = req.getParameter("role");

            model.addAttribute("users",
                    userAdminService.listUsers(keyword, roleFilter));

            model.addAttribute("keyword", keyword);
            model.addAttribute("roleFilter", roleFilter);

            return "admin/users";

        } catch (BusinessException e) {

            req.getSession().setAttribute("flashError", e.getMessage());

            return "redirect:/admin/users";
        }
    }

    @PostMapping("/admin/users")
    public String manageUsers(HttpServletRequest req, Model model) {

        AppUser admin = getAuthenticatedAdmin(req);

        if (admin == null) {
            return "redirect:/login";
        }

        String action = req.getParameter("action");

        try {

            if ("create".equals(action)) {

                userAdminService.createUser(
                        req.getParameter("firstName"),
                        req.getParameter("lastName"),
                        req.getParameter("email"),
                        req.getParameter("password"),
                        req.getParameter("role"),
                        req.getParameter("active") != null);

                req.getSession().setAttribute("flashSuccess",
                        "Utilisateur créé avec succès.");

            } else if ("update".equals(action)) {

                userAdminService.updateUser(
                        parseLong(req.getParameter("id")),
                        req.getParameter("firstName"),
                        req.getParameter("lastName"),
                        req.getParameter("email"),
                        req.getParameter("password"),
                        req.getParameter("role"),
                        req.getParameter("active") != null,
                        admin.getId());

                req.getSession().setAttribute("flashSuccess",
                        "Utilisateur mis à jour avec succès.");

            } else if ("toggleStatus".equals(action)) {

                userAdminService.toggleActiveStatus(
                        parseLong(req.getParameter("id")),
                        admin.getId());

                req.getSession().setAttribute("flashSuccess",
                        "Statut du compte mis à jour.");

            } else if ("delete".equals(action)) {

                userAdminService.deleteUser(
                        parseLong(req.getParameter("id")),
                        admin.getId());

                req.getSession().setAttribute("flashSuccess",
                        "Utilisateur supprimé.");
            }

            return "redirect:/admin/users";

        } catch (BusinessException e) {

            if ("create".equals(action) || "update".equals(action)) {

                model.addAttribute("error", e.getMessage());
                model.addAttribute("roles", UserRole.values());

                if ("update".equals(action)) {

                    Long id = parseLong(req.getParameter("id"));

                    if (id != null) {

                        try {
                            model.addAttribute("targetUser",
                                    userAdminService.getById(id));
                        } catch (BusinessException ex) {
                            req.getSession().setAttribute(
                                    "flashError", ex.getMessage());

                            return "redirect:/admin/users";
                        }
                    }
                } else {
                    model.addAttribute("defaultRole",
                            req.getParameter("role"));
                }

                return "admin/user-form";
            }

            req.getSession().setAttribute("flashError", e.getMessage());

            return "redirect:/admin/users";
        }
    }

    private AppUser getAuthenticatedAdmin(HttpServletRequest req) {

        HttpSession session = req.getSession(false);

        if (session == null) {
            return null;
        }

        Object obj = session.getAttribute("user");

        if (obj == null) {
            obj = session.getAttribute("currentUser");
        }

        if (!(obj instanceof AppUser user)) {
            return null;
        }

        if (user.getRole() != UserRole.ADMIN || !user.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return user;
    }

    private Long parseLong(String val) {

        if (val == null || val.isBlank()) {
            return null;
        }

        try {
            return Long.parseLong(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
