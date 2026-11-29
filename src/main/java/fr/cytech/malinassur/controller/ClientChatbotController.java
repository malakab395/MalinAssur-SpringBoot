package fr.cytech.malinassur.controller;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import fr.cytech.malinassur.exception.BusinessException;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.service.AssistantService;
import jakarta.servlet.ServletException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import fr.cytech.malinassur.model.UserRole;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Contrôleur de l'assistant IA côté client (/client/chatbot).
 * Gère l'authentification par session, l'isolation de l'historique par client,
 * la validation de la saisie et l'appel à AssistantService avec les données PostgreSQL du client.
 */
@Controller
public class ClientChatbotController {

    public ClientChatbotController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    private static final long serialVersionUID = 1L;

    private static final String VIEW_PATH = "/WEB-INF/views/client/assistant.jsp";
    private static final String SESSION_HISTORY_KEY = "chatHistory";
    private static final String SESSION_HISTORY_USER_ID_KEY = "chatHistoryUserId";
    private static final String SESSION_ERROR_KEY = "chatError";
    private static final int MAX_QUESTION_LENGTH = 500;
    private static final int MAX_HISTORY_MESSAGES = 20;

    private static final Pattern NUMBERED_LIST_PATTERN = Pattern.compile("^\\d+\\.\\s+(.+)$");
    private static final Pattern HEADING_PATTERN = Pattern.compile("^#{1,6}\\s+(.+)$");
    private static final Pattern BOLD_PATTERN = Pattern.compile("\\*\\*(.+?)\\*\\*|__(.+?)__");
    private static final Pattern ITALIC_PATTERN = Pattern.compile("(?<!\\*)\\*([^*\\s][^*]*?)\\*(?!\\*)");
    private static final Pattern CODE_PATTERN = Pattern.compile("`([^`]+)`");

    private final AssistantService assistantService;

    @GetMapping("/client/chatbot")
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        AppUser user = getAuthenticatedUser(req, resp);
        if (user == null) {
            return;
        }

        HttpSession session = req.getSession();
        List<ChatMessage> history = getOrCreateHistory(session, user.getId());

        req.setAttribute("clientFirstName", user.getFirstName());
        req.setAttribute("chatHistory", history);
        req.getRequestDispatcher(VIEW_PATH).forward(req, resp);
    }

    @PostMapping("/client/chatbot")
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        AppUser user = getAuthenticatedUser(req, resp);
        if (user == null) {
            return;
        }

        HttpSession session = req.getSession();
        String rawQuestion = req.getParameter("question");
        String question = (rawQuestion == null) ? "" : rawQuestion.trim();

        if (question.isEmpty()) {
            session.setAttribute(SESSION_ERROR_KEY, "Veuillez saisir une question avant d'envoyer.");
            resp.sendRedirect(req.getContextPath() + "/client/chatbot");
            return;
        }

        if (question.length() > MAX_QUESTION_LENGTH) {
            session.setAttribute(SESSION_ERROR_KEY,
                    "Votre question est trop longue (" + MAX_QUESTION_LENGTH + " caractères maximum).");
            resp.sendRedirect(req.getContextPath() + "/client/chatbot");
            return;
        }

        try {
            // L'identifiant vient exclusivement de la session authentifiée (jamais du formulaire)
            String assistantReply = assistantService.askForClient(user.getId(), question);
            List<ChatMessage> history = getOrCreateHistory(session, user.getId());
            addMessage(history, new ChatMessage("CLIENT", question));
            addMessage(history, new ChatMessage("ASSISTANT", assistantReply));
        } catch (BusinessException e) {
            session.setAttribute(SESSION_ERROR_KEY, e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/client/chatbot");
    }

    private AppUser getAuthenticatedUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") instanceof AppUser user && user.getId() != null) {
            Object sessionUserId = session.getAttribute("userId");
            if (sessionUserId instanceof Long id && !id.equals(user.getId())) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return null;
            }
            if ((user.getRole() != UserRole.CLIENT && user.getRole() != UserRole.AGENT) || !user.isActive()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            return user;
        }
        resp.sendRedirect(req.getContextPath() + "/login");
        return null;
    }

    @SuppressWarnings("unchecked")
    private List<ChatMessage> getOrCreateHistory(HttpSession session, Long userId) {
        Object ownerId = session.getAttribute(SESSION_HISTORY_USER_ID_KEY);
        Object attr = session.getAttribute(SESSION_HISTORY_KEY);

        if (userId.equals(ownerId) && attr instanceof List<?>) {
            return (List<ChatMessage>) attr;
        }

        List<ChatMessage> freshHistory = new ArrayList<>();
        session.setAttribute(SESSION_HISTORY_USER_ID_KEY, userId);
        session.setAttribute(SESSION_HISTORY_KEY, freshHistory);
        return freshHistory;
    }

    private void addMessage(List<ChatMessage> history, ChatMessage message) {
        history.add(message);
        while (history.size() > MAX_HISTORY_MESSAGES) {
            history.remove(0);
        }
    }

    /**
     * Représente un message échangé dans la conversation (stocké en session).
     */
    public static class ChatMessage implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String sender;
        private final String text;

        public ChatMessage(String sender, String text) {
            this.sender = sender;
            this.text = text;
        }

        public String getSender() {
            return sender;
        }

        public String getText() {
            return text;
        }

        public String getFormattedHtml() {
            return formatMarkdownToSafeHtml(text);
        }
    }

    /**
     * Convertit un Markdown simple (gras, listes, titres, paragraphes) en HTML sûr.
     * Chaque ligne est d'abord échappée en HTML pour bloquer toute injection XSS.
     */
    static String formatMarkdownToSafeHtml(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }

        String normalized = raw.replace("\r\n", "\n").replace('\r', '\n').trim();
        String[] lines = normalized.split("\n", -1);

        StringBuilder html = new StringBuilder();
        StringBuilder paragraph = new StringBuilder();
        boolean inUl = false;
        boolean inOl = false;

        for (String line : lines) {
            String trimmed = line.trim();

            if (trimmed.isEmpty()) {
                flushParagraph(html, paragraph);
                inUl = closeUlIfOpen(html, inUl);
                inOl = closeOlIfOpen(html, inOl);
                continue;
            }

            if (trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ")) {
                flushParagraph(html, paragraph);
                inOl = closeOlIfOpen(html, inOl);
                if (!inUl) {
                    html.append("<ul>");
                    inUl = true;
                }
                html.append("<li>").append(formatInlineSafe(trimmed.substring(2).trim())).append("</li>");
                continue;
            }

            Matcher numMatcher = NUMBERED_LIST_PATTERN.matcher(trimmed);
            if (numMatcher.matches()) {
                flushParagraph(html, paragraph);
                inUl = closeUlIfOpen(html, inUl);
                if (!inOl) {
                    html.append("<ol>");
                    inOl = true;
                }
                html.append("<li>").append(formatInlineSafe(numMatcher.group(1).trim())).append("</li>");
                continue;
            }

            Matcher headingMatcher = HEADING_PATTERN.matcher(trimmed);
            if (headingMatcher.matches()) {
                flushParagraph(html, paragraph);
                inUl = closeUlIfOpen(html, inUl);
                inOl = closeOlIfOpen(html, inOl);
                html.append("<p><strong>").append(formatInlineSafe(headingMatcher.group(1).trim())).append("</strong></p>");
                continue;
            }

            inUl = closeUlIfOpen(html, inUl);
            inOl = closeOlIfOpen(html, inOl);
            if (paragraph.length() > 0) {
                paragraph.append("<br>");
            }
            paragraph.append(formatInlineSafe(trimmed));
        }

        flushParagraph(html, paragraph);
        closeUlIfOpen(html, inUl);
        closeOlIfOpen(html, inOl);
        return html.toString();
    }

    private static void flushParagraph(StringBuilder html, StringBuilder paragraph) {
        if (paragraph.length() > 0) {
            html.append("<p>").append(paragraph).append("</p>");
            paragraph.setLength(0);
        }
    }

    private static boolean closeUlIfOpen(StringBuilder html, boolean inUl) {
        if (inUl) {
            html.append("</ul>");
        }
        return false;
    }

    private static boolean closeOlIfOpen(StringBuilder html, boolean inOl) {
        if (inOl) {
            html.append("</ol>");
        }
        return false;
    }

    private static String formatInlineSafe(String rawLine) {
        String escaped = escapeHtml(rawLine);
        escaped = applyPattern(escaped, CODE_PATTERN, "<code>", "</code>");
        escaped = applyPattern(escaped, BOLD_PATTERN, "<strong>", "</strong>");
        escaped = applyPattern(escaped, ITALIC_PATTERN, "<em>", "</em>");
        // Nettoie d'éventuels marqueurs ** orphelins
        return escaped.replace("**", "");
    }

    private static String applyPattern(String input, Pattern pattern, String openTag, String closeTag) {
        Matcher m = pattern.matcher(input);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String inner = m.group(1) != null ? m.group(1) : (m.groupCount() >= 2 ? m.group(2) : "");
            m.appendReplacement(sb, Matcher.quoteReplacement(openTag + inner + closeTag));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String escapeHtml(String value) {
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}

