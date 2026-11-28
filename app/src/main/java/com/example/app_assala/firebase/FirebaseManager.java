package com.example.app_assala.firebase;

import com.example.app_assala.ProductImages;
import com.example.app_assala.R;
import com.example.app_assala.models.Order;
import com.example.app_assala.models.OrderItem;
import com.example.app_assala.models.Product;
import com.example.app_assala.models.Review;
import com.example.app_assala.models.User;

import java.util.ArrayList;
import java.util.List;

public class FirebaseManager {

    private static FirebaseManager instance;

    // Utilisateur actuellement connecté (Démo ou Firebase Auth)
    private User currentUser;

    // In-memory data store for live demo preview
    private final List<Product> mockProducts = new ArrayList<>();
    private final List<Order> mockOrders = new ArrayList<>();
    private final List<Review> mockReviews = new ArrayList<>();
    private final List<OrderItem> currentCart = new ArrayList<>();

    private FirebaseManager() {
        initMockData();
    }

    public static synchronized FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }

    private void initMockData() {
        // Demo order data must not create an authenticated session at app startup.
        User demoClient = new User(
                "usr_demo_01",
                "Youssef Al-Mabrouk",
                "youssef.client@asala.tn",
                "client",
                "+216 98 123 456",
                "Tozeur",
                "img_01",
                false
        );

        // Produit 1 : Margoum Tataouine
        mockProducts.add(new Product(
                "prod_01",
                "Klim Margoum Berbère de Tataouine",
                "Tissage traditionnel fait main en pure laine aux motifs géométriques berbères authentiques de Tataouine. Pièce unique tissée par les artisanes du Ksar.",
                185.00,
                8,
                "img_01",
                R.drawable.product_margoum_tataouine,
                "Tissage & Margoum",
                "Tataouine",
                "artisan_01",
                "Lalla Fatma Tataouine",
                "Tissé sur un métier à tisser vertical traditionnel transmis de mère en fille depuis 4 générations dans la région de Tataouine.",
                4.9,
                14,
                true
        ));

        // Produit 2 : Dattes Deglet Nour Tozeur
        mockProducts.add(new Product(
                "prod_02",
                "Dattes Deglet Nour de Tozeur (Luxe 2kg)",
                "Les reines des dattes tunisiennes. Dattes moelleuses, translucides et naturellement sucrées, récoltées à la main dans l'oasis de Tozeur.",
                38.00,
                50,
                "img_02",
                R.drawable.product_dattes_tozeur,
                "Gastronomie & Dattes",
                "Tozeur",
                "artisan_02",
                "Oasis Bio Tozeur",
                "Cultivées au cœur de l'oasis de Tozeur selon des méthodes agricoles traditionnelles respectueuses de l'environnement.",
                5.0,
                32,
                true
        ));

        // Produit 3 : Poterie de Sejnane / Sud
        mockProducts.add(new Product(
                "prod_03",
                "Jarre Artisanal en Poterie Terre Cuite",
                "Poterie modelée à la main et cuite au feu de bois selon une technique ancestrale inscrite au patrimoine culturel immatériel.",
                68.00,
                12,
                "img_03",
                R.drawable.product_poterie_gabes,
                "Poterie",
                "Gabès",
                "artisan_03",
                "Atelier Mokhtar Gabès",
                "Modelée sans moule à partir d'argile locale brute et décorée avec des pigments minéraux naturels du Sud.",
                4.8,
                9,
                true
        ));

        // Produit 4 : Burnous en Laine Douz
        mockProducts.add(new Product(
                "prod_04",
                "Burnous Saharien Noble en Laine",
                "Manteau traditionnel saharien en laine naturelle noble. Chaud, élégant et idéal pour affronter les nuits fraîches du désert à Douz.",
                260.00,
                4,
                "img_04",
                R.drawable.product_burnous_douz,
                "Vêtements",
                "Douz",
                "artisan_04",
                "Maison du Burnous Douz",
                "Filé et cousu à la main par les maîtres artisans de la porte du désert à Douz.",
                4.9,
                18,
                true
        ));

        // Produit 5 : Bijou Khomsa Argent
        mockProducts.add(new Product(
                "prod_05",
                "Pendentif Khomsa en Argent Massif 925",
                "Pendentif artisanal en argent pur 925 gravé à la main, symbole traditionnel de protection et de bénédiction du Sud tunisien.",
                125.00,
                15,
                "img_05",
                R.drawable.product_khomsa_argent,
                "Bijoux",
                "Tataouine",
                "artisan_05",
                "Bijouterie Zied Tataouine",
                "Gravure manuelle minutieuse réalisée par un maître bijoutier de la région de Tataouine.",
                4.7,
                11,
                true
        ));

        // Produit 6 : Henné Naturel Gabès
        mockProducts.add(new Product(
                "prod_06",
                "Poudre de Henné Pur d'Oasis de Gabès",
                "Henné 100% naturel récolté dans l'oasis maritime unique de Gabès. Reconnu pour sa couleur intense et ses vertus traditionnelles.",
                16.00,
                40,
                "img_06",
                R.drawable.product_henne_gabes,
                "Gastronomie & Dattes",
                "Gabès",
                "artisan_06",
                "Oasis Henné Gabès",
                "Feuilles de henné séchées naturellement au soleil puis pilées traditionnellement à la meule de pierre.",
                4.8,
                21,
                true
        ));

        // Produit 7 : Chechia Rouge Tunisienne
        mockProducts.add(new Product(
                "prod_07",
                "Chéchia Traditionnelle Brodée à la Main",
                "Bonnet traditionnel tunisien en laine foulée, teinté au kermès avec glands noirs tressés à la main.",
                45.00,
                20,
                "img_07",
                R.drawable.product_chechia_tunis,
                "Vêtements",
                "Tozeur",
                "artisan_07",
                "Atelier Souk El Chaouachine",
                "Confectionnée selon les méthodes traditionnelles des souks tunisiens pour garantir tenue et éclat.",
                4.9,
                16,
                true
        ));

        // Produit 8 : Miel Pur de Palmeraie
        mockProducts.add(new Product(
                "prod_08",
                "Miel Pur de Fleurs de Palmeraie (500g)",
                "Miel d'apiculture d'oasis récolté au printemps dans les vergers de dattiers de Tozeur.",
                52.00,
                25,
                "img_08",
                R.drawable.product_miel_tozeur,
                "Gastronomie & Dattes",
                "Tozeur",
                "artisan_02",
                "Oasis Bio Tozeur",
                "Miel 100% pur non filtré, naturellement riche en antioxydants et micronutriments.",
                5.0,
                27,
                true
        ));

        // Produit 9 : Couverture Ghorfia
        mockProducts.add(new Product(
                "prod_09",
                "Couverture Tissée Ghorfia Traditionnelle",
                "Tissage traditionnel aux rayures sahariennes chaleureuses pour décoration d'intérieur ou couchage.",
                140.00,
                10,
                "img_09",
                R.drawable.product_ghorfia_tataouine,
                "Tissage & Margoum",
                "Tataouine",
                "artisan_01",
                "Lalla Fatma Tataouine",
                "Motifs géométriques aux pigments naturels cuits selon la tradition berbère.",
                4.8,
                12,
                true
        ));

        // Produit 10 : Couscous Blé Complet
        mockProducts.add(new Product(
                "prod_10",
                "Couscous Artisanale Roulé à la Main (3kg)",
                "Couscous traditionnel préparé à partir de semoule de blé dur séchée au soleil de Gabès.",
                28.00,
                35,
                "img_10",
                R.drawable.product_couscous_gabes,
                "Gastronomie & Dattes",
                "Gabès",
                "artisan_06",
                "Coopérative Féminine Gabès",
                "Roulé à la main avec de l'eau pure d'oasis et de l'huile d'olive artisanale.",
                4.9,
                40,
                true
        ));

        // Produit 11 : Huile d'Olive Matmata
        mockProducts.add(new Product(
                "prod_11",
                "Huile d'Olive Vierge Extra de Matmata (1L)",
                "Extraite à froid à partir des olives récoltées dans les montagnes troglodytes de Matmata.",
                32.00,
                60,
                "img_11",
                R.drawable.product_huile_olive_matmata,
                "Gastronomie & Dattes",
                "Gabès",
                "artisan_03",
                "Pressoir Traditionnel Matmata",
                "Arôme fruité intense et acidité inférieure à 0.3% certifiée.",
                5.0,
                55,
                true
        ));

        // Produit 12 : Sac Cuir Saharien
        mockProducts.add(new Product(
                "prod_12",
                "Sac Artisanal en Cuir Gravé de Douz",
                "Sac à bandoulière fait main en cuir naturel tanné végétalement par les tanneries du Sud.",
                110.00,
                9,
                "img_12",
                R.drawable.product_sac_cuir_douz,
                "Vêtements",
                "Douz",
                "artisan_04",
                "Maison du Burnous Douz",
                "Finitions soignées cousues au fil de lin renforcé avec fermoir en laiton massif.",
                4.7,
                8,
                true
        ));

        // Produit 13 : Bakhour Encens
        mockProducts.add(new Product(
                "prod_13",
                "Encens & Bakhour d'Oasis Parfumé",
                "Mélange d'aromates sahariens, bois de santal et résines précieuses pour parfumer la maison.",
                22.00,
                45,
                "img_13",
                R.drawable.product_bakhour_tozeur,
                "Gastronomie & Dattes",
                "Tozeur",
                "artisan_07",
                "Parfums d'Orient Tozeur",
                "Combustion lente libérant un parfum envoûtant inspiré des soirées bédouines.",
                4.8,
                19,
                true
        ));

        // Produit 14 : Eventail Palmier Tressé
        mockProducts.add(new Product(
                "prod_14",
                "Eventail & Corbeille Tressés en Feuillets de Palmier",
                "Artisanat de tressage traditionnel en feuillets de palmiers de la palmeraie de Tozeur.",
                25.00,
                30,
                "img_14",
                R.drawable.product_tressage_palmier_tozeur,
                "Poterie",
                "Tozeur",
                "artisan_02",
                "Artisans Palmier Tozeur",
                "Entièrement écologique et fabriqué à la main à partir de ressources renouvelables de l'oasis.",
                4.9,
                22,
                true
        ));

        // Produit 15 : Tenue Melwafa
        mockProducts.add(new Product(
                "prod_15",
                "Robe Traditionnelle Melwafa Broderie Sud",
                "Costume traditionnel féminin porté lors des fêtes et mariages dans le Sud tunisien.",
                195.00,
                5,
                "img_15",
                R.drawable.product_meloufa_tataouine,
                "Vêtements",
                "Tataouine",
                "artisan_01",
                "Atelier Broderie Tataouine",
                "Brodé au fil d'or et de soie sur tissu noble par les brodeuses d'art du Sud.",
                5.0,
                15,
                true
        ));

        // Produit 16 : Bracelets Argent Gravés
        mockProducts.add(new Product(
                "prod_16",
                "Paire de Bracelets en Argent Massif Gravés",
                "Bracelets manchette traditionnels en argent ciselé aux motifs géométriques du patrimoine.",
                165.00,
                7,
                "img_16",
                R.drawable.product_bracelets_argent,
                "Bijoux",
                "Tataouine",
                "artisan_05",
                "Bijouterie Zied Tataouine",
                "Gravure fine à la pointe d'acier réalisée manuellement selon la tradition du Sud.",
                4.9,
                13,
                true
        ));

        // Commandes démo pour le suivi
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem("prod_02", "Dattes Deglet Nour de Tozeur (Luxe 2kg)", 38.00, 2, "img_02", R.drawable.product_dattes_tozeur));
        items.add(new OrderItem("prod_05", "Pendentif Khomsa en Argent Massif 925", 125.00, 1, "img_05", R.drawable.product_khomsa_argent));

        mockOrders.add(new Order(
                "ORD-2025-001",
                demoClient.getUid(),
                demoClient.getNom(),
                demoClient.getTelephone(),
                "Avenue Habib Bourguiba, Tozeur, Tunisie",
                items,
                201.00,
                "En préparation",
                System.currentTimeMillis() - 86400000
        ));

        mockReviews.add(new Review(
                "rev_01",
                "prod_01",
                "usr_demo_02",
                "Amine K.",
                5.0f,
                "Magnifique tapis Margoum ! La qualité de la laine et les finitions sont extraordinaires.",
                System.currentTimeMillis() - 172800000
        ));
    }

    // --- User Management ---
    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        if (currentUser != null && (user == null || !currentUser.getUid().equals(user.getUid()))) {
            currentCart.clear();
        }
        this.currentUser = user;
    }

    // --- Product CRUD ---
    public List<Product> getProducts() {
        return new ArrayList<>(mockProducts);
    }

    public List<Product> getProductsByRegion(String region) {
        if (region == null || region.isEmpty() || region.equalsIgnoreCase("Toutes")) {
            return getProducts();
        }
        List<Product> filtered = new ArrayList<>();
        for (Product p : mockProducts) {
            if (p.getRegion() != null && p.getRegion().equalsIgnoreCase(region)) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    public List<Product> getProductsByCategory(String category) {
        if (category == null || category.isEmpty() || category.equalsIgnoreCase("Toutes")) {
            return getProducts();
        }
        List<Product> filtered = new ArrayList<>();
        for (Product p : mockProducts) {
            if (p.getCategory() != null && p.getCategory().equalsIgnoreCase(category)) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getProducts();
        }
        String q = query.toLowerCase().trim();
        List<Product> results = new ArrayList<>();
        for (Product p : mockProducts) {
            if (p.getName().toLowerCase().contains(q) ||
                p.getDescription().toLowerCase().contains(q) ||
                p.getRegion().toLowerCase().contains(q) ||
                p.getCategory().toLowerCase().contains(q)) {
                results.add(p);
            }
        }
        return results;
    }

    public List<Product> getProductsByArtisan(String artisanId) {
        List<Product> results = new ArrayList<>();
        for (Product p : mockProducts) {
            if (p.getArtisanId() != null && p.getArtisanId().equals(artisanId)) {
                results.add(p);
            }
        }
        return results;
    }

    public boolean addProduct(Product product) {
        if (!isCurrentArtisan() || product == null) {
            return false;
        }
        product.setArtisanId(currentUser.getUid());
        product.setArtisanName(currentUser.getNom());
        if (product.getId() == null || product.getId().isEmpty()) {
            product.setId("prod_" + (mockProducts.size() + 1));
        }
        mockProducts.add(0, product);
        return true;
    }

    public boolean updateProduct(Product product) {
        if (!isCurrentArtisan() || product == null) {
            return false;
        }
        for (int i = 0; i < mockProducts.size(); i++) {
            Product storedProduct = mockProducts.get(i);
            if (storedProduct.getId().equals(product.getId())
                    && currentUser.getUid().equals(storedProduct.getArtisanId())) {
                product.setArtisanId(storedProduct.getArtisanId());
                product.setArtisanName(storedProduct.getArtisanName());
                product.setAuthenticBadge(storedProduct.isAuthenticBadge());
                mockProducts.set(i, product);
                return true;
            }
        }
        return false;
    }

    public boolean deleteProduct(String productId) {
        if (productId == null) {
            return false;
        }
        for (int i = 0; i < mockProducts.size(); i++) {
            Product product = mockProducts.get(i);
            boolean isOwner = isCurrentArtisan()
                    && currentUser.getUid().equals(product.getArtisanId());
            boolean isAdmin = currentUser != null && "admin".equals(currentUser.getRole());
            if (productId.equals(product.getId()) && (isOwner || isAdmin)) {
                mockProducts.remove(i);
                return true;
            }
        }
        return false;
    }

    // --- Cart Management ---
    public List<OrderItem> getCart() {
        return new ArrayList<>(currentCart);
    }

    public boolean addToCart(Product product, int quantity) {
        if (currentUser == null || !"client".equals(currentUser.getRole())
                || product == null || quantity <= 0 || quantity > product.getStock()) {
            return false;
        }
        for (OrderItem item : currentCart) {
            if (item.getProductId().equals(product.getId())) {
                if (item.getQuantity() + quantity > product.getStock()) {
                    return false;
                }
                item.setQuantity(item.getQuantity() + quantity);
                return true;
            }
        }
        currentCart.add(new OrderItem(
                product.getId(),
                product.getName(),
                product.getPrice(),
                quantity,
                product.getImageUrl(),
                product.getImageResId() != 0
                        ? product.getImageResId()
                        : ProductImages.defaultResourceId(product.getName(), product.getCategory())
        ));
        return true;
    }

    public void removeFromCart(int position) {
        if (position >= 0 && position < currentCart.size()) {
            currentCart.remove(position);
        }
    }

    public double getCartTotal() {
        double total = 0;
        for (OrderItem item : currentCart) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }

    public void clearCart() {
        currentCart.clear();
    }

    // --- Orders Management ---
    public List<Order> getOrders() {
        return new ArrayList<>(mockOrders);
    }

    public List<Order> getOrdersByClient(String clientId) {
        List<Order> clientOrders = new ArrayList<>();
        for (Order o : mockOrders) {
            if (o.getClientId() != null && o.getClientId().equals(clientId)) {
                clientOrders.add(o);
            }
        }
        return clientOrders;
    }

    public List<Order> getOrdersByArtisan(String artisanId) {
        List<Order> artisanOrders = new ArrayList<>();
        if (artisanId == null) {
            return artisanOrders;
        }
        for (Order order : mockOrders) {
            for (OrderItem item : order.getItems()) {
                for (Product product : mockProducts) {
                    if (item.getProductId().equals(product.getId())
                            && artisanId.equals(product.getArtisanId())) {
                        artisanOrders.add(order);
                        break;
                    }
                }
                if (artisanOrders.contains(order)) {
                    break;
                }
            }
        }
        return artisanOrders;
    }

    public boolean placeOrder(String address, String phone) {
        if (currentUser == null || !"client".equals(currentUser.getRole())
                || currentCart.isEmpty() || address == null || address.trim().isEmpty()
                || phone == null || phone.trim().isEmpty()) {
            return false;
        }

        Order newOrder = new Order(
                "ORD-2025-00" + (mockOrders.size() + 1),
                currentUser.getUid(),
                currentUser.getNom(),
                phone,
                address,
                new ArrayList<>(currentCart),
                getCartTotal(),
                "En attente",
                System.currentTimeMillis()
        );

        mockOrders.add(0, newOrder);
        clearCart();
        return true;
    }

    public boolean updateOrderStatus(String orderId, String newStatus) {
        if (!isCurrentArtisan() || orderId == null || newStatus == null) {
            return false;
        }
        for (Order o : mockOrders) {
            if (o.getId().equals(orderId)
                    && getOrdersByArtisan(currentUser.getUid()).contains(o)) {
                o.setStatus(newStatus);
                return true;
            }
        }
        return false;
    }

    // --- Reviews Management ---
    public List<Review> getReviewsForProduct(String productId) {
        List<Review> productReviews = new ArrayList<>();
        for (Review r : mockReviews) {
            if (r.getProductId() != null && r.getProductId().equals(productId)) {
                productReviews.add(r);
            }
        }
        return productReviews;
    }

    public void addReview(Review review) {
        review.setId("rev_" + (mockReviews.size() + 1));
        mockReviews.add(0, review);
    }

    private boolean isCurrentArtisan() {
        return currentUser != null && "artisan".equals(currentUser.getRole());
    }
}
