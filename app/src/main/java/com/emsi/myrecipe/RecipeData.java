/*
 * Projet      : MyRecipe
 * Fichier     : RecipeData.java
 * Description : Données fictives (recettes, catégories, utilisateurs) et session courante
 * Responsable :
 *   - EL MEHDI Aya
 */
package com.emsi.myrecipe;

import java.util.ArrayList;

public class RecipeData {

    public static ArrayList<Recipe> recipes = new ArrayList<>();
    public static ArrayList<String> categories = new ArrayList<>();
    public static ArrayList<String> users = new ArrayList<>();
    public static ArrayList<Integer> favoriteIds = new ArrayList<>();

    public static String currentUser = "";
    public static String currentRole = "USER";
    public static String lastEmail = "";

    private static int nextId = 1;

    static {
        categories.add("Entrée");
        categories.add("Plat");
        categories.add("Soupe");
        categories.add("Dessert");
        categories.add("Petit-déjeuner");

        users.add("admin");
        users.add("amina");
        users.add("youssef");
        users.add("salma");

        addRecipe(new Recipe(0, "Tajine de poulet aux olives",
                "Un classique de la cuisine marocaine, parfumé au citron confit.",
                "1 poulet découpé\n2 oignons\n1 citron confit\n100 g d'olives\nSafran, gingembre, coriandre",
                "Faire revenir les oignons avec les épices.\nAjouter le poulet et un verre d'eau.\nCuire 45 minutes à feu doux.\nAjouter les olives et le citron confit, cuire 10 minutes.",
                60, "Plat", "amina", "Moyen", true, "12/11/2026", "12:00"));

        addRecipe(new Recipe(0, "Couscous aux sept légumes",
                "Un couscous complet du vendredi, avec légumes et viande.",
                "500 g de semoule\n500 g de viande\nCarottes, courgettes, navets\nPois chiches\nRaisins secs",
                "Cuire la viande avec les épices.\nAjouter les légumes par ordre de dureté.\nVapeur de la semoule deux fois.\nServir avec le bouillon.",
                90, "Plat", "youssef", "Moyen", true, "10/11/2026", "11:30"));

        addRecipe(new Recipe(0, "Harira",
                "La soupe traditionnelle du ramadan.",
                "Tomates mûres\nLentilles et pois chiches\nCéleri, coriandre, persil\nVermicelle\nCitron",
                "Mixer les tomates et les herbes.\nCuire avec les lentilles et les pois chiches.\nAjouter le vermicelle.\nServir avec du citron.",
                45, "Soupe", "salma", "Facile", true, "08/11/2026", "18:00"));

        addRecipe(new Recipe(0, "Pastilla au poulet",
                "Feuilletée, sucrée et salée, pour les grandes occasions.",
                "Feuilles de pastilla\n1 poulet\nAmandes grillées\nOeufs\nCannelle, sucre glace",
                "Cuire et effilocher le poulet.\nPréparer la farce aux oeufs.\nMonter la pastilla en couches.\nDorer au four 25 minutes.",
                120, "Plat", "amina", "Difficile", true, "05/11/2026", "17:00"));

        addRecipe(new Recipe(0, "Msemen",
                "Crêpes feuilletées pour le petit-déjeuner.",
                "500 g de farine\nSemoule fine\nSel, sucre\nBeurre fondu\nEau tiède",
                "Pétrir la pâte et la laisser reposer.\nÉtaler et plier en carré.\nCuire à la poêle des deux côtés.\nServir avec du miel.",
                40, "Petit-déjeuner", "salma", "Moyen", true, "03/11/2026", "08:00"));

        addRecipe(new Recipe(0, "Salade marocaine",
                "Fraîche et rapide.",
                "Tomates\nConcombre\nOignon\nPersil\nHuile d'olive, citron",
                "Couper tous les légumes en petits dés.\nAssaisonner avec l'huile, le citron et le sel.\nServir frais.",
                15, "Entrée", "youssef", "Facile", true, "01/11/2026", "12:30"));

        addRecipe(new Recipe(0, "Gâteau au chocolat",
                "Moelleux et facile à réaliser.",
                "200 g de chocolat\n150 g de beurre\n4 oeufs\n100 g de sucre\n50 g de farine",
                "Faire fondre le chocolat avec le beurre.\nAjouter le sucre, les oeufs puis la farine.\nCuire 25 minutes à 180 degrés.",
                50, "Dessert", "admin", "Facile", true, "28/10/2026", "16:00"));

        favoriteIds.add(1);
    }

    public static void addRecipe(Recipe r) {
        r.setId(nextId);
        nextId++;
        recipes.add(r);
    }

    public static Recipe findById(int id) {
        for (Recipe r : recipes) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    public static void deleteRecipe(int id) {
        Recipe r = findById(id);
        if (r != null) {
            recipes.remove(r);
        }
        favoriteIds.remove(Integer.valueOf(id));
    }

    public static boolean isVisitor() {
        return "VISITOR".equals(currentRole);
    }

    public static boolean isAdmin() {
        return "ADMIN".equals(currentRole);
    }

    public static boolean canEdit(Recipe r) {
        return isAdmin() || r.getAuthor().equals(currentUser);
    }

    public static ArrayList<Recipe> search(String query, String category) {
        ArrayList<Recipe> result = new ArrayList<>();
        String q = query.toLowerCase().trim();
        for (Recipe r : recipes) {
            boolean visible = r.isPublic() || canEdit(r);
            boolean matchText = q.isEmpty() || r.getTitle().toLowerCase().contains(q);
            boolean matchCat = category.isEmpty() || r.getCategory().equals(category);
            if (visible && matchText && matchCat) {
                result.add(r);
            }
        }
        return result;
    }

    public static ArrayList<Recipe> myRecipes() {
        ArrayList<Recipe> result = new ArrayList<>();
        for (Recipe r : recipes) {
            if (r.getAuthor().equals(currentUser)) {
                result.add(r);
            }
        }
        return result;
    }

    public static ArrayList<Recipe> favoriteRecipes() {
        ArrayList<Recipe> result = new ArrayList<>();
        for (Recipe r : recipes) {
            if (favoriteIds.contains(r.getId())) {
                result.add(r);
            }
        }
        return result;
    }

    public static boolean isFavorite(int id) {
        return favoriteIds.contains(id);
    }

    public static void toggleFavorite(int id) {
        if (favoriteIds.contains(id)) {
            favoriteIds.remove(Integer.valueOf(id));
        } else {
            favoriteIds.add(id);
        }
    }

    public static void addUserIfAbsent(String name) {
        if (!users.contains(name)) {
            users.add(name);
        }
    }
}
