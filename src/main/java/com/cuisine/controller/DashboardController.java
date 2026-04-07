package com.cuisine.controller;

import com.cuisine.MainApp;
import com.cuisine.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DashboardController {

    @FXML private StackPane contenu;
    @FXML private Label     lblUser;
    @FXML private Label     lblStatus;
    @FXML private Button    btnRecettes;
    @FXML private Button    btnPlanning;
    @FXML private Button    btnCourses;
    @FXML private Button    btnFavoris;

    @FXML
    public void initialize() {
        if (SessionManager.getInstance().estConnecte()) {
            lblUser.setText(
                SessionManager.getInstance().getUtilisateur().getNomComplet()
            );
        }
        afficherRecettes();
    }

    @FXML
    public void afficherRecettes() {
        chargerVue("/fxml/Recettes.fxml");
        surbrillance(btnRecettes);
        lblStatus.setText("Gestion des recettes");
    }

    @FXML
    public void afficherPlanning() {
        chargerVue("/fxml/Planning.fxml");
        surbrillance(btnPlanning);
        lblStatus.setText("Planning des repas");
    }


    
    @FXML
    public void afficherCourses() {
        chargerVue("/fxml/ListeCourses.fxml");
        surbrillance(btnCourses);
        lblStatus.setText("Liste de courses");
    }

    @FXML
    public void afficherFavoris() {
        chargerVue("/fxml/Favoris.fxml");
        surbrillance(btnFavoris);
        lblStatus.setText("Mes favoris");
    }

    @FXML
    public void deconnecter() {
        SessionManager.getInstance().deconnecter();
        MainApp.chargerVue("/fxml/Login.fxml", "Connexion");
    }

    private void chargerVue(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(fxmlPath)
            );
            Node vue = loader.load();
            contenu.getChildren().setAll(vue);
        } catch (Exception e) {
            lblStatus.setText("Erreur chargement vue.");
            e.printStackTrace();
        }
    }

    private void surbrillance(Button actif) {
        for (Button b : new Button[]{btnRecettes, btnPlanning,
                                      btnCourses, btnFavoris}) {
            if (b != null) {
                b.getStyleClass().remove("nav-btn-active");
                if (!b.getStyleClass().contains("nav-btn"))
                    b.getStyleClass().add("nav-btn");
            }
        }
        if (actif != null) {
            actif.getStyleClass().remove("nav-btn");
            actif.getStyleClass().add("nav-btn-active");
        }
    }
}