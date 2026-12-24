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
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.WindowCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MyRecipeCycle";

    private EditText edtSearch;
    private GridLayout gridCategories;
    private ListView listRecipes;
    private TextView txtEmpty;

    private DatabaseHelper databaseHelper;
    private SimpleCursorAdapter adapter;

    private ArrayList<String> categoryNames = new ArrayList<>();
    // Catégorie sélectionnée ("" = toutes)
    private String selectedCategory = "";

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
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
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
        Button btnAdd = findViewById(R.id.btnAdd);
        listRecipes = findViewById(R.id.listRecipes);

        // En-tête de la liste : pastilles de catégories, bouton Trier, message "vide"
        View header = getLayoutInflater().inflate(R.layout.header_recipes, listRecipes, false);
        listRecipes.addHeaderView(header, null, false);
        gridCategories = header.findViewById(R.id.gridCategories);
        Button btnSort = header.findViewById(R.id.btnSort);
        txtEmpty = header.findViewById(R.id.txtEmpty);

        // Le Cursor (colonnes _id, title, info, image, header) est fourni par refreshList()
        adapter = new SimpleCursorAdapter(this, R.layout.item_recipe_light, null,
                new String[]{"title", "info", "image", "header"},
                new int[]{R.id.txtTitle, R.id.txtInfo, R.id.imgRecipe, R.id.txtHeader}, 0);

        // Ligne-titre de catégorie : on affiche le titre à la place de la carte
        adapter.setViewBinder((view, cursor, columnIndex) -> {
            if (view.getId() == R.id.txtHeader) {
                String h = cursor.getString(columnIndex);
                boolean isHeader = h != null && !h.isEmpty();
                View row = (View) view.getParent();
                ((TextView) view).setText(h);
                view.setVisibility(isHeader ? View.VISIBLE : View.GONE);
                row.findViewById(R.id.cardRecipe).setVisibility(isHeader ? View.GONE : View.VISIBLE);
                return true;
            }
            return false;
        });
        listRecipes.setAdapter(adapter);

        refreshCategories();

        // Recherche en direct + touche "Rechercher" du clavier
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        edtSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                refreshList();
                return true;
            }
            return false;
        });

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
            if (id < 0) return; // en-tête de la liste ou ligne-titre d'une catégorie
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

    // Recharge les catégories et reconstruit les pastilles
    private void refreshCategories() {
        categoryNames.clear();
        categoryNames.addAll(databaseHelper.listeCategories());
        if (!selectedCategory.isEmpty() && !categoryNames.contains(selectedCategory)) {
            selectedCategory = "";
        }
        buildCategoryChips();
    }

    private void buildCategoryChips() {
        gridCategories.removeAllViews();
        addChip(getString(R.string.chip_all), "");
        for (String name : categoryNames) {
            addChip(name, name);
        }
    }

    private void addChip(String text, String value) {
        float density = getResources().getDisplayMetrics().density;
        int margin = (int) (5 * density);

        TextView chip = new TextView(this);
        chip.setText(text);
        chip.setGravity(Gravity.CENTER);
        chip.setTextColor(getColor(R.color.primary_dark));
        chip.setTextSize(14);
        chip.setTypeface(chip.getTypeface(), Typeface.BOLD);
        chip.setBackgroundResource(R.drawable.bg_category_chip);
        chip.setSelected(value.equals(selectedCategory));
        chip.setSingleLine(true);

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED),
                GridLayout.spec(GridLayout.UNDEFINED, 1f));
        lp.width = 0;
        lp.height = (int) (44 * density);
        lp.setMargins(margin, margin, margin, margin);
        chip.setLayoutParams(lp);

        chip.setOnClickListener(v -> {
            selectedCategory = value;
            buildCategoryChips();
            refreshList();
        });
        gridCategories.addView(chip);
    }

    private void refreshList() {
        // Nouvelle requête SELECT -> nouveau Cursor -> changeCursor() (ferme l'ancien)
        Cursor cursor = databaseHelper.rechercherRecettes(edtSearch.getText().toString(),
                selectedCategory, RecipeData.currentUser, RecipeData.isAdmin(), sortMode);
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
