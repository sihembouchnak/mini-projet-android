package com.example.app_assala;

import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.Product;
import com.example.app_assala.models.User;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FirebaseManagerTest {

    @Test
    public void productChangesAreRestrictedToTheirArtisan() {
        FirebaseManager manager = FirebaseManager.getInstance();
        Product product = new Product(
                "test_product",
                "Création test",
                "Description",
                10.0,
                2,
                "",
                0,
                "Poterie",
                "Gabès",
                "forged_owner",
                "Artisan",
                "Histoire",
                0.0,
                0,
                true
        );

        manager.setCurrentUser(new User("test_admin", "Admin", "admin@test.local",
                "admin", "", "Gabès", "", false));
        assertFalse(manager.addProduct(product));
        assertFalse(manager.addToCart(manager.getProducts().get(0), 1));

        manager.setCurrentUser(new User("test_artisan", "Artisan", "artisan@test.local",
                "artisan", "", "Gabès", "", false));
        assertTrue(manager.addProduct(product));
        assertEquals("test_artisan", product.getArtisanId());

        manager.setCurrentUser(new User("other_artisan", "Autre artisan", "other@test.local",
                "artisan", "", "Gabès", "", false));
        assertFalse(manager.updateProduct(product));
        assertFalse(manager.deleteProduct("test_product"));

        manager.setCurrentUser(new User("test_artisan", "Artisan", "artisan@test.local",
                "artisan", "", "Gabès", "", false));
        assertTrue(manager.deleteProduct("test_product"));
    }
}
