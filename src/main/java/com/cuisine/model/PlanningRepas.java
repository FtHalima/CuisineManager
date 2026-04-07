package com.cuisine.model;

import java.time.LocalDate;

public class PlanningRepas {

    public enum Moment {
        PETIT_DEJEUNER("Petit-déjeuner"),
        DEJEUNER("Déjeuner"),
        DINER("Dîner"),
        COLLATION("Collation");

        private final String label;
        Moment(String label)       { this.label = label; }
        public String getLabel()   { return label; }
        @Override
        public String toString()   { return label; }
    }

    private int id;
    private int idUser;
    private int idRecette;
    private String titreRecette;
    private LocalDate dateRepas;
    private Moment moment;
    private int portions;

    public PlanningRepas() {}

    public PlanningRepas(int idUser, int idRecette,
                         LocalDate dateRepas, Moment moment, int portions) {
        this.idUser    = idUser;
        this.idRecette = idRecette;
        this.dateRepas = dateRepas;
        this.moment    = moment;
        this.portions  = portions;
    }

    public int getId()                        { return id; }
    public void setId(int id)                { this.id = id; }
    public int getIdUser()                    { return idUser; }
    public void setIdUser(int id)            { this.idUser = id; }
    public int getIdRecette()                 { return idRecette; }
    public void setIdRecette(int id)         { this.idRecette = id; }
    public String getTitreRecette()           { return titreRecette; }
    public void setTitreRecette(String t)    { this.titreRecette = t; }
    public LocalDate getDateRepas()           { return dateRepas; }
    public void setDateRepas(LocalDate d)    { this.dateRepas = d; }
    public Moment getMoment()                 { return moment; }
    public void setMoment(Moment m)          { this.moment = m; }
    public int getPortions()                  { return portions; }
    public void setPortions(int p)           { this.portions = p; }
}