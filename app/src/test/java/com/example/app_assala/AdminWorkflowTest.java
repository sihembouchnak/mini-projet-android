package com.example.app_assala;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AdminWorkflowTest {

    @Test
    public void onlyConfiguredAdminEmailCanEnterAdminArea() {
        assertTrue(AdminAccess.isConfiguredAdmin("bouchnaksihem66@gmail.com"));
        assertFalse(AdminAccess.isConfiguredAdmin(" BOUCHNAKSIHEM66@GMAIL.COM "));
        assertFalse(AdminAccess.isConfiguredAdmin("customer@example.com"));
        assertFalse(AdminAccess.isConfiguredAdmin(null));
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
