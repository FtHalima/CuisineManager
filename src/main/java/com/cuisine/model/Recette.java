package com.cuisine.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Recette {

    public enum Difficulte { FACILE, MOYEN, DIFFICILE }

    private int id;
    private String titre;
    private String description;
    private int tempsPreparation;
    private int tempsCuisson;
    private int portions;
    private Difficulte difficulte;
    private int idCategorie;
    private String nomCategorie;
    private int idAuteur;
    private String nomAuteur;
    private String imagePath;
    private LocalDateTime dateCreation;
    private List<RecetteIngredient> ingredients = new ArrayList<>();
    private List<String> etapes = new ArrayList<>();
    private boolean favori;

    public Recette() {}

    public int getTempsTotal() { return tempsPreparation + tempsCuisson; }

    public String getTempsFormate() {
        int total = getTempsTotal();
        if (total == 0) return "Aucun";
        int h = total / 60, m = total % 60;
        if (h == 0) return m + " min";
        if (m == 0) return h + "h";
        return h + "h " + m + "min";
    }

    @Override
    public String toString() { return titre; }

    public int getId()                          { return id; }
    public void setId(int id)                  { this.id = id; }
    public String getTitre()                    { return titre; }
    public void setTitre(String t)             { this.titre = t; }
    public String getDescription()              { return description; }
    public void setDescription(String d)       { this.description = d; }
    public int getTempsPreparation()            { return tempsPreparation; }
    public void setTempsPreparation(int t)     { this.tempsPreparation = t; }
    public int getTempsCuisson()                { return tempsCuisson; }
    public void setTempsCuisson(int t)         { this.tempsCuisson = t; }
    public int getPortions()                    { return portions; }
    public void setPortions(int p)             { this.portions = p; }
    public Difficulte getDifficulte()           { return difficulte; }
    public void setDifficulte(Difficulte d)    { this.difficulte = d; }
    public int getIdCategorie()                 { return idCategorie; }
    public void setIdCategorie(int id)         { this.idCategorie = id; }
    public String getNomCategorie()             { return nomCategorie; }
    public void setNomCategorie(String n)      { this.nomCategorie = n; }
    public int getIdAuteur()                    { return idAuteur; }
    public void setIdAuteur(int id)            { this.idAuteur = id; }
    public String getNomAuteur()                { return nomAuteur; }
    public void setNomAuteur(String n)         { this.nomAuteur = n; }
    public String getImagePath()                { return imagePath; }
    public void setImagePath(String p)         { this.imagePath = p; }
    public LocalDateTime getDateCreation()      { return dateCreation; }
    public void setDateCreation(LocalDateTime d){ this.dateCreation = d; }
    public List<RecetteIngredient> getIngredients()        { return ingredients; }
    public void setIngredients(List<RecetteIngredient> l)  { this.ingredients = l; }
    public List<String> getEtapes()             { return etapes; }
    public void setEtapes(List<String> e)      { this.etapes = e; }
    public boolean isFavori()                   { return favori; }
    public void setFavori(boolean f)           { this.favori = f; }
}