/*
 * Projet      : MyRecipe
 * Fichier     : MainActivity.java
 * Description : Accueil : liste des recettes, recherche, filtre, tri, menu et cycle de vie
 * Responsable :
 *   - MOUISSI Charifa
 */
package com.emsi.myrecipe;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MyRecipeCycle";

    private EditText edtSearch;
    private Spinner spCategory;
    private ListView listRecipes;
    private TextView txtEmpty;

    private DatabaseHelper databaseHelper;
    private SimpleCursorAdapter adapter;

    private ArrayList<String> categoryNames = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;

    // 0 = aucun tri, 1 = par titre, 2 = par temps
    private int sortMode = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // L'administrateur n'a accès qu'à son espace d'administration
        if (RecipeData.isAdmin()) {
            startActivity(new Intent(this, AdminActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        Log.d(TAG, "MainActivity : onCreate()");
        databaseHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle(R.string.app_name);
            if (RecipeData.isVisitor()) {
                bar.setSubtitle(R.string.hello_visitor);
            } else {
                bar.setSubtitle(getString(R.string.hello_user, RecipeData.currentUser));
            }
        }

        edtSearch = findViewById(R.id.edtSearch);
        Button btnSearch = findViewById(R.id.btnSearch);
        Button btnSort = findViewById(R.id.btnSort);
        Button btnAdd = findViewById(R.id.btnAdd);
        spCategory = findViewById(R.id.spCategory);
        listRecipes = findViewById(R.id.listRecipes);
        txtEmpty = findViewById(R.id.txtEmpty);

        // Le Cursor (colonnes _id, title, label) est fourni par refreshList()
        adapter = new SimpleCursorAdapter(this, android.R.layout.simple_list_item_1,
                null, new String[]{"label"}, new int[]{android.R.id.text1}, 0);
        listRecipes.setAdapter(adapter);

        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);
        refreshCategories();

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refreshList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnSearch.setOnClickListener(v -> refreshList());

        btnSort.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, btnSort);
            popup.getMenuInflater().inflate(R.menu.menu_sort, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.sort_title) {
                    sortMode = 1;
                    refreshList();
                    return true;
                } else if (itemId == R.id.sort_time) {
                    sortMode = 2;
                    refreshList();
                    return true;
                } else if (itemId == R.id.sort_none) {
                    sortMode = 0;
                    refreshList();
                    return true;
                }
                return false;
            });
            popup.show();
        });

        btnAdd.setOnClickListener(v -> openAddRecipe());

        listRecipes.setOnItemClickListener((parent, view, position, id) -> {
            if (id < 0) return; // ligne-titre d'une catégorie
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            Intent intent = new Intent(MainActivity.this, RecipeDetailsActivity.class);
            intent.putExtra("recipe_id", (int) id);
            intent.putExtra("recipe_title", c.getString(c.getColumnIndexOrThrow("title")));
            startActivity(intent);
        });
    }

    private void showLoginRequired() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_login_title)
                .setMessage(R.string.dialog_login_message)
                .setPositiveButton(R.string.btn_go_login, (dialog, which) -> {
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void openAddRecipe() {
        if (RecipeData.isVisitor()) {
            showLoginRequired();
            return;
        }
        Intent intent = new Intent(MainActivity.this, AddRecipeActivity.class);
        startActivity(intent);
    }

    private void refreshCategories() {
        String selected = "";
        if (spCategory.getSelectedItem() != null) {
            selected = spCategory.getSelectedItem().toString();
        }
        categoryNames.clear();
        categoryNames.add(getString(R.string.all_categories));
        categoryNames.addAll(databaseHelper.listeCategories());
        categoryAdapter.notifyDataSetChanged();
        int index = categoryNames.indexOf(selected);
        if (index < 0) {
            index = 0;
        }
        spCategory.setSelection(index);
    }

    private void refreshList() {
        String category = "";
        int pos = spCategory.getSelectedItemPosition();
        if (pos > 0 && pos < categoryNames.size()) {
            category = categoryNames.get(pos);
        }

        // Nouvelle requête SELECT -> nouveau Cursor -> changeCursor() (ferme l'ancien)
        Cursor cursor = databaseHelper.rechercherRecettes(edtSearch.getText().toString(),
                category, RecipeData.currentUser, RecipeData.isAdmin(), sortMode);
        adapter.changeCursor(cursor);

        if (adapter.getCount() == 0) {
            txtEmpty.setVisibility(View.VISIBLE);
        } else {
            txtEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        if (RecipeData.isVisitor()) {
            menu.findItem(R.id.action_add).setVisible(false);
            menu.findItem(R.id.action_favorites).setVisible(false);
            menu.findItem(R.id.action_profile).setVisible(false);
            menu.findItem(R.id.action_logout).setTitle(R.string.menu_login);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add) {
            openAddRecipe();
            return true;
        } else if (id == R.id.action_favorites) {
            startActivity(new Intent(this, FavoritesActivity.class));
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            if (RecipeData.isVisitor()) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return true;
            }
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_logout_title)
                    .setMessage(R.string.dialog_logout_message)
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        startActivity(new Intent(MainActivity.this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton(R.string.no, (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ----- Cycle de vie : chaque méthode écrit un message dans Logcat (filtre : MyRecipeCycle) -----

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "MainActivity : onStart()  -> l'écran devient visible");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "MainActivity : onResume() -> l'écran est interactif");
        refreshCategories();
        refreshList();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "MainActivity : onPause()  -> perte du focus");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "MainActivity : onStop()   -> l'écran n'est plus visible");
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) adapter.changeCursor(null);
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
        Log.d(TAG, "MainActivity : onDestroy() -> activité détruite (isChangingConfigurations = "
                + isChangingConfigurations() + ")");
    }
}
