
package fr.cytech.malinassur.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

import fr.cytech.malinassur.dao.SupportingDocumentDao;
import fr.cytech.malinassur.model.SupportingDocument;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.ContentDisposition;

@Controller
public class DocumentDownloadController {

    public DocumentDownloadController(SupportingDocumentDao documentDao) {
        this.documentDao = documentDao;
    }

    private final SupportingDocumentDao documentDao;

    @GetMapping("/documents/download")
    public void download(HttpServletRequest req,
                         HttpServletResponse resp) throws IOException {

        HttpSession session = req.getSession(false);

        if (session == null ||
            !(session.getAttribute("user") instanceof AppUser user)) {

            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (!user.isActive()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String idParam = req.getParameter("id");

        if (idParam == null || idParam.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant de document manquant.");
            return;
        }

        Long docId;

        try {
            docId = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        SupportingDocument doc = documentDao
                .findWithClaimAndContract(docId)
                .orElse(null);

        if (doc == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Vérification des droits d'accès

        if (user.getRole() == UserRole.CLIENT) {

            Long ownerId = doc.getClaim()
                              .getContract()
                              .getClientId();

            if (!user.getId().equals(ownerId)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

        } else if (user.getRole() != UserRole.AGENT &&
                   user.getRole() != UserRole.ADMIN) {

            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String baseWebapp = req.getServletContext()
                               .getRealPath("/");

        Path base = Paths.get(baseWebapp != null
                ? baseWebapp
                : System.getProperty("user.dir"))
                .toAbsolutePath().normalize();

        Path filePath = base.resolve(doc.getStoragePath())
                            .normalize();

        if (!filePath.startsWith(base.resolve("uploads/claims"))
                || !Files.isRegularFile(filePath)) {

            resp.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Fichier introuvable sur le serveur.");
            return;
        }

        resp.setContentType(doc.getMimeType() != null
                ? doc.getMimeType()
                : "application/octet-stream");

        resp.setHeader("Content-Disposition",
                ContentDisposition.attachment()
                        .filename(doc.getFileName(),
                                  StandardCharsets.UTF_8)
                        .build().toString());

        resp.setHeader("X-Content-Type-Options", "nosniff");

        resp.setContentLengthLong(Files.size(filePath));

        Files.copy(filePath, resp.getOutputStream());
    }
}
