package com.example.app_assala.firebase;

import com.example.app_assala.models.Order;
import com.example.app_assala.models.OrderItem;
import com.example.app_assala.models.Product;
import com.example.app_assala.ProductImages;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class FirebaseDataMapper {

    private FirebaseDataMapper() {
    }

    public static Product toProduct(DocumentSnapshot document) {
        Product product = new Product();
        product.setId(document.getId());
        product.setName(stringValue(document.get("name")));
        product.setDescription(stringValue(document.get("description")));
        product.setPrice(numberValue(document.get("price")));
        product.setStock((int) numberValue(document.get("stock")));
        product.setImageUrl(stringValue(document.get("imageUrl")));
        product.setCategory(stringValue(document.get("category")));
        product.setImageResId(ProductImages.defaultResourceId(
                stringValue(document.get("name")), stringValue(document.get("category"))));
        product.setRegion(stringValue(document.get("region")));
        product.setArtisanId(stringValue(document.get("artisanId")));
        product.setArtisanName(stringValue(document.get("artisanName")));
        product.setOriginStory(stringValue(document.get("originStory")));
        product.setRating(numberValue(document.get("rating")));
        product.setReviewsCount((int) numberValue(document.get("reviewsCount")));
        product.setAuthenticBadge(Boolean.TRUE.equals(document.getBoolean("isAuthenticBadge")));
        return product;
    }

    public static Order toOrder(DocumentSnapshot document) {
        Order order = new Order();
        order.setId(document.getId());
        order.setClientId(stringValue(document.get("clientId")));
        order.setClientName(stringValue(document.get("clientName")));
        order.setClientPhone(stringValue(document.get("clientPhone")));
        order.setShippingAddress(stringValue(document.get("shippingAddress")));
        order.setTotalAmount(numberValue(document.get("totalAmount")));
        order.setStatus(stringValue(document.get("status")));

        Object createdAt = document.get("createdAt");
        if (createdAt instanceof Timestamp) {
            order.setCreatedAt(((Timestamp) createdAt).toDate().getTime());
        } else if (createdAt instanceof Number) {
            order.setCreatedAt(((Number) createdAt).longValue());
        }

        List<OrderItem> items = new ArrayList<>();
        List<?> storedItems = document.get("items") instanceof List
                ? (List<?>) document.get("items") : new ArrayList<>();
        for (Object storedItem : storedItems) {
            if (!(storedItem instanceof Map)) continue;
            Map<?, ?> item = (Map<?, ?>) storedItem;
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(stringValue(item.get("productId")));
            orderItem.setProductName(stringValue(item.get("productName")));
            orderItem.setPrice(numberValue(item.get("price")));
            orderItem.setQuantity((int) numberValue(item.get("quantity")));
            orderItem.setImageUrl(stringValue(item.get("imageUrl")));
            orderItem.setArtisanId(stringValue(item.get("artisanId")));
            items.add(orderItem);
        }
        order.setItems(items);
        return order;
    }

    private static String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static double numberValue(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : 0.0;
    }
}
