/*
 * Projet      : MyRecipe
 * Fichier     : AdminActivity.java
 * Description : Espace administrateur : gérer recettes, utilisateurs et catégories
 * Responsables :
 *   - EL mehdi Aya
 *   - MOUISSI Charifa
 */
package com.emsi.myrecipe;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;


public class AdminActivity extends AppCompatActivity {

    private Spinner spSection;
    private ListView listAdmin;
    private LinearLayout layoutAdd;
    private EditText edtInput;
    private Button btnAddItem;

    private DatabaseHelper databaseHelper;
    private SimpleCursorAdapter adapter;

    // Identifiant de la catégorie en cours de modification (-1 = mode ajout)
    private int editId = -1;
    private String editOldName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!RecipeData.isAdmin()) {
            Toast.makeText(this, R.string.msg_admin_only, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_admin);
        databaseHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle(R.string.title_admin);
            bar.setSubtitle(getString(R.string.hello_user, RecipeData.currentUser));
        }

        spSection = findViewById(R.id.spSection);
        listAdmin = findViewById(R.id.listAdmin);
        layoutAdd = findViewById(R.id.layoutAdd);
        edtInput = findViewById(R.id.edtInput);
        btnAddItem = findViewById(R.id.btnAddItem);

        String[] sections = {"Recettes", "Utilisateurs", "Catégories"};
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, sections);
        spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSection.setAdapter(spAdapter);

        adapter = new SimpleCursorAdapter(this, android.R.layout.simple_list_item_1,
                null, new String[]{"label"}, new int[]{android.R.id.text1}, 0);
        listAdmin.setAdapter(adapter);

        spSection.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                resetForm();
                refreshList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        listAdmin.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            onItemTapped(id, c.getString(c.getColumnIndexOrThrow("label")));
        });

        btnAddItem.setOnClickListener(v -> saveItem());
    }

    // Section affichée : 0 = recettes, 1 = utilisateurs, 2 = catégories
    private int section() {
        return spSection.getSelectedItemPosition();
    }

    private void resetForm() {
        editId = -1;
        editOldName = "";
        edtInput.setText("");
        edtInput.setError(null);
        btnAddItem.setText(R.string.btn_add);
        if (section() == 1) {
            edtInput.setHint(R.string.hint_new_user);
        } else {
            edtInput.setHint(R.string.hint_new_category);
        }
    }

    private void refreshList() {
        int section = section();
        Cursor cursor;
        if (section == 0) {
            cursor = databaseHelper.toutesLesRecettes();
        } else if (section == 1) {
            cursor = databaseHelper.afficherUtilisateurs();
        } else {
            cursor = databaseHelper.afficherCategories();
        }
        adapter.changeCursor(cursor);

        if (section == 0) {
            layoutAdd.setVisibility(View.GONE);
        } else {
            layoutAdd.setVisibility(View.VISIBLE);
        }
    }

    private void onItemTapped(long id, String label) {
        if (section() == 1) {
            // Utilisateurs : ajout (formulaire) ou suppression
            confirmDelete(id, label);
            return;
        }
        // Recettes et catégories : modifier ou supprimer
        String[] actions = {"Modifier", "Supprimer"};
        new AlertDialog.Builder(this)
                .setTitle(label)
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        startEdit(id, label);
                    } else {
                        confirmDelete(id, label);
                    }
                })
                .show();
    }

    private void startEdit(long id, String label) {
        if (section() == 0) {
            Intent intent = new Intent(AdminActivity.this, AddRecipeActivity.class);
            intent.putExtra("recipe_id", (int) id);
            startActivity(intent);
        } else {
            editId = (int) id;
            editOldName = label;
            edtInput.setText(label);
            edtInput.setSelection(edtInput.getText().length());
            btnAddItem.setText(R.string.btn_save);
        }
    }

    private void saveItem() {
        String name = edtInput.getText().toString().trim();

        if (section() == 1) {
            if (name.isEmpty()) {
                edtInput.setError(getString(R.string.error_user_empty));
                return;
            }
            if (databaseHelper.utilisateurExiste(name)) {
                edtInput.setError(getString(R.string.error_user_exists));
                return;
            }
            // Compte créé par l'admin : e-mail et mot de passe par défaut
            databaseHelper.ajouterUtilisateur(name, name + "@myrecipe.ma", "1234", "USER", "Débutant");
            Toast.makeText(this, R.string.msg_user_added, Toast.LENGTH_SHORT).show();
        } else {
            if (name.isEmpty()) {
                edtInput.setError(getString(R.string.error_category_name));
                return;
            }
            boolean sameName = editId >= 0 && editOldName.equals(name);
            if (databaseHelper.categorieExiste(name) && !sameName) {
                edtInput.setError(getString(R.string.error_category_exists));
                return;
            }
            if (editId >= 0) {
                databaseHelper.renommerCategorie(editId, editOldName, name);
                Toast.makeText(this, R.string.msg_category_renamed, Toast.LENGTH_SHORT).show();
            } else {
                databaseHelper.ajouterCategorie(name);
                Toast.makeText(this, R.string.msg_category_added, Toast.LENGTH_SHORT).show();
            }
        }
        resetForm();
        refreshList();
    }

    private void confirmDelete(long id, String item) {
        int section = section();

        if (section == 1 && (item.equals("admin") || item.equals(RecipeData.currentUser))) {
            Toast.makeText(this, R.string.msg_cannot_delete_user, Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_admin_delete_message, item))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (section == 0) {
                        databaseHelper.supprimerRecette((int) id);
                    } else if (section == 1) {
                        databaseHelper.supprimerUtilisateur((int) id);
                    } else {
                        databaseHelper.supprimerCategorie((int) id);
                    }
                    Toast.makeText(AdminActivity.this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    resetForm();
                    refreshList();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_admin, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_logout_title)
                    .setMessage(R.string.dialog_logout_message)
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        startActivity(new Intent(AdminActivity.this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton(R.string.no, (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Après une modification de recette, on rafraîchit la liste
        if (adapter != null) {
            refreshList();
        }
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) adapter.changeCursor(null);
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
