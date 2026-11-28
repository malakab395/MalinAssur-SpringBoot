package fr.cytech.malinassur.servlet;

import java.io.IOException;
import java.util.List;

import fr.cytech.malinassur.dao.AppUserDao;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

//@WebServlet("/agent/clients")
public class AgentClientServlet extends HttpServlet {

    private final AppUserDao userDao = new AppUserDao();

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

        if (user.getRole() != UserRole.AGENT || !user.isActive()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String keyword = req.getParameter("q");

        List<AppUser> clients;

        if (keyword == null || keyword.isBlank()) {
            clients = userDao.findByRoleOrderByCreatedAtDesc(
                    UserRole.CLIENT);
        } else {
            keyword = keyword.trim();
            clients = userDao.searchUsers(keyword, UserRole.CLIENT);
        }

        req.setAttribute("clients", clients);
        req.setAttribute("keyword", keyword);

        req.getRequestDispatcher(
                "/WEB-INF/views/agent/clients.jsp"
        ).forward(req, resp);
    }
}