/*
 * Projet      : MyRecipe
 * Fichier     : LoginActivity.java
 * Description : Écran de connexion (e-mail, mot de passe, rôle)
 * Responsable :
 *   - MOUISSI Charifa
 */
package com.emsi.myrecipe;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail;
    private EditText edtPassword;
    private CheckBox chkRemember;
    private boolean passwordVisible = false;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        databaseHelper = new DatabaseHelper(this);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        chkRemember = findViewById(R.id.chkRemember);
        View btnLogin = findViewById(R.id.btnLogin);
        TextView txtRegister = findViewById(R.id.txtRegister);
        View btnVisitor = findViewById(R.id.btnVisitor);
        ImageView imgToggle = findViewById(R.id.imgTogglePassword);

        // Icône "œil" : afficher / masquer le mot de passe
        imgToggle.setOnClickListener(v -> {
            passwordVisible = !passwordVisible;
            if (passwordVisible) {
                edtPassword.setInputType(InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                imgToggle.setImageResource(R.drawable.ic_visibility);
            } else {
                edtPassword.setInputType(InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                imgToggle.setImageResource(R.drawable.ic_visibility_off);
            }
            edtPassword.setSelection(edtPassword.getText().length());
        });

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

            // Vérification dans la base : e-mail + mot de passe
            Cursor c = databaseHelper.connecter(email, pwd);
            if (!c.moveToFirst()) {
                c.close();
                Toast.makeText(this, R.string.msg_login_failed, Toast.LENGTH_SHORT).show();
                return;
            }
            String name = c.getString(c.getColumnIndexOrThrow("name"));
            String roleInDb = c.getString(c.getColumnIndexOrThrow("role"));
            c.close();

            // Le rôle est celui du compte : l'admin arrive sur son espace, l'utilisateur sur l'accueil
            String role = roleInDb;

            RecipeData.currentUser = name;
            RecipeData.currentRole = role;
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

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
