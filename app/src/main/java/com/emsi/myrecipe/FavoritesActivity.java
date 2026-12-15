/*
 * Projet      : MyRecipe
 * Fichier     : FavoritesActivity.java
 * Description : Liste des recettes favorites (sélection multiple et retrait)
 * Responsable :
 *   - MISKY Yahya
 */
package com.emsi.myrecipe;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;

public class FavoritesActivity extends AppCompatActivity {

    private ListView listFav;
    private TextView txtEmpty;
    private DatabaseHelper databaseHelper;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);
        databaseHelper = new DatabaseHelper(this);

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
        adapter = new SimpleCursorAdapter(this,
                android.R.layout.simple_list_item_multiple_choice,
                null, new String[]{"label"}, new int[]{android.R.id.text1}, 0);
        listFav.setAdapter(adapter);

        // Un clic coche/décoche ; un appui long ouvre les détails
        listFav.setOnItemLongClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            Intent intent = new Intent(FavoritesActivity.this, RecipeDetailsActivity.class);
            intent.putExtra("recipe_id", (int) id);
            intent.putExtra("recipe_title", c.getString(c.getColumnIndexOrThrow("title")));
            startActivity(intent);
            return true;
        });

        btnRemove.setOnClickListener(v -> {
            SparseBooleanArray selected = listFav.getCheckedItemPositions();
            ArrayList<Integer> toRemove = new ArrayList<>();
            for (int i = 0; i < listFav.getCount(); i++) {
                if (selected.get(i)) {
                    Cursor c = (Cursor) listFav.getItemAtPosition(i);
                    toRemove.add(c.getInt(c.getColumnIndexOrThrow("_id")));
                }
            }
            if (toRemove.isEmpty()) {
                Toast.makeText(this, R.string.msg_nothing_selected, Toast.LENGTH_SHORT).show();
                return;
            }
            for (Integer id : toRemove) {
                databaseHelper.retirerFavori(RecipeData.currentUser, id);
            }
            Toast.makeText(this, R.string.msg_favorites_removed, Toast.LENGTH_SHORT).show();
            refreshList();
        });
    }

    private void refreshList() {
        listFav.clearChoices();
        adapter.changeCursor(databaseHelper.afficherFavoris(RecipeData.currentUser));

        if (adapter.getCount() == 0) {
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
    protected void onDestroy() {
        if (adapter != null) adapter.changeCursor(null);
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
