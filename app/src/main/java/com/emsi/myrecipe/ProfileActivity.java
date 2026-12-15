/*
 * Projet      : MyRecipe
 * Fichier     : ProfileActivity.java
 * Description : Profil de l'utilisateur : informations, mes recettes, déconnexion
 * Responsable :
 *   - MISKY Yahya
 */
package com.emsi.myrecipe;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;


public class ProfileActivity extends AppCompatActivity {

    private TextView txtStats;
    private ListView listMine;
    private DatabaseHelper databaseHelper;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        databaseHelper = new DatabaseHelper(this);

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

        adapter = new SimpleCursorAdapter(this, android.R.layout.simple_list_item_1,
                null, new String[]{"label"}, new int[]{android.R.id.text1}, 0);
        listMine.setAdapter(adapter);

        listMine.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            Intent intent = new Intent(ProfileActivity.this, RecipeDetailsActivity.class);
            intent.putExtra("recipe_id", (int) id);
            intent.putExtra("recipe_title", c.getString(c.getColumnIndexOrThrow("title")));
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
        adapter.changeCursor(databaseHelper.mesRecettes(RecipeData.currentUser));
        txtStats.setText(getString(R.string.stats_format, adapter.getCount(),
                databaseHelper.nombreFavoris(RecipeData.currentUser)));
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
