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
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;

public class AdminActivity extends AppCompatActivity {

    private Spinner spSection;
    private ListView listAdmin;
    private LinearLayout layoutAdd;
    private EditText edtInput;
    private Button btnAddItem;

    private ArrayList<String> labels = new ArrayList<>();
    private ArrayList<Integer> recipeIds = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    // Position de la catégorie en cours de modification (-1 = mode ajout)
    private int editIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!RecipeData.isAdmin()) {
            Toast.makeText(this, R.string.msg_admin_only, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_admin);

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

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels);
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

        listAdmin.setOnItemClickListener((parent, view, position, id) -> onItemTapped(position));

        btnAddItem.setOnClickListener(v -> saveItem());
    }

    // Section affichée : 0 = recettes, 1 = utilisateurs, 2 = catégories
    private int section() {
        return spSection.getSelectedItemPosition();
    }

    private void resetForm() {
        editIndex = -1;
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
        labels.clear();
        recipeIds.clear();

        if (section == 0) {
            for (Recipe r : RecipeData.recipes) {
                labels.add(r.getTitle() + "  (" + r.getAuthor() + ")");
                recipeIds.add(r.getId());
            }
        } else if (section == 1) {
            labels.addAll(RecipeData.users);
        } else {
            labels.addAll(RecipeData.categories);
        }
        adapter.notifyDataSetChanged();

        if (section == 0) {
            layoutAdd.setVisibility(View.GONE);
        } else {
            layoutAdd.setVisibility(View.VISIBLE);
        }
    }

    private void onItemTapped(int position) {
        if (section() == 1) {
            // Utilisateurs : ajout (formulaire) ou suppression
            confirmDelete(position);
            return;
        }
        // Recettes et catégories : modifier ou supprimer
        String[] actions = {"Modifier", "Supprimer"};
        new AlertDialog.Builder(this)
                .setTitle(labels.get(position))
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        startEdit(position);
                    } else {
                        confirmDelete(position);
                    }
                })
                .show();
    }

    private void startEdit(int position) {
        if (section() == 0) {
            Intent intent = new Intent(AdminActivity.this, AddRecipeActivity.class);
            intent.putExtra("recipe_id", recipeIds.get(position));
            startActivity(intent);
        } else {
            editIndex = position;
            edtInput.setText(labels.get(position));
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
            if (RecipeData.users.contains(name)) {
                edtInput.setError(getString(R.string.error_user_exists));
                return;
            }
            RecipeData.users.add(name);
            Toast.makeText(this, R.string.msg_user_added, Toast.LENGTH_SHORT).show();
        } else {
            if (name.isEmpty()) {
                edtInput.setError(getString(R.string.error_category_name));
                return;
            }
            boolean sameName = editIndex >= 0 && RecipeData.categories.get(editIndex).equals(name);
            if (RecipeData.categories.contains(name) && !sameName) {
                edtInput.setError(getString(R.string.error_category_exists));
                return;
            }
            if (editIndex >= 0) {
                String oldName = RecipeData.categories.get(editIndex);
                RecipeData.categories.set(editIndex, name);
                for (Recipe r : RecipeData.recipes) {
                    if (r.getCategory().equals(oldName)) {
                        r.setCategory(name);
                    }
                }
                Toast.makeText(this, R.string.msg_category_renamed, Toast.LENGTH_SHORT).show();
            } else {
                RecipeData.categories.add(name);
                Toast.makeText(this, R.string.msg_category_added, Toast.LENGTH_SHORT).show();
            }
        }
        resetForm();
        refreshList();
    }

    private void confirmDelete(int position) {
        int section = section();
        String item = labels.get(position);

        if (section == 1 && (item.equals("admin") || item.equals(RecipeData.currentUser))) {
            Toast.makeText(this, R.string.msg_cannot_delete_user, Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_admin_delete_message, item))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (section == 0) {
                        RecipeData.deleteRecipe(recipeIds.get(position));
                    } else if (section == 1) {
                        RecipeData.users.remove(item);
                    } else {
                        RecipeData.categories.remove(item);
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
}
