package fr.cytech.malinassur.servlet;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import fr.cytech.malinassur.model.AppUser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Contrôleur de l'assistant IA côté client (/client/chatbot).
 * Étape 1 : gestion de la navigation, validation de la saisie,
 * historique limité en session et réponse simulée.
 */
@WebServlet("/client/chatbot")
public class ClientChatbotServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VIEW_PATH = "/WEB-INF/views/client/assistant.jsp";
    private static final String SESSION_HISTORY_KEY = "chatHistory";
    private static final String SESSION_ERROR_KEY = "chatError";
    private static final int MAX_QUESTION_LENGTH = 500;
    private static final int MAX_HISTORY_MESSAGES = 20;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        AppUser user = getAuthenticatedUser(req, resp);
        if (user == null) {
            return;
        }

        HttpSession session = req.getSession();
        List<ChatMessage> history = getOrCreateHistory(session);

        req.setAttribute("clientFirstName", user.getFirstName());
        req.setAttribute("chatHistory", history);
        req.getRequestDispatcher(VIEW_PATH).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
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

        List<ChatMessage> history = getOrCreateHistory(session);
        addMessage(history, new ChatMessage("CLIENT", question));

        // Étape 1 : réponse simulée (l'appel à l'API Gemini sera ajouté à l'étape 2)
        String simulatedReply = buildSimulatedReply(question);
        addMessage(history, new ChatMessage("ASSISTANT", simulatedReply));

        resp.sendRedirect(req.getContextPath() + "/client/chatbot");
    }

    private AppUser getAuthenticatedUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") instanceof AppUser user && user.getId() != null) {
            return user;
        }
        resp.sendRedirect(req.getContextPath() + "/login");
        return null;
    }

    @SuppressWarnings("unchecked")
    private List<ChatMessage> getOrCreateHistory(HttpSession session) {
        Object attr = session.getAttribute(SESSION_HISTORY_KEY);
        if (attr instanceof List<?>) {
            return (List<ChatMessage>) attr;
        }
        List<ChatMessage> history = new ArrayList<>();
        session.setAttribute(SESSION_HISTORY_KEY, history);
        return history;
    }

    private void addMessage(List<ChatMessage> history, ChatMessage message) {
        history.add(message);
        while (history.size() > MAX_HISTORY_MESSAGES) {
            history.remove(0);
        }
    }

    private String buildSimulatedReply(String question) {
        return "Réponse simulée (Étape 1) : j'ai bien reçu votre question « "
                + question
                + " ». L'intelligence artificielle Gemini et l'accès à vos données personnelles seront connectés aux étapes suivantes.";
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
    }
}
