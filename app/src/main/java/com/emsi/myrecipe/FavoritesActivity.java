/*
 * Projet      : MyRecipe
 * Fichier     : FavoritesActivity.java
 * Description : Liste des recettes favorites (sélection multiple et retrait)
 * Responsable :
 *   - MISKY Yahya
 */
package com.emsi.myrecipe;

import android.content.Intent;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;

public class FavoritesActivity extends AppCompatActivity {

    private ListView listFav;
    private TextView txtEmpty;
    private ArrayList<Recipe> favorites = new ArrayList<>();
    private ArrayList<String> labels = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle(R.string.title_favorites);
            bar.setDisplayHomeAsUpEnabled(true);
        }

        listFav = findViewById(R.id.listFav);
        txtEmpty = findViewById(R.id.txtEmpty);
        Button btnRemove = findViewById(R.id.btnRemove);

        listFav.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_multiple_choice, labels);
        listFav.setAdapter(adapter);

        // Un clic coche/décoche ; un appui long ouvre les détails
        listFav.setOnItemLongClickListener((parent, view, position, id) -> {
            Recipe r = favorites.get(position);
            Intent intent = new Intent(FavoritesActivity.this, RecipeDetailsActivity.class);
            intent.putExtra("recipe_id", r.getId());
            intent.putExtra("recipe_title", r.getTitle());
            startActivity(intent);
            return true;
        });

        btnRemove.setOnClickListener(v -> {
            SparseBooleanArray selected = listFav.getCheckedItemPositions();
            ArrayList<Integer> toRemove = new ArrayList<>();
            for (int i = 0; i < favorites.size(); i++) {
                if (selected.get(i)) {
                    toRemove.add(favorites.get(i).getId());
                }
            }
            if (toRemove.isEmpty()) {
                Toast.makeText(this, R.string.msg_nothing_selected, Toast.LENGTH_SHORT).show();
                return;
            }
            for (Integer id : toRemove) {
                RecipeData.favoriteIds.remove(id);
            }
            Toast.makeText(this, R.string.msg_favorites_removed, Toast.LENGTH_SHORT).show();
            refreshList();
        });
    }

    private void refreshList() {
        favorites.clear();
        favorites.addAll(RecipeData.favoriteRecipes());
        labels.clear();
        for (Recipe r : favorites) {
            labels.add(r.getTitle() + "  •  " + r.getCategory());
        }
        listFav.clearChoices();
        adapter.notifyDataSetChanged();

        if (favorites.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
        } else {
            txtEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
