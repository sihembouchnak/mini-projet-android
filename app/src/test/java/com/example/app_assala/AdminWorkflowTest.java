package com.example.app_assala;

import com.example.app_assala.models.User;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AdminWorkflowTest {

    @Test
    public void onlyConfiguredAdminEmailCanEnterAdminArea() {
        assertTrue(AdminAccess.isConfiguredAdmin("bouchnaksihem66@gmail.com"));
        assertTrue(AdminAccess.isConfiguredAdmin(" BOUCHNAKSIHEM66@GMAIL.COM "));
        assertFalse(AdminAccess.isConfiguredAdmin("customer@example.com"));
        assertFalse(AdminAccess.isConfiguredAdmin(null));
    }

    @Test
    public void onlyMatchingActiveClientOrArtisanProfilesCanAccessTheirArea() {
        User client = new User("client-1", "Client", "client@example.com",
                "client", "", "Tozeur", "", false);
        User artisan = new User("artisan-1", "Artisan", "artisan@example.com",
                "artisan", "", "Gabès", "", false);

        assertTrue(AccountProfilePolicy.canAccessNonAdminProfile(
                "client-1", "CLIENT@example.com", client, "Actif"));
        assertTrue(AccountProfilePolicy.canAccessNonAdminProfile(
                "artisan-1", "artisan@example.com", artisan, "Actif"));
        assertFalse(AccountProfilePolicy.canAccessNonAdminProfile(
                "artisan-1", "artisan@example.com", artisan, "En attente de validation"));
        assertFalse(AccountProfilePolicy.canAccessNonAdminProfile(
                "client-1", "client@example.com", client, "Bloqué"));
        assertFalse(AccountProfilePolicy.canAccessNonAdminProfile(
                "another-user", "client@example.com", client, "Actif"));
        assertFalse(AccountProfilePolicy.canAccessNonAdminProfile(
                "client-1", "someone-else@example.com", client, "Actif"));
        assertFalse(AccountProfilePolicy.canAccessNonAdminProfile(
                "client-1", "client@example.com", null, "Actif"));
    }

    @Test
    public void orderStatusesAdvanceWithoutReopeningDeliveredOrders() {
        assertEquals("En cours de préparation", OrderStatusFlow.nextStatus("En attente"));
        assertEquals("Expédié", OrderStatusFlow.nextStatus("En cours de préparation"));
        assertEquals("Livré", OrderStatusFlow.nextStatus("Expédié"));
        assertNull(OrderStatusFlow.nextStatus("Livré"));
        assertNull(OrderStatusFlow.nextStatus("statut inconnu"));
    }
}
