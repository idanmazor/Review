
package com.example.review;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.security.MessageDigest;

public class LoginActivity extends Activity {

    EditText etLoginEmail, etLoginPassword;
    Button btnLogin;
    TextView tvGoRegister;

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);

        btnLogin = findViewById(R.id.btnLogin);
        tvGoRegister = findViewById(R.id.tvGoRegister);

        preferences = getSharedPreferences(
                "MovieRateUsers", MODE_PRIVATE);

        btnLogin.setOnClickListener(v -> loginUser());

        tvGoRegister.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class);

            startActivity(intent);
        });
    }

    private void loginUser() {

        String email = etLoginEmail.getText()
                .toString().trim().toLowerCase();

        String password = etLoginPassword.getText()
                .toString();

        if (email.isEmpty() || password.isEmpty()) {

            Toast.makeText(this,
                    "נא למלא אימייל וסיסמה",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String savedEmail =
                preferences.getString("email", null);

        String savedSalt =
                preferences.getString("salt", null);

        String savedHash =
                preferences.getString("passwordHash", null);

        if (savedEmail == null ||
                savedSalt == null ||
                savedHash == null) {

            Toast.makeText(this,
                    "לא נמצא משתמש. יש להירשם קודם",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.equals(savedEmail)) {

            Toast.makeText(this,
                    "כתובת האימייל אינה נכונה",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {

            byte[] salt = Base64.decode(
                    savedSalt, Base64.NO_WRAP);

            String enteredHash =
                    RegisterActivity.hashPassword(password, salt);

            if (enteredHash != null &&
                    MessageDigest.isEqual(
                            enteredHash.getBytes(
                                    java.nio.charset.StandardCharsets.UTF_8),
                            savedHash.getBytes(
                                    java.nio.charset.StandardCharsets.UTF_8))) {

                String name = preferences.getString("name", "");

                Toast.makeText(this,
                        "שלום " + name + "! התחברת בהצלחה",
                        Toast.LENGTH_SHORT).show();

                // בהמשך נוסיף מעבר למסך הבית

            } else {

                Toast.makeText(this,
                        "הסיסמה שגויה",
                        Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {

            Toast.makeText(this,
                    "אירעה שגיאה בהתחברות",
                    Toast.LENGTH_SHORT).show();
        }
    }
}