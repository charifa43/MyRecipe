/*
 * Projet      : MyRecipe
 * Fichier     : RegisterActivity.java
 * Description : Écran d'inscription d'un nouvel utilisateur
 * Responsable :
 *   - MOUISSI Charifa
 */
package com.emsi.myrecipe;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class RegisterActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        databaseHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle(R.string.title_register);
            bar.setDisplayHomeAsUpEnabled(true);
        }

        EditText edtName = findViewById(R.id.edtName);
        EditText edtEmail = findViewById(R.id.edtEmail);
        EditText edtPassword = findViewById(R.id.edtPassword);
        EditText edtConfirm = findViewById(R.id.edtConfirm);
        Spinner spLevel = findViewById(R.id.spLevel);
        CheckBox chkTerms = findViewById(R.id.chkTerms);
        Button btnCreate = findViewById(R.id.btnCreate);

        String[] levels = {"Débutant", "Intermédiaire", "Expert"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, levels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLevel.setAdapter(adapter);

        btnCreate.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String pwd = edtPassword.getText().toString();
            String confirm = edtConfirm.getText().toString();

            if (name.isEmpty()) {
                edtName.setError(getString(R.string.error_name));
                return;
            }
            if (email.isEmpty() || !email.contains("@")) {
                edtEmail.setError(getString(R.string.error_email));
                return;
            }
            if (pwd.length() < 4) {
                edtPassword.setError(getString(R.string.error_password));
                return;
            }
            if (!pwd.equals(confirm)) {
                edtConfirm.setError(getString(R.string.error_confirm));
                return;
            }
            if (!chkTerms.isChecked()) {
                Toast.makeText(this, R.string.error_terms, Toast.LENGTH_SHORT).show();
                return;
            }

            if (databaseHelper.emailExiste(email)) {
                edtEmail.setError(getString(R.string.error_email_exists));
                return;
            }
            if (databaseHelper.utilisateurExiste(name.toLowerCase())) {
                edtName.setError(getString(R.string.error_name_exists));
                return;
            }

            String level = spLevel.getSelectedItem().toString();
            long result = databaseHelper.ajouterUtilisateur(name.toLowerCase(), email, pwd, "USER", level);
            if (result == -1) {
                Toast.makeText(this, R.string.msg_register_failed, Toast.LENGTH_SHORT).show();
                return;
            }
            RecipeData.lastEmail = email;
            Toast.makeText(this, R.string.msg_account_created, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
