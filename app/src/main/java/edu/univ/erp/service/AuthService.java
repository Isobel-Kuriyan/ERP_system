package edu.univ.erp.service;

import edu.univ.erp.auth.UserAuthDAO;
import edu.univ.erp.domain.ServiceResponse;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Handles all authentication logic.
 */
public class AuthService {

    private final UserAuthDAO userAuthDAO;

    public boolean changePassword(int userId, String newPassword) {
        String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
        return userAuthDAO.updatePassword(userId, newHash);
    }

    public AuthService() {
        this.userAuthDAO = new UserAuthDAO();
    }

    public ServiceResponse login(String username, String password) {
        // 1. Find the user
        UserAuthDAO.UserAuthData user = userAuthDAO.findUserByUsername(username);

        if (user == null) {
            return new ServiceResponse(false, "User not found.");
        }

        // 2. Verify password hash
        if (BCrypt.checkpw(password, user.passwordHash())) {
            return new ServiceResponse(true, "Login successful", user.role(), user.userId());
        } else {
            return new ServiceResponse(false, "Invalid password.");
        }
    }
}