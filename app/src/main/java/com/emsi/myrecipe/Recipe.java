/*
 * Projet      : MyRecipe
 * Fichier     : Recipe.java
 * Description : Modèle de données : une recette de cuisine
 * Responsable :
 *   - EL MEHDI Aya
 */
package com.emsi.myrecipe;

public class Recipe {
    private int id;
    private String title;
    private String description;
    private String ingredients;
    private String instructions;
    private int preparationTime;
    private String category;
    private String author;
    private String difficulty;
    private boolean isPublic;
    private String createdAt;
    private String reminderTime;
    private String imageUri = "";

    public Recipe(int id, String title, String description, String ingredients,
                  String instructions, int preparationTime, String category,
                  String author, String difficulty, boolean isPublic,
                  String createdAt, String reminderTime) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.preparationTime = preparationTime;
        this.category = category;
        this.author = author;
        this.difficulty = difficulty;
        this.isPublic = isPublic;
        this.createdAt = createdAt;
        this.reminderTime = reminderTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public int getPreparationTime() { return preparationTime; }
    public void setPreparationTime(int preparationTime) { this.preparationTime = preparationTime; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean aPublic) { isPublic = aPublic; }
    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getReminderTime() { return reminderTime; }
    public void setReminderTime(String reminderTime) { this.reminderTime = reminderTime; }
}
