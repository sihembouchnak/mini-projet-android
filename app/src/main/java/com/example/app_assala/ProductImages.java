package com.example.app_assala;

import android.content.Context;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

import java.text.Normalizer;
import java.util.Locale;

public final class ProductImages {

    private static final String[] LABELS = {
            "Margoum de Tataouine", "Dattes de Tozeur", "Poterie du Sud",
            "Burnous traditionnel", "Khomsa en argent", "Henné de Gabès",
            "Chéchia artisanale", "Miel de Tozeur", "Tissage Ghorfia",
            "Couscous artisanal", "Huile d’olive de Matmata", "Bracelets en argent",
            "Tressage de palmier", "Sac en cuir de Douz", "Meloufa de Tataouine",
            "Bakhour de Tozeur"
    };

    private static final String[] DRAWABLES = {
            "product_margoum_tataouine", "product_dattes_tozeur", "product_poterie_gabes",
            "product_burnous_douz", "product_khomsa_argent", "product_henne_gabes",
            "product_chechia_tunis", "product_miel_tozeur", "product_ghorfia_tataouine",
            "product_couscous_gabes", "product_huile_olive_matmata", "product_bracelets_argent",
            "product_tressage_palmier_tozeur", "product_sac_cuir_douz", "product_meloufa_tataouine",
            "product_bakhour_tozeur"
    };

    private ProductImages() {
    }

    public static String[] getLabels() {
        return LABELS.clone();
    }

    public static String valueForLabel(String label) {
        for (int i = 0; i < LABELS.length; i++) {
            if (LABELS[i].equals(label)) {
                return "asset:" + DRAWABLES[i];
            }
        }
        return label == null ? "" : label.trim();
    }

    public static String displayValue(String value) {
        if (value == null) return "";
        for (int i = 0; i < DRAWABLES.length; i++) {
            if (("asset:" + DRAWABLES[i]).equals(value)) {
                return LABELS[i];
            }
        }
        return value;
    }

    public static boolean isCatalogImage(String value) {
        if (value == null) return false;
        for (String drawable : DRAWABLES) {
            if (("asset:" + drawable).equals(value)) return true;
        }
        return false;
    }

    public static int defaultResourceId(String name, String category) {
        String normalized = normalize(name);
        if (normalized.contains("dattes") || normalized.contains("deglet")) return R.drawable.product_dattes_tozeur;
        if (normalized.contains("miel")) return R.drawable.product_miel_tozeur;
        if (normalized.contains("couscous")) return R.drawable.product_couscous_gabes;
        if (normalized.contains("henne")) return R.drawable.product_henne_gabes;
        if (normalized.contains("huile") || normalized.contains("olive")) return R.drawable.product_huile_olive_matmata;
        if (normalized.contains("burnous")) return R.drawable.product_burnous_douz;
        if (normalized.contains("chechia")) return R.drawable.product_chechia_tunis;
        if (normalized.contains("ghorfia")) return R.drawable.product_ghorfia_tataouine;
        if (normalized.contains("khomsa")) return R.drawable.product_khomsa_argent;
        if (normalized.contains("bracelet")) return R.drawable.product_bracelets_argent;
        if (normalized.contains("tressage") || normalized.contains("palmier")) return R.drawable.product_tressage_palmier_tozeur;
        if (normalized.contains("sac") || normalized.contains("cuir")) return R.drawable.product_sac_cuir_douz;
        if (normalized.contains("meloufa")) return R.drawable.product_meloufa_tataouine;
        if (normalized.contains("bakhour")) return R.drawable.product_bakhour_tozeur;
        if (normalized.contains("poterie") || normalized.contains("jarre")) return R.drawable.product_poterie_gabes;
        if (normalized.contains("margoum") || normalized.contains("klim")) return R.drawable.product_margoum_tataouine;

        String normalizedCategory = normalize(category);
        if (normalizedCategory.contains("vetement")) return R.drawable.product_burnous_douz;
        if (normalizedCategory.contains("bijou")) return R.drawable.product_khomsa_argent;
        if (normalizedCategory.contains("poterie")) return R.drawable.product_poterie_gabes;
        if (normalizedCategory.contains("gastronomie") || normalizedCategory.contains("dattes")) {
            return R.drawable.product_dattes_tozeur;
        }
        return R.drawable.product_margoum_tataouine;
    }

    public static void load(Context context, ImageView target, String imageValue, int fallbackResource,
                            String productName, String category) {
        Object source = fallbackResource != 0
                ? fallbackResource : defaultResourceId(productName, category);
        if (imageValue != null && imageValue.startsWith("https://")) {
            source = imageValue;
        } else if (isCatalogImage(imageValue)) {
            String drawableName = imageValue.substring("asset:".length());
            int resourceId = context.getResources().getIdentifier(
                    drawableName, "drawable", context.getPackageName());
            if (resourceId != 0) source = resourceId;
        } else if (fallbackResource == 0) {
            source = defaultResourceId(productName, category);
        }

        int placeholder = defaultResourceId(productName, category);
        Glide.with(context)
                .load(source)
                .centerCrop()
                .placeholder(placeholder)
                .error(placeholder)
                .into(target);
    }

    private static String normalize(String value) {
        if (value == null) return "";
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
