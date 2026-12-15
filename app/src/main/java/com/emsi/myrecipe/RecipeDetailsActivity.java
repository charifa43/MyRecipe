/*
 * Projet      : MyRecipe
 * Fichier     : RecipeDetailsActivity.java
 * Description : Détails d'une recette : favoris, PopupMenu, suppression et lecture audio (TextToSpeech)
 * Responsable :
 *   - MISKY Yahya
 */
package com.emsi.myrecipe;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

public class RecipeDetailsActivity extends AppCompatActivity {

    private int recipeId;
    private DatabaseHelper databaseHelper;
    private Recipe recipe;

    private TextView txtTitle;
    private TextView txtAuthor;
    private TextView txtCategory;
    private TextView txtTime;
    private TextView txtDifficulty;
    private TextView txtDescription;
    private TextView txtIngredients;
    private TextView txtInstructions;
    private TextView txtDates;
    private Button btnFavorite;
    private Button btnListen;
    private ImageView imgRecipe;

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean speaking = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_details);
        databaseHelper = new DatabaseHelper(this);

        // Réception des données transmises par MainActivity
        Intent intent = getIntent();
        recipeId = intent.getIntExtra("recipe_id", -1);
        String titleFromIntent = intent.getStringExtra("recipe_title");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayHomeAsUpEnabled(true);
            if (titleFromIntent != null) {
                bar.setTitle(titleFromIntent);
            }
        }

        txtTitle = findViewById(R.id.txtTitle);
        txtAuthor = findViewById(R.id.txtAuthor);
        txtCategory = findViewById(R.id.txtCategory);
        txtTime = findViewById(R.id.txtTime);
        txtDifficulty = findViewById(R.id.txtDifficulty);
        txtDescription = findViewById(R.id.txtDescription);
        txtIngredients = findViewById(R.id.txtIngredients);
        txtInstructions = findViewById(R.id.txtInstructions);
        txtDates = findViewById(R.id.txtDates);
        btnFavorite = findViewById(R.id.btnFavorite);
        btnListen = findViewById(R.id.btnListen);
        imgRecipe = findViewById(R.id.imgRecipe);
        Button btnMore = findViewById(R.id.btnMore);

        // Synthèse vocale : transforme le texte de la recette en audio
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(Locale.FRENCH);
                ttsReady = (result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED);
            }
        });

        btnFavorite.setOnClickListener(v -> {
            if (RecipeData.isVisitor()) {
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_login_title)
                        .setMessage(R.string.dialog_login_message)
                        .setPositiveButton(R.string.btn_go_login, (dialog, which) -> {
                            startActivity(new Intent(RecipeDetailsActivity.this, LoginActivity.class));
                            finishAffinity();
                        })
                        .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                        .show();
                return;
            }
            databaseHelper.basculerFavori(RecipeData.currentUser, recipeId);
            updateFavoriteButton();
        });

        btnListen.setOnClickListener(v -> toggleSpeech());

        btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, btnMore);
            popup.getMenuInflater().inflate(R.menu.menu_recipe, popup.getMenu());
            boolean canEdit = recipe != null && RecipeData.canEdit(recipe);
            popup.getMenu().findItem(R.id.action_edit).setVisible(canEdit);
            popup.getMenu().findItem(R.id.action_delete).setVisible(canEdit);
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.action_edit) {
                    Intent edit = new Intent(RecipeDetailsActivity.this, AddRecipeActivity.class);
                    edit.putExtra("recipe_id", recipeId);
                    startActivity(edit);
                    return true;
                } else if (id == R.id.action_delete) {
                    confirmDelete();
                    return true;
                } else if (id == R.id.action_share) {
                    shareRecipe();
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    private void showRecipe() {
        recipe = databaseHelper.trouverRecette(recipeId);
        if (recipe == null) {
            Toast.makeText(this, R.string.msg_recipe_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        txtTitle.setText(recipe.getTitle());
        txtAuthor.setText(recipe.getAuthor());
        txtCategory.setText(recipe.getCategory());
        txtTime.setText(getString(R.string.minutes_format, recipe.getPreparationTime()));
        txtDifficulty.setText(recipe.getDifficulty());
        txtDescription.setText(recipe.getDescription());
        txtIngredients.setText(recipe.getIngredients());
        txtInstructions.setText(recipe.getInstructions());
        txtDates.setText(getString(R.string.dates_format, recipe.getCreatedAt(), recipe.getReminderTime()));
        showImage();
        updateFavoriteButton();
    }

    private void showImage() {
        String uri = recipe.getImageUri();
        if (uri != null && !uri.isEmpty()) {
            imgRecipe.setPadding(0, 0, 0, 0);
            imgRecipe.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imgRecipe.setImageURI(Uri.parse(uri));
        } else {
            int pad = (int) (16 * getResources().getDisplayMetrics().density);
            imgRecipe.setPadding(pad, pad, pad, pad);
            imgRecipe.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imgRecipe.setImageResource(R.drawable.ic_recipe_placeholder);
        }
    }

    private void updateFavoriteButton() {
        if (databaseHelper.estFavori(RecipeData.currentUser, recipeId)) {
            btnFavorite.setText(R.string.btn_remove_favorite);
        } else {
            btnFavorite.setText(R.string.btn_add_favorite);
        }
    }

    private String buildSpeechText() {
        return recipe.getTitle() + ". "
                + "Catégorie : " + recipe.getCategory() + ". "
                + "Temps de préparation : " + recipe.getPreparationTime() + " minutes. "
                + "Ingrédients : " + recipe.getIngredients().replace("\n", ", ") + ". "
                + "Préparation : " + recipe.getInstructions().replace("\n", ". ");
    }

    private void toggleSpeech() {
        if (speaking) {
            stopSpeech();
            return;
        }
        if (!ttsReady) {
            Toast.makeText(this, R.string.msg_tts_unavailable, Toast.LENGTH_LONG).show();
            return;
        }
        String text = buildSpeechText();
        if (text.length() > TextToSpeech.getMaxSpeechInputLength()) {
            text = text.substring(0, TextToSpeech.getMaxSpeechInputLength());
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "recipe_audio");
        speaking = true;
        btnListen.setText(R.string.btn_stop_audio);
    }

    private void stopSpeech() {
        if (tts != null) {
            tts.stop();
        }
        speaking = false;
        btnListen.setText(R.string.btn_listen);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    databaseHelper.supprimerRecette(recipeId);
                    Toast.makeText(RecipeDetailsActivity.this, R.string.msg_recipe_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void shareRecipe() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, buildSpeechText());
        startActivity(Intent.createChooser(send, getString(R.string.share_title)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        showRecipe();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopSpeech();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
