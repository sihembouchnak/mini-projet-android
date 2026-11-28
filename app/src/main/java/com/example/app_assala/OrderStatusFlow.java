package com.example.app_assala;

public final class OrderStatusFlow {

    private OrderStatusFlow() {
    }

    public static String nextStatus(String status) {
        if ("En attente".equals(status)) return "En cours de préparation";
        if ("En cours de préparation".equals(status)) return "Expédié";
        if ("Expédié".equals(status)) return "Livré";
        return null;
    }
}
