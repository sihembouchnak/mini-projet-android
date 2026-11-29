package com.example.app_assala;

public final class AdminAccess {

    private static final String ADMIN_EMAIL = "bouchnaksihem66@gmail.com";

    private AdminAccess() {
    }

    public static boolean isConfiguredAdmin(String email) {
        return email != null && ADMIN_EMAIL.equalsIgnoreCase(email.trim());
    }
}
