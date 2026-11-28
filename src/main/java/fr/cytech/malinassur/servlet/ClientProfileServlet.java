package fr.cytech.malinassur.servlet;

import java.io.IOException;

import fr.cytech.malinassur.exception.BusinessException;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.service.ClientProfileService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

//@WebServlet("/client/profile")
public class ClientProfileServlet extends HttpServlet {

    private final ClientProfileService profileService =
            new ClientProfileService();

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        AppUser user = getAuthenticatedClient(req, resp);
        if (user == null) return;

        HttpSession session = req.getSession(false);

        Object success = session.getAttribute("profileSuccess");

        if (success != null) {
            req.setAttribute("success", success);
            session.removeAttribute("profileSuccess");
        }

        req.getRequestDispatcher(
                "/WEB-INF/views/client/profile.jsp"
        ).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        AppUser user = getAuthenticatedClient(req, resp);
        if (user == null) return;

        String firstName = req.getParameter("firstName");
        String lastName = req.getParameter("lastName");
        String email = req.getParameter("email");

        try {
            AppUser updatedUser = profileService.updateProfile(
                    user.getId(),
                    firstName,
                    lastName,
                    email
            );

            HttpSession session = req.getSession(false);

            session.setAttribute("user", updatedUser);

            session.setAttribute(
                    "profileSuccess",
                    "Votre profil a été modifié avec succès."
            );

            resp.sendRedirect(
                    req.getContextPath() + "/client/profile"
            );

        } catch (BusinessException e) {

            req.setAttribute("error", e.getMessage());

            req.getRequestDispatcher(
                    "/WEB-INF/views/client/profile.jsp"
            ).forward(req, resp);
        }
    }

    private AppUser getAuthenticatedClient(
            HttpServletRequest req,
            HttpServletResponse resp) throws IOException {

        HttpSession session = req.getSession(false);

        AppUser user = null;

        if (session != null) {
            Object u = session.getAttribute("user");

            if (u instanceof AppUser) {
                user = (AppUser) u;
            }
        }

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }

        if (!user.isActive() || (user.getRole() != UserRole.CLIENT && user.getRole() != UserRole.AGENT)) {
            resp.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Accès non autorisé."
            );
            return null;
        }

        Object sessionUserId = session.getAttribute("userId");
        if (sessionUserId instanceof Long id && !id.equals(user.getId())) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }

        return user;
    }
}