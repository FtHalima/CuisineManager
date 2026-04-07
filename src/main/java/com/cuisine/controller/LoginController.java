package com.cuisine.controller;

import com.cuisine.MainApp;
import com.cuisine.dao.UtilisateurDAO;
import com.cuisine.model.Utilisateur;
import com.cuisine.util.SessionManager;
import com.cuisine.util.ValidationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;

public class LoginController {

    @FXML private TextField     txtEmail;
    @FXML private PasswordField txtMotDePasse;
    @FXML private Label         lblErreur;

    @FXML
    public void initialize() {
        lblErreur.setText("");
        txtMotDePasse.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) seConnecter();
        });
    }

    @FXML
    private void seConnecter() {
        lblErreur.setText("");
        String email = txtEmail.getText().trim();
        String mdp   = txtMotDePasse.getText();

        if (!ValidationUtil.emailValide(email)) {
            lblErreur.setText("Adresse e-mail invalide.");
            return;
        }
        if (mdp.isBlank()) {
            lblErreur.setText("Veuillez entrer votre mot de passe.");
            return;
        }

        try {
            UtilisateurDAO dao  = new UtilisateurDAO();
            Utilisateur    user = dao.authentifier(email, mdp);
            if (user == null) {
                lblErreur.setText("Email ou mot de passe incorrect.");
                txtMotDePasse.clear();
            } else {
                SessionManager.getInstance().connecter(user);
                MainApp.chargerVue("/fxml/Dashboard.fxml", "Tableau de bord");
            }
 
		    } catch (Exception ex) {
		        lblErreur.setText("Erreur : " + ex.getMessage());
		        ex.printStackTrace();
		    }

    }
}