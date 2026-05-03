package com.ezshop.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.ezshop.app.R;
import com.ezshop.app.models.User;
import com.ezshop.app.utils.FirebaseHelper;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPhone, etPassword;
    private MaterialButton btnRegister;
    private TextView tvLogin;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        initViews();
        setupListeners();
    }

    private void initViews() {
        etName      = findViewById(R.id.etName);
        etEmail     = findViewById(R.id.etEmail);
        etPhone     = findViewById(R.id.etPhone);
        etPassword  = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin     = findViewById(R.id.tvLogin);
        progressBar = findViewById(R.id.progressBar);
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> attemptRegister());
        tvLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String name     = etName.getText()     != null ? etName.getText().toString().trim()     : "";
        String email    = etEmail.getText()    != null ? etEmail.getText().toString().trim()    : "";
        String phone    = etPhone.getText()    != null ? etPhone.getText().toString().trim()    : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString()        : "";

        if (TextUtils.isEmpty(name))     { etName.setError("Name is required");         return; }
        if (TextUtils.isEmpty(email))    { etEmail.setError("Email is required");        return; }
        if (TextUtils.isEmpty(phone))    { etPhone.setError("Phone is required");        return; }
        if (password.length() < 6)       { etPassword.setError("Min 6 characters");     return; }

        setLoading(true);
        FirebaseHelper.getAuth()
            .createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                String uid = result.getUser().getUid();
                User user = new User(uid, name, email, phone);
                FirebaseHelper.getDb()
                    .collection(FirebaseHelper.COLLECTION_USERS)
                    .document(uid)
                    .set(user)
                    .addOnSuccessListener(a -> {
                        setLoading(false);
                        Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, MainActivity.class));
                        finishAffinity();
                    })
                    .addOnFailureListener(e -> {
                        setLoading(false);
                        Toast.makeText(this, "Error saving user: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
            })
            .addOnFailureListener(e -> {
                setLoading(false);
                Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }
}
