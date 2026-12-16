/*
 * Projet      : MyRecipe
 * Fichier     : DatabaseHelper.java
 * Description : Base SQLite (SQLiteOpenHelper) : recettes, utilisateurs, catégories et favoris
 * Responsable :
 *   - MISKY Yahya
 */
package com.emsi.myrecipe;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "myrecipe.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ------------------------------------------------------------------
    // Création et évolution de la base
    // ------------------------------------------------------------------

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE category (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL)");

        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT NOT NULL, " +
                "password TEXT NOT NULL, " +
                "role TEXT NOT NULL, " +
                "level TEXT)");

        db.execSQL("CREATE TABLE recipe (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "ingredients TEXT NOT NULL, " +
                "instructions TEXT NOT NULL, " +
                "preparation_time INTEGER NOT NULL, " +
                "category TEXT NOT NULL, " +
                "author TEXT NOT NULL, " +
                "difficulty TEXT, " +
                "is_public INTEGER NOT NULL, " +
                "created_at TEXT, " +
                "reminder_time TEXT, " +
                "image_uri TEXT)");

        db.execSQL("CREATE TABLE favorite (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL, " +
                "recipe_id INTEGER NOT NULL)");

        insererDonneesInitiales(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 : aucune migration nécessaire.
    }

    // Données de départ (anciennement dans RecipeData). On utilise le "db" reçu en
    // paramètre : appeler getWritableDatabase() dans onCreate() provoquerait une erreur.
    private void insererDonneesInitiales(SQLiteDatabase db) {
        String[] categories = {"Entrée", "Plat", "Soupe", "Dessert", "Petit-déjeuner"};
        for (String nom : categories) {
            ContentValues v = new ContentValues();
            v.put("name", nom);
            db.insert("category", null, v);
        }

        insererUtilisateur(db, "admin", "admin@myrecipe.ma", "admin", "ADMIN", "Expert");
        insererUtilisateur(db, "amina", "amina@myrecipe.ma", "1234", "USER", "Intermédiaire");
        insererUtilisateur(db, "youssef", "youssef@myrecipe.ma", "1234", "USER", "Débutant");
        insererUtilisateur(db, "salma", "salma@myrecipe.ma", "1234", "USER", "Débutant");

        insererRecette(db, new Recipe(0, "Tajine de poulet aux olives",
                "Un classique de la cuisine marocaine, parfumé au citron confit.",
                "1 poulet découpé\n2 oignons\n1 citron confit\n100 g d'olives\nSafran, gingembre, coriandre",
                "Faire revenir les oignons avec les épices.\nAjouter le poulet et un verre d'eau.\nCuire 45 minutes à feu doux.\nAjouter les olives et le citron confit, cuire 10 minutes.",
                60, "Plat", "amina", "Moyen", true, "12/11/2026", "12:00"));

        insererRecette(db, new Recipe(0, "Couscous aux sept légumes",
                "Un couscous complet du vendredi, avec légumes et viande.",
                "500 g de semoule\n500 g de viande\nCarottes, courgettes, navets\nPois chiches\nRaisins secs",
                "Cuire la viande avec les épices.\nAjouter les légumes par ordre de dureté.\nVapeur de la semoule deux fois.\nServir avec le bouillon.",
                90, "Plat", "youssef", "Moyen", true, "10/11/2026", "11:30"));

        insererRecette(db, new Recipe(0, "Harira",
                "La soupe traditionnelle du ramadan.",
                "Tomates mûres\nLentilles et pois chiches\nCéleri, coriandre, persil\nVermicelle\nCitron",
                "Mixer les tomates et les herbes.\nCuire avec les lentilles et les pois chiches.\nAjouter le vermicelle.\nServir avec du citron.",
                45, "Soupe", "salma", "Facile", true, "08/11/2026", "18:00"));

        insererRecette(db, new Recipe(0, "Pastilla au poulet",
                "Feuilletée, sucrée et salée, pour les grandes occasions.",
                "Feuilles de pastilla\n1 poulet\nAmandes grillées\nOeufs\nCannelle, sucre glace",
                "Cuire et effilocher le poulet.\nPréparer la farce aux oeufs.\nMonter la pastilla en couches.\nDorer au four 25 minutes.",
                120, "Plat", "amina", "Difficile", true, "05/11/2026", "17:00"));

        insererRecette(db, new Recipe(0, "Msemen",
                "Crêpes feuilletées pour le petit-déjeuner.",
                "500 g de farine\nSemoule fine\nSel, sucre\nBeurre fondu\nEau tiède",
                "Pétrir la pâte et la laisser reposer.\nÉtaler et plier en carré.\nCuire à la poêle des deux côtés.\nServir avec du miel.",
                40, "Petit-déjeuner", "salma", "Moyen", true, "03/11/2026", "08:00"));

        insererRecette(db, new Recipe(0, "Salade marocaine",
                "Fraîche et rapide.",
                "Tomates\nConcombre\nOignon\nPersil\nHuile d'olive, citron",
                "Couper tous les légumes en petits dés.\nAssaisonner avec l'huile, le citron et le sel.\nServir frais.",
                15, "Entrée", "youssef", "Facile", true, "01/11/2026", "12:30"));

        insererRecette(db, new Recipe(0, "Gâteau au chocolat",
                "Moelleux et facile à réaliser.",
                "200 g de chocolat\n150 g de beurre\n4 oeufs\n100 g de sucre\n50 g de farine",
                "Faire fondre le chocolat avec le beurre.\nAjouter le sucre, les oeufs puis la farine.\nCuire 25 minutes à 180 degrés.",
                50, "Dessert", "admin", "Facile", true, "28/10/2026", "16:00"));
    }

    // ------------------------------------------------------------------
    // Utilisateurs
    // ------------------------------------------------------------------

    private long insererUtilisateur(SQLiteDatabase db, String name, String email,
                                    String password, String role, String level) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email);
        v.put("password", password);
        v.put("role", role);
        v.put("level", level);
        return db.insert("users", null, v);
    }

    public long ajouterUtilisateur(String name, String email, String password,
                                   String role, String level) {
        return insererUtilisateur(getWritableDatabase(), name, email, password, role, level);
    }

    // Retourne un Cursor (colonnes name, role) : une ligne si e-mail + mot de passe corrects.
    public Cursor connecter(String email, String password) {
        return getReadableDatabase().rawQuery(
                "SELECT name, role FROM users WHERE email = ? AND password = ?",
                new String[]{email, password});
    }

    public boolean emailExiste(String email) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM users WHERE email = ?", new String[]{email});
        boolean existe = c.getCount() > 0;
        c.close();
        return existe;
    }

    public boolean utilisateurExiste(String name) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM users WHERE name = ?", new String[]{name});
        boolean existe = c.getCount() > 0;
        c.close();
        return existe;
    }

    public Cursor afficherUtilisateurs() {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, name AS label, name AS title, " +
                        "email || '  •  ' || CASE WHEN role = 'ADMIN' THEN 'Administrateur' " +
                        "ELSE IFNULL(level, 'Utilisateur') END AS info, " +
                        "'" + R.drawable.ic_person + "' AS image, '' AS header " +
                        "FROM users ORDER BY id", null);
    }

    public int supprimerUtilisateur(int id) {
        return getWritableDatabase().delete("users", "id = ?",
                new String[]{String.valueOf(id)});
    }

    // ------------------------------------------------------------------
    // Catégories
    // ------------------------------------------------------------------

    public Cursor afficherCategories() {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, name AS label, name AS title, " +
                        "(SELECT COUNT(*) FROM recipe WHERE recipe.category = category.name) " +
                        "|| ' recette(s)' AS info, " +
                        "'" + R.drawable.ic_recipe_placeholder + "' AS image, '' AS header " +
                        "FROM category ORDER BY id", null);
    }

    // Liste des noms, pour les Spinner.
    public ArrayList<String> listeCategories() {
        ArrayList<String> noms = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT name FROM category ORDER BY id", null);
        while (c.moveToNext()) {
            noms.add(c.getString(c.getColumnIndexOrThrow("name")));
        }
        c.close();
        return noms;
    }

    public boolean categorieExiste(String name) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM category WHERE name = ?", new String[]{name});
        boolean existe = c.getCount() > 0;
        c.close();
        return existe;
    }

    public long ajouterCategorie(String name) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        return getWritableDatabase().insert("category", null, v);
    }

    // Renomme la catégorie ET les recettes qui l'utilisent.
    public int renommerCategorie(int id, String ancienNom, String nouveauNom) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues v = new ContentValues();
        v.put("name", nouveauNom);
        int n = db.update("category", v, "id = ?", new String[]{String.valueOf(id)});

        ContentValues vr = new ContentValues();
        vr.put("category", nouveauNom);
        db.update("recipe", vr, "category = ?", new String[]{ancienNom});
        return n;
    }

    public int supprimerCategorie(int id) {
        return getWritableDatabase().delete("category", "id = ?",
                new String[]{String.valueOf(id)});
    }

    // ------------------------------------------------------------------
    // Recettes
    // ------------------------------------------------------------------

    private ContentValues valeurs(Recipe r) {
        ContentValues v = new ContentValues();
        v.put("title", r.getTitle());
        v.put("description", r.getDescription());
        v.put("ingredients", r.getIngredients());
        v.put("instructions", r.getInstructions());
        v.put("preparation_time", r.getPreparationTime());
        v.put("category", r.getCategory());
        v.put("author", r.getAuthor());
        v.put("difficulty", r.getDifficulty());
        v.put("is_public", r.isPublic() ? 1 : 0);
        v.put("created_at", r.getCreatedAt());
        v.put("reminder_time", r.getReminderTime());
        v.put("image_uri", r.getImageUri());
        return v;
    }

    private long insererRecette(SQLiteDatabase db, Recipe r) {
        return db.insert("recipe", null, valeurs(r));
    }

    public long ajouterRecette(Recipe r) {
        return insererRecette(getWritableDatabase(), r);
    }

    public int modifierRecette(Recipe r) {
        return getWritableDatabase().update("recipe", valeurs(r), "id = ?",
                new String[]{String.valueOf(r.getId())});
    }

    // Supprime la recette et les favoris qui y font référence.
    public int supprimerRecette(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("favorite", "recipe_id = ?", new String[]{String.valueOf(id)});
        return db.delete("recipe", "id = ?", new String[]{String.valueOf(id)});
    }

    // Retourne la recette, ou null si l'identifiant n'existe pas.
    public Recipe trouverRecette(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM recipe WHERE id = ?", new String[]{String.valueOf(id)});
        Recipe r = null;
        if (c.moveToFirst()) {
            r = new Recipe(
                    c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("title")),
                    c.getString(c.getColumnIndexOrThrow("description")),
                    c.getString(c.getColumnIndexOrThrow("ingredients")),
                    c.getString(c.getColumnIndexOrThrow("instructions")),
                    c.getInt(c.getColumnIndexOrThrow("preparation_time")),
                    c.getString(c.getColumnIndexOrThrow("category")),
                    c.getString(c.getColumnIndexOrThrow("author")),
                    c.getString(c.getColumnIndexOrThrow("difficulty")),
                    c.getInt(c.getColumnIndexOrThrow("is_public")) == 1,
                    c.getString(c.getColumnIndexOrThrow("created_at")),
                    c.getString(c.getColumnIndexOrThrow("reminder_time")));
            String image = c.getString(c.getColumnIndexOrThrow("image_uri"));
            r.setImageUri(image == null ? "" : image);
        }
        c.close();
        return r;
    }

    // Liste groupée par catégorie : pour chaque catégorie, une ligne-titre (_id négatif)
    // suivie des recettes de cette catégorie. "tri" est la colonne de tri des recettes.
    // Colonnes : _id, title, label, info, image, header, ord, cat, kind, tri
    //  - header : nom de la catégorie pour une ligne-titre, vide pour une recette
    //  - image  : URI de la photo, ou identifiant de l'image par défaut (bol)
    private Cursor recettesParCategorie(String labelRecette, String infoRecette, String where,
                                        ArrayList<String> args, String tri) {
        String ordre = "IFNULL((SELECT c.id FROM category c WHERE c.name = recipe.category), 999)";
        String image = "CASE WHEN image_uri IS NULL OR image_uri = '' THEN '"
                + R.drawable.ic_recipe_placeholder + "' ELSE image_uri END";
        String sql =
                "SELECT -MIN(id) AS _id, '' AS title, '—  ' || category || '  —' AS label, " +
                        "'' AS info, '' AS image, category AS header, " +
                        ordre + " AS ord, category AS cat, 0 AS kind, 0 AS tri " +
                        "FROM recipe WHERE " + where + " GROUP BY category " +
                        "UNION ALL " +
                        "SELECT id AS _id, title, " + labelRecette + " AS label, " +
                        infoRecette + " AS info, " + image + " AS image, '' AS header, " +
                        ordre + " AS ord, category AS cat, 1 AS kind, " + tri + " AS tri " +
                        "FROM recipe WHERE " + where +
                        " ORDER BY ord, cat, kind, tri";

        // Les mêmes paramètres "?" servent aux deux SELECT
        ArrayList<String> tous = new ArrayList<>(args);
        tous.addAll(args);
        return getReadableDatabase().rawQuery(sql, tous.toArray(new String[0]));
    }

    // Recherche pour l'accueil. sortMode : 0 = aucun tri, 1 = titre, 2 = temps.
    // Un visiteur ou un utilisateur voit les recettes publiques et les siennes.
    // Le résultat est groupé par catégorie (tri appliqué dans chaque catégorie).
    public Cursor rechercherRecettes(String texte, String categorie, String utilisateur,
                                     boolean admin, int sortMode) {
        String where = "1 = 1";
        ArrayList<String> args = new ArrayList<>();

        if (!admin) {
            where += " AND (is_public = 1 OR author = ?)";
            args.add(utilisateur);
        }
        if (!texte.trim().isEmpty()) {
            where += " AND title LIKE ?";
            args.add("%" + texte.trim() + "%");
        }
        if (!categorie.isEmpty()) {
            where += " AND category = ?";
            args.add(categorie);
        }

        String tri = "id";
        if (sortMode == 1) {
            tri = "LOWER(title)";
        } else if (sortMode == 2) {
            tri = "preparation_time";
        }
        return recettesParCategorie(
                "title || '  •  ' || preparation_time || ' min  •  ' || author",
                "preparation_time || ' min  •  ' || author",
                where, args, tri);
    }

    // Espace administrateur : toutes les recettes, groupées par catégorie.
    public Cursor toutesLesRecettes() {
        return recettesParCategorie("title || '  (' || author || ')'", "author",
                "1 = 1", new ArrayList<String>(), "id");
    }

    // Profil : les recettes de l'utilisateur.
    public Cursor mesRecettes(String utilisateur) {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, title, " +
                        "title || '  •  ' || preparation_time || ' min' AS label " +
                        "FROM recipe WHERE author = ? ORDER BY id",
                new String[]{utilisateur});
    }

    // ------------------------------------------------------------------
    // Favoris
    // ------------------------------------------------------------------

    public boolean estFavori(String utilisateur, int recipeId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM favorite WHERE username = ? AND recipe_id = ?",
                new String[]{utilisateur, String.valueOf(recipeId)});
        boolean favori = c.getCount() > 0;
        c.close();
        return favori;
    }

    // Ajoute le favori s'il n'existe pas, le retire sinon.
    public void basculerFavori(String utilisateur, int recipeId) {
        if (estFavori(utilisateur, recipeId)) {
            retirerFavori(utilisateur, recipeId);
        } else {
            ContentValues v = new ContentValues();
            v.put("username", utilisateur);
            v.put("recipe_id", recipeId);
            getWritableDatabase().insert("favorite", null, v);
        }
    }

    public int retirerFavori(String utilisateur, int recipeId) {
        return getWritableDatabase().delete("favorite", "username = ? AND recipe_id = ?",
                new String[]{utilisateur, String.valueOf(recipeId)});
    }

    public Cursor afficherFavoris(String utilisateur) {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, title, title || '  •  ' || category AS label " +
                        "FROM recipe WHERE id IN " +
                        "(SELECT recipe_id FROM favorite WHERE username = ?) ORDER BY id",
                new String[]{utilisateur});
    }

    public int nombreFavoris(String utilisateur) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM favorite WHERE username = ?", new String[]{utilisateur});
        int n = c.getCount();
        c.close();
        return n;
    }
}
