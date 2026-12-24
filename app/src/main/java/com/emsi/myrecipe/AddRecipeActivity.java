/*
 * Projet      : MyRecipe
 * Fichier     : AddRecipeActivity.java
 * Description : Formulaire d'ajout / modification d'une recette (validation, DatePicker, TimePicker)
 * Responsable :
 *   - EL MEHDI Aya
 */
package com.emsi.myrecipe;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.WindowCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddRecipeActivity extends AppCompatActivity {

    private EditText edtTitle;
    private EditText edtDescription;
    private EditText edtIngredients;
    private EditText edtInstructions;
    private EditText edtTime;
    private Spinner spCategory;
    private RadioGroup rgDifficulty;
    private CheckBox chkPublic;
    private TextView txtDate;
    private TextView txtHour;

    private ImageView imgRecipe;
    private String imageUri = "";
    private ActivityResultLauncher<String[]> pickImage;
    private ArrayList<String> categoryNames = new ArrayList<>();

    private int editId = -1;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
        databaseHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayHomeAsUpEnabled(true);
        }

        edtTitle = findViewById(R.id.edtTitle);
        edtDescription = findViewById(R.id.edtDescription);
        edtIngredients = findViewById(R.id.edtIngredients);
        edtInstructions = findViewById(R.id.edtInstructions);
        edtTime = findViewById(R.id.edtTime);
        spCategory = findViewById(R.id.spCategory);
        rgDifficulty = findViewById(R.id.rgDifficulty);
        chkPublic = findViewById(R.id.chkPublic);
        txtDate = findViewById(R.id.txtDate);
        txtHour = findViewById(R.id.txtHour);
        Button btnDate = findViewById(R.id.btnDate);
        Button btnHour = findViewById(R.id.btnHour);
        Button btnPublish = findViewById(R.id.btnPublish);
        imgRecipe = findViewById(R.id.imgRecipe);
        Button btnPickImage = findViewById(R.id.btnPickImage);

        // Sélecteur d'image de la galerie
        pickImage = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) {
                try {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException e) {
                    // on garde quand même l'image pour cette session
                }
                imageUri = uri.toString();
                showPreview();
            }
        });
        btnPickImage.setOnClickListener(v -> pickImage.launch(new String[]{"image/*"}));

        categoryNames = databaseHelper.listeCategories();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        // Mode modification si un identifiant a été transmis par l'Intent
        editId = getIntent().getIntExtra("recipe_id", -1);
        Recipe existing = databaseHelper.trouverRecette(editId);
        if (existing != null) {
            if (bar != null) {
                bar.setTitle(R.string.title_edit_recipe);
            }
            btnPublish.setText(R.string.btn_save);
            fillForm(existing);
        } else {
            editId = -1;
            if (bar != null) {
                bar.setTitle(R.string.title_add_recipe);
            }
        }

        btnDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            int an = cal.get(Calendar.YEAR);
            int mois = cal.get(Calendar.MONTH);
            int jour = cal.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog d = new DatePickerDialog(this, (view, y, m, j) -> {
                txtDate.setText(j + "/" + (m + 1) + "/" + y);
            }, an, mois, jour);
            d.show();
        });

        btnHour.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            int h = c.get(Calendar.HOUR_OF_DAY);
            int m = c.get(Calendar.MINUTE);

            new TimePickerDialog(this, (view, heure, minute) -> {
                txtHour.setText(String.format(Locale.getDefault(), "%02d:%02d", heure, minute));
            }, h, m, true).show();
        });

        btnPublish.setOnClickListener(v -> publish());
    }

    private void fillForm(Recipe r) {
        edtTitle.setText(r.getTitle());
        edtDescription.setText(r.getDescription());
        edtIngredients.setText(r.getIngredients());
        edtInstructions.setText(r.getInstructions());
        edtTime.setText(String.valueOf(r.getPreparationTime()));
        chkPublic.setChecked(r.isPublic());
        txtDate.setText(r.getCreatedAt());
        txtHour.setText(r.getReminderTime());
        imageUri = r.getImageUri();
        showPreview();

        int index = categoryNames.indexOf(r.getCategory());
        if (index >= 0) {
            spCategory.setSelection(index);
        }
        if (r.getDifficulty().equals("Facile")) {
            rgDifficulty.check(R.id.rbEasy);
        } else if (r.getDifficulty().equals("Difficile")) {
            rgDifficulty.check(R.id.rbHard);
        } else {
            rgDifficulty.check(R.id.rbMedium);
        }
    }

    private void showPreview() {
        if (!imageUri.isEmpty()) {
            imgRecipe.setPadding(0, 0, 0, 0);
            imgRecipe.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imgRecipe.setImageURI(Uri.parse(imageUri));
        }
    }

    // Diagramme d'activité "Validation du formulaire"
    private void publish() {
        String title = edtTitle.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();
        String ingredients = edtIngredients.getText().toString().trim();
        String instructions = edtInstructions.getText().toString().trim();
        String timeText = edtTime.getText().toString().trim();

        if (title.isEmpty()) {
            edtTitle.setError(getString(R.string.error_title));
            return;
        }
        if (ingredients.isEmpty()) {
            edtIngredients.setError(getString(R.string.error_ingredients));
            return;
        }
        if (instructions.isEmpty()) {
            edtInstructions.setError(getString(R.string.error_instructions));
            return;
        }
        if (timeText.isEmpty() || Integer.parseInt(timeText) <= 0) {
            edtTime.setError(getString(R.string.error_time));
            return;
        }
        if (spCategory.getSelectedItem() == null) {
            Toast.makeText(this, R.string.error_category, Toast.LENGTH_SHORT).show();
            return;
        }

        int time = Integer.parseInt(timeText);
        String category = spCategory.getSelectedItem().toString();

        String difficulty = "Moyen";
        int checked = rgDifficulty.getCheckedRadioButtonId();
        if (checked == R.id.rbEasy) {
            difficulty = "Facile";
        } else if (checked == R.id.rbHard) {
            difficulty = "Difficile";
        }

        String date = txtDate.getText().toString();
        String hour = txtHour.getText().toString();
        boolean isPublic = chkPublic.isChecked();

        if (editId == -1) {
            Recipe r = new Recipe(0, title, description, ingredients, instructions, time,
                    category, RecipeData.currentUser, difficulty, isPublic, date, hour);
            r.setImageUri(imageUri);
            databaseHelper.ajouterRecette(r);
            Toast.makeText(this, R.string.msg_recipe_published, Toast.LENGTH_SHORT).show();
        } else {
            Recipe r = databaseHelper.trouverRecette(editId);
            r.setTitle(title);
            r.setDescription(description);
            r.setIngredients(ingredients);
            r.setInstructions(instructions);
            r.setPreparationTime(time);
            r.setCategory(category);
            r.setDifficulty(difficulty);
            r.setPublic(isPublic);
            r.setCreatedAt(date);
            r.setReminderTime(hour);
            r.setImageUri(imageUri);
            databaseHelper.modifierRecette(r);
            Toast.makeText(this, R.string.msg_recipe_updated, Toast.LENGTH_SHORT).show();
        }
        finish();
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
