package com.cuisine.model;

public class RecetteIngredient {

    private int idRecette;
    private int idIngredient;
    private String nomIngredient;
    private double quantite;
    private String unite;

    public RecetteIngredient() {}

    public String getAffichage() {
        String q = (quantite == (int) quantite)
            ? String.valueOf((int) quantite)
            : String.valueOf(quantite);
        return q + (unite != null ? " " + unite : "") + " " + nomIngredient;
    }

    public int getIdRecette()               { return idRecette; }
    public void setIdRecette(int id)       { this.idRecette = id; }
    public int getIdIngredient()            { return idIngredient; }
    public void setIdIngredient(int id)    { this.idIngredient = id; }
    public String getNomIngredient()        { return nomIngredient; }
    public void setNomIngredient(String n) { this.nomIngredient = n; }
    public double getQuantite()             { return quantite; }
    public void setQuantite(double q)      { this.quantite = q; }
    public String getUnite()               { return unite; }
    public void setUnite(String u)         { this.unite = u; }
}