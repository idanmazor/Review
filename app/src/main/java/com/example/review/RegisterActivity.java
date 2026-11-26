
package com.example.review;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Patterns;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Arrays;
import java.security.SecureRandom;

public class RegisterActivity extends Activity {

    EditText etName, etEmail, etPassword, etConfirmPassword;
    Button btnRegister;
    TextView tvGoLogin;

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvGoLogin = findViewById(R.id.tvGoLogin);

        preferences = getSharedPreferences(
                "MovieRateUsers", MODE_PRIVATE);

        btnRegister.setOnClickListener(v -> registerUser());

        tvGoLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    RegisterActivity.this,
                    LoginActivity.class);

            startActivity(intent);
            finish();
        });
    }

    private void registerUser() {

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        if (name.isEmpty() || email.isEmpty() ||
                password.isEmpty() || confirm.isEmpty()) {

            Toast.makeText(this,
                    "נא למלא את כל השדות",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("כתובת אימייל לא תקינה");
            return;
        }

        if (password.length() < 6) {
            etPassword.setError(
                    "הסיסמה חייבת להכיל לפחות 6 תווים");
            return;
        }

        if (!password.equals(confirm)) {
            etConfirmPassword.setError(
                    "הסיסמאות אינן זהות");
            return;
        }

        String savedEmail = preferences.getString("email", "");

        if (email.equalsIgnoreCase(savedEmail)) {
            Toast.makeText(this,
                    "משתמש עם אימייל זה כבר קיים",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        String passwordHash = hashPassword(password, salt);

        if (passwordHash == null) {
            Toast.makeText(this,
                    "אירעה שגיאה בשמירת הסיסמה",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        preferences.edit()
                .putString("name", name)
                .putString("email", email.toLowerCase())
                .putString("salt",
                        Base64.encodeToString(salt, Base64.NO_WRAP))
                .putString("passwordHash", passwordHash)
                .apply();

        Toast.makeText(this,
                "ההרשמה בוצעה בהצלחה!",
                Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(
                RegisterActivity.this,
                LoginActivity.class);

        startActivity(intent);
        finish();
    }

    public static String hashPassword(
            String password, byte[] salt) {

        try {
            char[] chars = password.toCharArray();

            javax.crypto.spec.PBEKeySpec spec =
                    new javax.crypto.spec.PBEKeySpec(
                            chars, salt, 120000, 256);

            byte[] hash = javax.crypto.SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec)
                    .getEncoded();

            spec.clearPassword();
            Arrays.fill(chars, '\0');

            return Base64.encodeToString(
                    hash, Base64.NO_WRAP);

        } catch (Exception e) {
            return null;
        }
    }
}
