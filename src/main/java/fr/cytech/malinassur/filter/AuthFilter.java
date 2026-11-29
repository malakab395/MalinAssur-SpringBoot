package fr.cytech.malinassur.filter;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;

@WebFilter({"/client/*", "/agent/*", "/admin/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        AppUser user = (session != null
                && session.getAttribute("user") instanceof AppUser u)
                ? u : null;

        if (user == null || !user.isActive()) {
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String path = req.getServletPath();
        UserRole role = user.getRole();

        boolean forbidden =
                (path.startsWith("/client/") && (role != UserRole.CLIENT && role != UserRole.AGENT))
                || (path.startsWith("/agent/") && role != UserRole.AGENT)
                || (path.startsWith("/admin/") && role != UserRole.ADMIN)
                || (path.equals("/client") && (role != UserRole.CLIENT && role != UserRole.AGENT))
                || (path.equals("/agent") && role != UserRole.AGENT)
                || (path.equals("/admin") && role != UserRole.ADMIN);

        if (forbidden) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }
}