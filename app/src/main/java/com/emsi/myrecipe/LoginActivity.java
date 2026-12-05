/*
 * Projet      : MyRecipe
 * Fichier     : LoginActivity.java
 * Description : Écran de connexion (e-mail, mot de passe, rôle)
 * Responsable :
 *   - MOUISSI Charifa
 */
package com.emsi.myrecipe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail;
    private EditText edtPassword;
    private RadioGroup rgRole;
    private CheckBox chkRemember;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        rgRole = findViewById(R.id.rgRole);
        chkRemember = findViewById(R.id.chkRemember);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView txtRegister = findViewById(R.id.txtRegister);
        Button btnVisitor = findViewById(R.id.btnVisitor);

        // Un visiteur peut consulter, rechercher et voir les détails sans compte
        btnVisitor.setOnClickListener(v -> {
            RecipeData.currentUser = "";
            RecipeData.currentRole = "VISITOR";
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("username", "");
            intent.putExtra("role", "VISITOR");
            startActivity(intent);
            finish();
        });

        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String pwd = edtPassword.getText().toString();

            if (email.isEmpty() || !email.contains("@")) {
                edtEmail.setError(getString(R.string.error_email));
                return;
            }
            if (pwd.length() < 4) {
                edtPassword.setError(getString(R.string.error_password));
                return;
            }

            String role = "USER";
            if (rgRole.getCheckedRadioButtonId() == R.id.rbAdmin) {
                role = "ADMIN";
            }
            String name = email.substring(0, email.indexOf("@"));

            RecipeData.currentUser = name;
            RecipeData.currentRole = role;
            RecipeData.addUserIfAbsent(name);
            if (chkRemember.isChecked()) {
                RecipeData.lastEmail = email;
            }

            // L'administrateur arrive directement sur la page d'administration
            Class<?> target = MainActivity.class;
            if (role.equals("ADMIN")) {
                target = AdminActivity.class;
            }
            Intent intent = new Intent(LoginActivity.this, target);
            intent.putExtra("username", name);
            intent.putExtra("role", role);
            startActivity(intent);
            finish();
        });

        txtRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (edtEmail.getText().toString().isEmpty() && !RecipeData.lastEmail.isEmpty()) {
            edtEmail.setText(RecipeData.lastEmail);
            Toast.makeText(this, R.string.msg_email_prefilled, Toast.LENGTH_SHORT).show();
        }
    }
}
