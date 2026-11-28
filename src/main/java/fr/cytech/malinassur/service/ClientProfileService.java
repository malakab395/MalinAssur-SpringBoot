package fr.cytech.malinassur.service;

import org.springframework.stereotype.Service;

import fr.cytech.malinassur.dao.AppUserDao;
import fr.cytech.malinassur.exception.BusinessException;
import fr.cytech.malinassur.model.AppUser;
import fr.cytech.malinassur.model.UserRole;

import java.util.Locale;

@Service
public class ClientProfileService {

    @org.springframework.beans.factory.annotation.Autowired
    public ClientProfileService(AppUserDao userDao) {
        this.userDao = userDao;
    }

    public ClientProfileService() {
        this(new AppUserDao());
    }

    private final AppUserDao userDao;

    public AppUser updateProfile(Long userId, String firstName,
                                 String lastName, String email) {

        AppUser user = userDao.findById(userId)
                .orElseThrow(() ->
                        new BusinessException("Utilisateur introuvable."));

        if (!user.isActive() || (user.getRole() != UserRole.CLIENT && user.getRole() != UserRole.AGENT)) {
            throw new BusinessException("Accès non autorisé.");
        }

        if (firstName == null || firstName.isBlank()
                || firstName.trim().length() > 100) {
            throw new BusinessException("Le prénom est invalide.");
        }

        if (lastName == null || lastName.isBlank()
                || lastName.trim().length() > 100) {
            throw new BusinessException("Le nom est invalide.");
        }

        if (email == null || email.trim().length() > 255
                || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new BusinessException("Adresse e-mail invalide.");
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (userDao.existsByEmailAndIdNot(email, userId)) {
            throw new BusinessException(
                    "Cette adresse e-mail est déjà utilisée.");
        }

        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setEmail(email);

        return userDao.update(user);
    }
}