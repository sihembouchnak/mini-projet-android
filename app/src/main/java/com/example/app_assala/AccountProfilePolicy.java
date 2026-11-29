package com.example.app_assala;

import com.example.app_assala.models.User;

public final class AccountProfilePolicy {

    private AccountProfilePolicy() {
    }

    public static boolean canAccessNonAdminProfile(String expectedUid, String expectedEmail,
                                                   User profile, String accountStatus) {
        if (expectedUid == null || expectedEmail == null || profile == null
                || !expectedUid.equals(profile.getUid())
                || profile.getEmail() == null
                || !expectedEmail.trim().equalsIgnoreCase(profile.getEmail().trim())
                || !"Actif".equals(accountStatus)) {
            return false;
        }

        return "client".equals(profile.getRole()) || "artisan".equals(profile.getRole());
    }
}
