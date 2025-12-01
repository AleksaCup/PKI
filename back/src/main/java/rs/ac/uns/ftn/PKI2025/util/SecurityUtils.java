package rs.ac.uns.ftn.PKI2025.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import rs.ac.uns.ftn.PKI2025.entity.Certificate;
import rs.ac.uns.ftn.PKI2025.enums.Role;

public final class SecurityUtils {

    public static Long extractUserId(Authentication auth) {
        if (auth == null) return null;

        Object principal = auth.getPrincipal();

        // Case 1: principal is UserDetails
        if (principal instanceof UserDetails user) {
            return Long.valueOf(user.getUsername());
        }

        // Case 2: principal is a userId string (our JWT case)
        if (principal instanceof String s) {
            try {
                return Long.valueOf(s);
            } catch (NumberFormatException ignored) {}
        }

        return null;
    }


    public static boolean isAdmin(Authentication auth) {
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(Role.ROLE_ADMIN.name()));
    }

    public static boolean isCa(Authentication auth) {
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals(Role.ROLE_CA.name()));
    }


    public static void checkDownloadPermission(Authentication auth, Certificate cert) {
        Long uid = extractUserId(auth);

        if (isAdmin(auth)) return;

        if (uid == null || !uid.equals(cert.getOwnerId())) {
            throw new SecurityException("You cannot download a certificate that is not yours.");
        }
    }

    private SecurityUtils() {}
}

