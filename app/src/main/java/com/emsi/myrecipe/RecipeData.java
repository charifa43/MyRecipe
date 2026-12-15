/*
 * Projet      : MyRecipe
 * Fichier     : RecipeData.java
 * Description : Session courante (utilisateur, rôle). Les données sont dans DatabaseHelper (SQLite)
 * Responsable :
 *   - EL MEHDI Aya
 */
package com.emsi.myrecipe;

public class RecipeData {

    public static String currentUser = "";
    public static String currentRole = "USER";
    public static String lastEmail = "";

    public static boolean isVisitor() {
        return "VISITOR".equals(currentRole);
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(currentRole);
    }

    public static boolean canEdit(Recipe r) {
        return isAdmin() || r.getAuthor().equals(currentUser);
    }
}
