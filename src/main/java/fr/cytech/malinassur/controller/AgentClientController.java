
package fr.cytech.malinassur.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import fr.cytech.malinassur.dao.AppUserDao;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;

@Controller
public class AgentClientController {

    public AgentClientController(AppUserDao userDao) {
        this.userDao = userDao;
    }

    private final AppUserDao userDao;

    @GetMapping("/agent/clients")
    public String clients(HttpServletRequest req, Model model) {

        HttpSession session = req.getSession(false);

        if (session == null ||
            !(session.getAttribute("user") instanceof AppUser user)) {

            return "redirect:/login";
        }

        if (user.getRole() != UserRole.AGENT || !user.isActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        String keyword = req.getParameter("q");

        List<AppUser> clients;

        if (keyword == null || keyword.isBlank()) {

            clients = userDao.findByRoleOrderByCreatedAtDesc(
                    UserRole.CLIENT
            );

        } else {

            keyword = keyword.trim();
            clients = userDao.searchUsers(keyword, UserRole.CLIENT);
        }

        model.addAttribute("clients", clients);
        model.addAttribute("keyword", keyword);

        return "agent/clients";
    }
}
