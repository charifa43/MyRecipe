/*
 * Projet      : MyRecipe
 * Fichier     : ProfileActivity.java
 * Description : Profil de l'utilisateur : informations, mes recettes, déconnexion
 * Responsable :
 *   - MISKY Yahya
 */
package com.emsi.myrecipe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;

public class ProfileActivity extends AppCompatActivity {

    private TextView txtStats;
    private ListView listMine;
    private ArrayList<Recipe> mine = new ArrayList<>();
    private ArrayList<String> labels = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle(R.string.title_profile);
            bar.setDisplayHomeAsUpEnabled(true);
        }

        TextView txtName = findViewById(R.id.txtName);
        TextView txtEmail = findViewById(R.id.txtEmail);
        TextView txtRole = findViewById(R.id.txtRole);
        txtStats = findViewById(R.id.txtStats);
        Switch swReminder = findViewById(R.id.swReminder);
        Button btnFavorites = findViewById(R.id.btnFavorites);
        Button btnLogout = findViewById(R.id.btnLogout);
        listMine = findViewById(R.id.listMine);

        txtName.setText(RecipeData.currentUser);
        txtEmail.setText(RecipeData.currentUser + "@myrecipe.ma");
        txtRole.setText(RecipeData.currentRole);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels);
        listMine.setAdapter(adapter);

        listMine.setOnItemClickListener((parent, view, position, id) -> {
            Recipe r = mine.get(position);
            Intent intent = new Intent(ProfileActivity.this, RecipeDetailsActivity.class);
            intent.putExtra("recipe_id", r.getId());
            intent.putExtra("recipe_title", r.getTitle());
            startActivity(intent);
        });

        swReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(this, R.string.msg_reminder_on, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, R.string.msg_reminder_off, Toast.LENGTH_SHORT).show();
            }
        });

        btnFavorites.setOnClickListener(v -> startActivity(new Intent(this, FavoritesActivity.class)));

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_logout_title)
                    .setMessage(R.string.dialog_logout_message)
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
                        finishAffinity();
                    })
                    .setNegativeButton(R.string.no, (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        mine.clear();
        mine.addAll(RecipeData.myRecipes());
        labels.clear();
        for (Recipe r : mine) {
            labels.add(r.getTitle() + "  •  " + r.getPreparationTime() + " min");
        }
        adapter.notifyDataSetChanged();
        txtStats.setText(getString(R.string.stats_format, mine.size(), RecipeData.favoriteIds.size()));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
