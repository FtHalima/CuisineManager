package com.cuisine.model;

import java.time.LocalDateTime;

public class Utilisateur {

    public enum Role { ADMIN, USER }

    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private Role role;
    private LocalDateTime dateCreation;

    public Utilisateur() {}

    public Utilisateur(String nom, String prenom, String email,
                       String motDePasse, Role role) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public String getNomComplet() { return prenom + " " + nom; }
    public boolean isAdmin()      { return Role.ADMIN.equals(role); }

    public int getId()                        { return id; }
    public void setId(int id)                { this.id = id; }
    public String getNom()                    { return nom; }
    public void setNom(String n)             { this.nom = n; }
    public String getPrenom()                 { return prenom; }
    public void setPrenom(String p)          { this.prenom = p; }
    public String getEmail()                  { return email; }
    public void setEmail(String e)           { this.email = e; }
    public String getMotDePasse()             { return motDePasse; }
    public void setMotDePasse(String m)      { this.motDePasse = m; }
    public Role getRole()                     { return role; }
    public void setRole(Role r)              { this.role = r; }
    public LocalDateTime getDateCreation()    { return dateCreation; }
    public void setDateCreation(LocalDateTime d) { this.dateCreation = d; }

    @Override
    public String toString() { return getNomComplet() + " (" + email + ")"; }
}