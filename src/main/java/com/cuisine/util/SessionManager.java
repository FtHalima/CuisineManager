package com.cuisine.util;

import com.cuisine.model.Utilisateur;

public class SessionManager {

    private static SessionManager instance;
    private Utilisateur utilisateurConnecte;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void connecter(Utilisateur u)  { this.utilisateurConnecte = u; }
    public void deconnecter()             { this.utilisateurConnecte = null; }

    public Utilisateur getUtilisateur()   { return utilisateurConnecte; }
    public boolean estConnecte()          { return utilisateurConnecte != null; }
    public boolean estAdmin() {
        return estConnecte() && utilisateurConnecte.isAdmin();
    }
}