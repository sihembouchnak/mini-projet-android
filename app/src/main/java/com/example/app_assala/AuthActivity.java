package com.example.app_assala;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app_assala.databinding.ActivityAuthBinding;
import com.example.app_assala.firebase.FirebaseManager;
import com.example.app_assala.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AuthActivity extends AppCompatActivity {

    private ActivityAuthBinding binding;
    private String selectedPathway = "client"; // "client", "artisan", "admin"
    private boolean isLoginMode = true; // true = Connexion, false = Inscription
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        setupDropdowns();
        setupPathwayToggle();
        updateUiMode();

        binding.btnSubmitAuth.setOnClickListener(v -> {
            if (isLoginMode) {
                signIn();
            } else {
                createAccount();
            }
        });

        binding.tvModeDemo.setOnClickListener(v -> {
            isLoginMode = !isLoginMode;
            updateUiMode();
        });

        binding.tvForgotPassword.setOnClickListener(v -> sendPasswordReset());

        if (auth.getCurrentUser() != null) {
            checkCurrentSession(auth.getCurrentUser());
        }
    }

    private void setupDropdowns() {
        String[] regions = new String[]{"Tozeur", "Tataouine", "Gabès", "Douz"};
        ArrayAdapter<String> regionAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, regions);
        binding.actvRegion.setAdapter(regionAdapter);
        binding.actvRegion.setText(regions[0], false);

        String[] specialites = new String[]{
                "Poterie & Céramique",
                "Tissage & Margoum",
                "Bijouterie traditionnelle",
                "Travail du Cuir",
                "Produits de la Palme & Dattes",
                "Habits traditionnels",
                "Autre"
        };
        ArrayAdapter<String> specAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, specialites);
        binding.actvSpecialite.setAdapter(specAdapter);
        binding.actvSpecialite.setText(specialites[0], false);
    }

    private void setupPathwayToggle() {
        binding.toggleGroupPathway.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnPathwayClient) {
                selectedPathway = "client";
            } else if (checkedId == R.id.btnPathwayArtisan) {
                selectedPathway = "artisan";
            } else if (checkedId == R.id.btnPathwayAdmin) {
                selectedPathway = "admin";
            }
            isLoginMode = true;
            updateUiMode();
        });
    }

    private void updateUiMode() {
        binding.tilNom.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);
        binding.tvForgotPassword.setVisibility(isLoginMode ? View.VISIBLE : View.GONE);

        if ("admin".equals(selectedPathway)) {
            isLoginMode = true;
            binding.tvSubtitle.setText("Espace d'authentification Administrateur");
            binding.tilNom.setVisibility(View.GONE);
            binding.tilTelephone.setVisibility(View.GONE);
            binding.tilConfirmPassword.setVisibility(View.GONE);
            binding.tilRegion.setVisibility(View.GONE);
            binding.tilSpecialite.setVisibility(View.GONE);
            binding.tilDescription.setVisibility(View.GONE);
            binding.btnSubmitAuth.setText("Se connecter (Admin)");
            binding.tvModeDemo.setVisibility(View.GONE);

        } else if ("artisan".equals(selectedPathway)) {
            binding.tvModeDemo.setVisibility(View.VISIBLE);
            if (isLoginMode) {
                binding.tvSubtitle.setText("Connexion Espace Artisan");
                binding.tilNom.setVisibility(View.GONE);
                binding.tilTelephone.setVisibility(View.GONE);
                binding.tilConfirmPassword.setVisibility(View.GONE);
                binding.tilRegion.setVisibility(View.GONE);
                binding.tilSpecialite.setVisibility(View.GONE);
                binding.tilDescription.setVisibility(View.GONE);
                binding.btnSubmitAuth.setText("Se connecter (Artisan)");
                binding.tvModeDemo.setText("Vous n'avez pas de compte ? Inscription Artisanat");
            } else {
                binding.tvSubtitle.setText("Formulaire d'inscription Artisanat du Sud");
                binding.tilNom.setVisibility(View.VISIBLE);
                binding.tilTelephone.setVisibility(View.VISIBLE);
                binding.tilConfirmPassword.setVisibility(View.VISIBLE);
                binding.tilRegion.setVisibility(View.VISIBLE);
                binding.tilSpecialite.setVisibility(View.VISIBLE);
                binding.tilDescription.setVisibility(View.VISIBLE);
                binding.btnSubmitAuth.setText("S'inscrire comme Artisan");
                binding.tvModeDemo.setText("Vous avez déjà un compte ? Se connecter");
            }

        } else {
            binding.tvModeDemo.setVisibility(View.VISIBLE);
            if (isLoginMode) {
                binding.tvSubtitle.setText("Connexion Espace Client");
                binding.tilNom.setVisibility(View.GONE);
                binding.tilTelephone.setVisibility(View.GONE);
                binding.tilConfirmPassword.setVisibility(View.GONE);
                binding.tilRegion.setVisibility(View.GONE);
                binding.tilSpecialite.setVisibility(View.GONE);
                binding.tilDescription.setVisibility(View.GONE);
                binding.btnSubmitAuth.setText("Se connecter");
                binding.tvModeDemo.setText("Vous n'avez pas de compte ? Créer un compte");
            } else {
                binding.tvSubtitle.setText("Création de compte Client");
                binding.tilNom.setVisibility(View.VISIBLE);
                binding.tilTelephone.setVisibility(View.VISIBLE);
                binding.tilConfirmPassword.setVisibility(View.VISIBLE);
                binding.tilRegion.setVisibility(View.VISIBLE);
                binding.tilSpecialite.setVisibility(View.GONE);
                binding.tilDescription.setVisibility(View.GONE);
                binding.btnSubmitAuth.setText("S'inscrire comme Client");
                binding.tvModeDemo.setText("Vous avez déjà un compte ? Se connecter");
            }
        }
    }

    private void signIn() {
        String email = binding.etEmail.getText() == null
                ? "" : binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText() == null
                ? "" : binding.etPassword.getText().toString();

        if (!validateLoginCredentials(email, password)) {
            return;
        }

        setLoading(true);
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful() || task.getResult() == null
                            || task.getResult().getUser() == null) {
                        setLoading(false);
                        showAuthError(task.getException());
                        return;
                    }
                    verifyAndRouteUser(task.getResult().getUser());
                });
    }

    private void createAccount() {
        String nom = binding.etNom.getText() == null
                ? "" : binding.etNom.getText().toString().trim();
        String email = binding.etEmail.getText() == null
                ? "" : binding.etEmail.getText().toString().trim();
        String telephone = binding.etTelephone.getText() == null
                ? "" : binding.etTelephone.getText().toString().trim();
        String password = binding.etPassword.getText() == null
                ? "" : binding.etPassword.getText().toString();
        String confirmPassword = binding.etConfirmPassword.getText() == null
                ? "" : binding.etConfirmPassword.getText().toString();
        String region = binding.actvRegion.getText() == null
                ? "" : binding.actvRegion.getText().toString().trim();
        String specialite = binding.actvSpecialite.getText() == null
                ? "" : binding.actvSpecialite.getText().toString().trim();
        String description = binding.etDescription.getText() == null
                ? "" : binding.etDescription.getText().toString().trim();

        if (!validateRegistrationCredentials(nom, email, password, confirmPassword)) {
            return;
        }
        if (AdminAccess.isConfiguredAdmin(email)) {
            binding.tilEmail.setError(
                    "Ce compte est réservé à la connexion administrateur. Utilisez l’onglet Admin.");
            return;
        }

        setLoading(true);

        final String targetRole = "artisan".equals(selectedPathway) ? "artisan" : "client";
        final String accountStatus = "artisan".equals(targetRole)
                ? "En attente de validation" : "Actif";

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful() || task.getResult() == null
                            || task.getResult().getUser() == null) {
                        Exception ex = task.getException();
                        if (ex instanceof FirebaseAuthUserCollisionException
                                || (ex != null && ex.getMessage() != null
                                && ex.getMessage().toLowerCase(Locale.ROOT).contains("already in use"))) {
                            setLoading(false);
                            Toast.makeText(this,
                                    "Cette adresse e-mail est déjà inscrite. Connectez-vous avec votre compte.",
                                    Toast.LENGTH_LONG).show();
                            isLoginMode = true;
                            updateUiMode();
                        } else {
                            setLoading(false);
                            showAuthError(ex);
                        }
                        return;
                    }

                    FirebaseUser firebaseUser = task.getResult().getUser();
                    saveProfileAndNavigate(firebaseUser, nom, targetRole, telephone, region, specialite, description, accountStatus);
                });
    }

    private void saveProfileAndNavigate(FirebaseUser firebaseUser, String nom, String targetRole,
                                        String telephone, String region, String specialite, String description, String accountStatus) {
        User profile = new User(
                firebaseUser.getUid(),
                nom.isEmpty() ? "Utilisateur Asala" : nom,
                firebaseUser.getEmail(),
                targetRole,
                telephone,
                region,
                "",
                false,
                specialite,
                description
        );

        FirebaseManager.getInstance().setCurrentUser(profile);
        String welcomeMessage;
        if ("admin".equals(targetRole)) {
            welcomeMessage = "Connexion administrateur réussie. Bienvenue " + profile.getNom() + " sur Asala.";
        } else if ("artisan".equals(targetRole)) {
            welcomeMessage = "Compte artisan créé avec succès. Bienvenue " + profile.getNom() + " sur Asala.";
        } else {
            welcomeMessage = "Bienvenue " + profile.getNom() + " sur Asala !";
        }
        saveProfileAndOpenMarketplace(profile, accountStatus, welcomeMessage);
    }

    private void saveProfileAndOpenMarketplace(User profile, String accountStatus,
                                               String welcomeMessage) {
        setLoading(true);
        firestore.collection("Users").document(profile.getUid())
                .set(new UserProfile(profile, accountStatus).toMap(), SetOptions.merge())
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful()) {
                        FirebaseManager.getInstance().setCurrentUser(null);
                        setLoading(false);
                        isLoginMode = true;
                        updateUiMode();
                        showAuthError(task.getException());
                        return;
                    }
                    setLoading(false);
                    Toast.makeText(this, welcomeMessage, Toast.LENGTH_LONG).show();
                    if ("artisan".equals(profile.getRole())
                            && "En attente de validation".equals(accountStatus)) {
                        FirebaseManager.getInstance().setCurrentUser(null);
                        auth.signOut();
                        isLoginMode = true;
                        updateUiMode();
                        binding.tvSubtitle.setText("Votre inscription artisan est en attente de validation");
                        binding.etPassword.setText("");
                        return;
                    }
                    navigateByRole(profile.getRole());
                });
    }

    private void sendPasswordReset() {
        String email = binding.etEmail.getText() == null
                ? "" : binding.etEmail.getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Saisissez votre adresse e-mail pour recevoir le lien.");
            binding.etEmail.requestFocus();
            return;
        }
        binding.tilEmail.setError(null);
        setLoading(true);
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> {
                    setLoading(false);
                    Toast.makeText(this,
                            "Un lien de réinitialisation a été envoyé à " + email,
                            Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(this, error -> {
                    setLoading(false);
                    showAuthError(error);
                });
    }

    private boolean validateLoginCredentials(String email, String password) {
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Saisissez une adresse e-mail valide.");
            return false;
        }
        binding.tilEmail.setError(null);

        if (password.isEmpty()) {
            binding.tilPassword.setError("Saisissez votre mot de passe.");
            return false;
        }
        binding.tilPassword.setError(null);
        return true;
    }

    private boolean validateRegistrationCredentials(String nom, String email, String password, String confirmPassword) {
        if (nom.isEmpty()) {
            binding.tilNom.setError("Saisissez votre nom et prénom.");
            return false;
        }
        binding.tilNom.setError(null);

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Saisissez une adresse e-mail valide.");
            return false;
        }
        binding.tilEmail.setError(null);

        if (password.length() < 6) {
            binding.tilPassword.setError("Le mot de passe doit contenir au moins 6 caractères.");
            return false;
        }
        binding.tilPassword.setError(null);

        if (!password.equals(confirmPassword)) {
            binding.tilConfirmPassword.setError("Les mots de passe ne correspondent pas.");
            return false;
        }
        binding.tilConfirmPassword.setError(null);

        return true;
    }

    private void checkCurrentSession(FirebaseUser firebaseUser) {
        if (firebaseUser == null) {
            return;
        }
        setLoading(true);
        verifyAndRouteUser(firebaseUser);
    }

    private void verifyAndRouteUser(FirebaseUser firebaseUser) {
        if (AdminAccess.isConfiguredAdmin(firebaseUser.getEmail())) {
            promoteConfiguredAdmin(firebaseUser);
            return;
        }
        if ("admin".equals(selectedPathway)) {
            rejectAdminAccess();
            return;
        }
        firestore.collection("Users").document(firebaseUser.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.exists()) {
                        recoverMissingProfile(firebaseUser);
                        return;
                    }
                    User profile = snapshot.toObject(User.class);
                    String status = snapshot.getString("statutCompte");
                    if (profile != null && "artisan".equals(profile.getRole())
                            && "En attente de validation".equals(status)) {
                        rejectSession("Votre compte artisan est en attente de validation par l'administrateur.");
                        return;
                    }
                    if ("Bloqué".equals(status) || "Supprimé".equals(status)) {
                        rejectSession("Ce compte est suspendu ou supprimé. Contactez l’administration.");
                        return;
                    }
                    if (profile != null
                            && ("client".equals(selectedPathway) || "artisan".equals(selectedPathway))
                            && !selectedPathway.equalsIgnoreCase(profile.getRole())) {
                        rejectSession("Ce compte appartient à un autre espace. "
                                + "Sélectionnez l’onglet correspondant à votre rôle.");
                        return;
                    }
                    if (!AccountProfilePolicy.canAccessNonAdminProfile(
                            firebaseUser.getUid(), firebaseUser.getEmail(), profile, status)) {
                        rejectSession("Le profil de ce compte est incomplet ou invalide. Contactez l’administration.");
                        return;
                    }
                    FirebaseManager.getInstance().setCurrentUser(profile);
                    setLoading(false);
                    navigateByRole(profile.getRole());
                })
                .addOnFailureListener(this, error -> {
                    FirebaseManager.getInstance().setCurrentUser(null);
                    auth.signOut();
                    setLoading(false);
                    showAuthError(error);
                });
    }

    private void recoverMissingProfile(FirebaseUser firebaseUser) {
        String role = "artisan".equals(selectedPathway) ? "artisan" : "client";
        String status = "artisan".equals(role) ? "En attente de validation" : "Actif";
        User recoveredProfile = new User(
                firebaseUser.getUid(),
                "Utilisateur Asala",
                firebaseUser.getEmail(),
                role,
                "",
                "Tataouine",
                "",
                false
        );
        saveProfileAndOpenMarketplace(recoveredProfile, status,
                "Profil utilisateur créé. Bienvenue sur Asala.");
    }

    private void promoteConfiguredAdmin(FirebaseUser firebaseUser) {
        if (firebaseUser == null || !AdminAccess.isConfiguredAdmin(firebaseUser.getEmail())) {
            rejectAdminAccess();
            return;
        }

        firebaseUser.reload().addOnCompleteListener(this, reloadTask -> {
            FirebaseUser refreshedUser = auth.getCurrentUser();
            if (!reloadTask.isSuccessful() || refreshedUser == null
                    || !AdminAccess.isConfiguredAdmin(refreshedUser.getEmail())) {
                FirebaseManager.getInstance().setCurrentUser(null);
                auth.signOut();
                setLoading(false);
                showAuthError(reloadTask.getException());
                return;
            }
            if (!refreshedUser.isEmailVerified()) {
                refreshedUser.sendEmailVerification().addOnCompleteListener(this, verificationTask -> {
                    FirebaseManager.getInstance().setCurrentUser(null);
                    auth.signOut();
                    setLoading(false);
                    if (verificationTask.isSuccessful()) {
                        Toast.makeText(this,
                                "Vérifiez votre adresse e-mail avant d’accéder à l’administration. "
                                        + "Un lien de vérification vient de vous être envoyé.",
                                Toast.LENGTH_LONG).show();
                    } else {
                        showAuthError(verificationTask.getException());
                    }
                });
                return;
            }
            refreshedUser.getIdToken(true).addOnCompleteListener(this, tokenTask -> {
                if (!tokenTask.isSuccessful()) {
                    FirebaseManager.getInstance().setCurrentUser(null);
                    auth.signOut();
                    setLoading(false);
                    showAuthError(tokenTask.getException());
                    return;
                }
                openAdminDashboard(refreshedUser);
            });
        });
    }

    private void openAdminDashboard(FirebaseUser firebaseUser) {
        User adminProfile = new User(
                firebaseUser.getUid(),
                "Administrateur Asala",
                firebaseUser.getEmail(),
                "admin",
                "",
                "Tataouine",
                "",
                false
        );

        FirebaseManager.getInstance().setCurrentUser(adminProfile);
        saveProfileAndOpenMarketplace(adminProfile, "Actif", "Connexion administrateur réussie.");
    }

    private void rejectSession(String message) {
        FirebaseManager.getInstance().setCurrentUser(null);
        auth.signOut();
        setLoading(false);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void rejectAdminAccess() {
        rejectSession("Accès réservé au compte administrateur autorisé.");
    }

    private void setLoading(boolean loading) {
        binding.btnSubmitAuth.setEnabled(!loading);
        binding.tvModeDemo.setEnabled(!loading);
        binding.tvForgotPassword.setEnabled(!loading);
        binding.toggleGroupPathway.setEnabled(!loading);
    }

    private void showAuthError(Exception error) {
        String message = getReadableAuthErrorMessage(error);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private String getReadableAuthErrorMessage(Exception error) {
        if (error == null) {
            return "Une erreur est survenue. Vérifiez la connexion et réessayez.";
        }

        if (error instanceof FirebaseFirestoreException
                && ((FirebaseFirestoreException) error).getCode()
                == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            return "Accès refusé par Firebase. Vérifiez que les règles sont déployées "
                    + "et que vous utilisez le compte administrateur autorisé.";
        }

        if (error instanceof FirebaseAuthException) {
            String errorCode = ((FirebaseAuthException) error).getErrorCode();
            if (errorCode != null) {
                switch (errorCode) {
                    case "ERROR_EMAIL_ALREADY_IN_USE":
                    case "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL":
                        return "Cette adresse e-mail est déjà utilisée par un autre compte.";
                    case "ERROR_WRONG_PASSWORD":
                    case "ERROR_INVALID_CREDENTIAL":
                    case "INVALID_LOGIN_CREDENTIALS":
                    case "ERROR_USER_NOT_FOUND":
                        return "Adresse e-mail ou mot de passe incorrect.";
                    case "ERROR_INVALID_EMAIL":
                        return "L'adresse e-mail n'est pas valide.";
                    case "ERROR_USER_DISABLED":
                        return "Ce compte a été désactivé.";
                    case "ERROR_TOO_MANY_REQUESTS":
                        return "Trop de tentatives infructueuses. Veuillez réessayer plus tard.";
                    case "ERROR_WEAK_PASSWORD":
                        return "Le mot de passe doit contenir au moins 6 caractères.";
                }
            }
        }

        String rawMsg = error.getMessage();
        if (rawMsg != null) {
            String lower = rawMsg.toLowerCase(Locale.ROOT);
            if (lower.contains("already in use") || lower.contains("email-already-in-use") || lower.contains("email_already_in_use")) {
                return "Cette adresse e-mail est déjà utilisée par un autre compte.";
            } else if (lower.contains("user not found") || lower.contains("no user record") || lower.contains("user-not-found") || lower.contains("user_not_found")) {
                return "Aucun compte ne correspond à cette adresse e-mail.";
            } else if (lower.contains("wrong password") || lower.contains("invalid credential") || lower.contains("invalid-credential") || lower.contains("invalid_credential") || lower.contains("invalid_login_credentials") || lower.contains("invalid password")) {
                return "Adresse e-mail ou mot de passe incorrect.";
            } else if (lower.contains("badly formatted") || lower.contains("invalid email") || lower.contains("invalid-email") || lower.contains("invalid_email")) {
                return "L'adresse e-mail n'est pas valide.";
            } else if (lower.contains("network error") || lower.contains("network-request-failed") || lower.contains("unreachable host")) {
                return "Erreur réseau. Veuillez vérifier votre connexion Internet.";
            } else if (lower.contains("too many requests") || lower.contains("too-many-requests")) {
                return "Trop de tentatives. Veuillez réessayer plus tard.";
            } else if (lower.contains("blocked") || lower.contains("unusual activity")) {
                return "Firebase a temporairement bloqué les requêtes depuis cet appareil "
                        + "pour activité inhabituelle. Réessayez plus tard ou utilisez un autre réseau.";
            }
            return rawMsg;
        }

        return "Une erreur est survenue. Vérifiez la connexion et réessayez.";
    }

    private void navigateByRole(String role) {
        Intent intent;
        if ("admin".equals(role)) {
            intent = new Intent(this, AdminDashboardActivity.class);
        } else if ("artisan".equals(role)) {
            intent = new Intent(this, ArtisanDashboardActivity.class);
        } else {
            intent = new Intent(this, MarketplaceActivity.class);
        }
        startActivity(intent);
        finish();
    }

    private static final class UserProfile {
        private final User user;
        private final String status;

        private UserProfile(User user, String status) {
            this.user = user;
            this.status = status;
        }

        private Map<String, Object> toMap() {
            Map<String, Object> data = new HashMap<>();
            data.put("uid", user.getUid());
            data.put("nom", user.getNom());
            data.put("email", user.getEmail());
            data.put("role", user.getRole());
            data.put("telephone", user.getTelephone());
            data.put("region", user.getRegion());
            data.put("photoUrl", user.getPhotoUrl());
            data.put("verifiedArtisan", user.isVerifiedArtisan());
            if (user.getSpecialite() != null && !user.getSpecialite().isEmpty()) {
                data.put("specialite", user.getSpecialite());
            }
            if (user.getDescription() != null && !user.getDescription().isEmpty()) {
                data.put("description", user.getDescription());
            }
            data.put("statutCompte", status);
            return data;
        }
    }
}
