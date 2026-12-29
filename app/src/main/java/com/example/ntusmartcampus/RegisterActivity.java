package com.example.ntusmartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private EditText etFullName, etEmail, etPassword;
    private RadioButton radioStudent, radioStaff;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        radioStudent = findViewById(R.id.radioStudent);
        radioStaff = findViewById(R.id.radioStaff);

        Button btnRegister = findViewById(R.id.btnRegister);
        TextView txtBack = findViewById(R.id.txtBackToLogin);

        btnRegister.setOnClickListener(v -> registerUser());

        txtBack.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString().trim();
        String role = radioStaff.isChecked() ? "Staff" : "Student";

        if (fullName.isEmpty()) {
            etFullName.setError("Enter full name");
            etFullName.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError("Enter email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if ("Student".equals(role) && !email.endsWith("@my.ntu.ac.uk")) {
            etEmail.setError("Students must register with @my.ntu.ac.uk");
            etEmail.requestFocus();
            return;
        }

        if ("Staff".equals(role) && !email.endsWith("@ntu.ac.uk")) {
            etEmail.setError("Staff must register with @ntu.ac.uk");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Enter password");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 8) {
            etPassword.setError("Password must be at least 8 characters");
            etPassword.requestFocus();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser firebaseUser = mAuth.getCurrentUser();

                            if (firebaseUser == null) {
                                Toast.makeText(RegisterActivity.this,
                                        "Registered but user is null. Please login.",
                                        Toast.LENGTH_LONG).show();
                                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                finish();
                                return;
                            }

                            saveUserProfile(firebaseUser.getUid(), fullName, email, role);
                        } else {
                            Toast.makeText(RegisterActivity.this,
                                    "Register failed: " +
                                            (task.getException() != null ? task.getException().getMessage() : ""),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveUserProfile(String uid, String fullName, String email, String role) {
        Map<String, Object> data = new HashMap<>();
        data.put("fullName", fullName);
        data.put("email", email);
        data.put("role", role);

        db.collection("users")
                .document(uid)
                .set(data)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(RegisterActivity.this,
                            "Account created. Please login.",
                            Toast.LENGTH_SHORT).show();

                    mAuth.signOut();

                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(RegisterActivity.this,
                            "Auth saved, but Firestore failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();

                    mAuth.signOut();
                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    finish();
                });
    }
}