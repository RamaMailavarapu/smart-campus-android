package com.example.ntusmartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private EditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> loginUser());

        findViewById(R.id.txtRegister).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            loadUserRoleAndGo(currentUser);
        }
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Enter NTU email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        boolean validStudent = email.endsWith("@my.ntu.ac.uk");
        boolean validStaff = email.endsWith("@ntu.ac.uk");

        if (!validStudent && !validStaff) {
            etEmail.setError("Use @my.ntu.ac.uk or @ntu.ac.uk");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Enter password");
            etPassword.requestFocus();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();

                            if (user != null) {
                                loadUserRoleAndGo(user);
                            }
                        } else {
                            Toast.makeText(LoginActivity.this,
                                    "Login failed: " +
                                            (task.getException() != null ? task.getException().getMessage() : ""),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void loadUserRoleAndGo(FirebaseUser user) {
        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener((DocumentSnapshot documentSnapshot) -> {
                    String role = "Student";

                    if (documentSnapshot.exists()) {
                        String storedRole = documentSnapshot.getString("role");
                        if (storedRole != null && !storedRole.trim().isEmpty()) {
                            role = storedRole;
                        }
                    }

                    String email = user.getEmail() != null ? user.getEmail().toLowerCase() : "";

                    boolean studentValid = "Student".equalsIgnoreCase(role) && email.endsWith("@my.ntu.ac.uk");
                    boolean staffValid = "Staff".equalsIgnoreCase(role) && email.endsWith("@ntu.ac.uk");

                    if (!studentValid && !staffValid) {
                        mAuth.signOut();
                        Toast.makeText(LoginActivity.this,
                                "Email domain does not match your role",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.putExtra("user_email", user.getEmail());
                    intent.putExtra("user_role", role);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(LoginActivity.this,
                                "Failed to load user profile",
                                Toast.LENGTH_SHORT).show());
    }
}