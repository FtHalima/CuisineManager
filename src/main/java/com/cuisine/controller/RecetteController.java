package com.cuisine.controller;

import com.cuisine.dao.RecetteDAO;
import com.cuisine.model.Recette;
import com.cuisine.util.SessionManager;
import com.cuisine.util.ValidationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class RecetteController {

    @FXML private TableView<Recette>          tableRecettes;
    @FXML private TableColumn<Recette,String> colTitre;
    @FXML private TableColumn<Recette,String> colCategorie;
    @FXML private TableColumn<Recette,String> colDifficulte;
    @FXML private TableColumn<Recette,String> colTemps;
    @FXML private TableColumn<Recette,String> colPortions;
    @FXML private TextField                   txtRecherche;
    @FXML private ComboBox<String>            cbDifficulte;
    @FXML private Button                      btnModifier;
    @FXML private Button                      btnSupprimer;
    @FXML private Button                      btnFavori;
    @FXML private Label                       lblStatus;
    @FXML private TextField                   txtTitre;
    @FXML private TextArea                    txtDescription;
    @FXML private TextField                   txtPreparation;
    @FXML private TextField                   txtCuisson;
    @FXML private TextField                   txtPortions;
    @FXML private ComboBox<Recette.Difficulte> cbDiffForm;

    private ObservableList<Recette> recettesList = FXCollections.observableArrayList();
    private RecetteDAO dao;
    private Recette recetteSelectionnee;

    @FXML
    public void initialize() {
        try {
            dao = new RecetteDAO();
            configurerColonnes();
            chargerRecettes();

            if (cbDifficulte != null) {
                cbDifficulte.getItems().add("Toutes");
                for (Recette.Difficulte d : Recette.Difficulte.values())
                    cbDifficulte.getItems().add(d.name());
                cbDifficulte.setValue("Toutes");
                cbDifficulte.setOnAction(e -> filtrer());
            }
            if (txtRecherche != null)
                txtRecherche.textProperty().addListener((o, v, n) -> filtrer());
            if (cbDiffForm != null)
                cbDiffForm.getItems().addAll(Recette.Difficulte.values());

            tableRecettes.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, rec) -> {
                    recetteSelectionnee = rec;
                    remplirFormulaire(rec);
                    btnModifier.setDisable(rec == null);
                    btnSupprimer.setDisable(
                        rec == null || !SessionManager.getInstance().estAdmin()
                    );
                    btnFavori.setDisable(rec == null);
                });

        } catch (SQLException e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    private void configurerColonnes() {
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colCategorie.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getNomCategorie() != null
                ? c.getValue().getNomCategorie() : "—"));
        colDifficulte.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getDifficulte().name()));
        colTemps.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getTempsFormate()));
        colPortions.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getPortions())));
        tableRecettes.setItems(recettesList);
    }

    private void chargerRecettes() throws SQLException {
        List<Recette> liste = dao.getTous();
        recettesList.setAll(liste);
        lblStatus.setText(liste.size() + " recette(s)");
    }

    @FXML
    private void filtrer() {
        try {
            String motCle = txtRecherche != null ? txtRecherche.getText() : "";
            String diff   = cbDifficulte != null ? cbDifficulte.getValue() : "Toutes";
            Recette.Difficulte diffEnum = "Toutes".equals(diff)
                ? null : Recette.Difficulte.valueOf(diff);
            recettesList.setAll(dao.rechercher(motCle, diffEnum));
        } catch (SQLException e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void ajouterRecette() {
        if (!validerFormulaire()) return;
        try {
            Recette r = construireRecette(new Recette());
            r.setIdAuteur(SessionManager.getInstance().getUtilisateur().getId());
            r.setIdCategorie(1);
            dao.ajouter(r);
            chargerRecettes();
            viderFormulaire();
            lblStatus.setText("Recette ajoutee !");
        } catch (SQLException e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void modifierRecette() {
        if (recetteSelectionnee == null || !validerFormulaire()) return;
        try {
            construireRecette(recetteSelectionnee);
            dao.modifier(recetteSelectionnee);
            chargerRecettes();
            lblStatus.setText("Recette modifiee !");
        } catch (SQLException e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void supprimerRecette() {
        if (recetteSelectionnee == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer " + recetteSelectionnee.getTitre() + " ?",
            ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            try {
                dao.supprimer(recetteSelectionnee.getId());
                chargerRecettes();
                viderFormulaire();
                lblStatus.setText("Recette supprimee.");
            } catch (SQLException e) {
                lblStatus.setText("Erreur : " + e.getMessage());
            }
        }
    }

    @FXML
    private void toggleFavori() {
        if (recetteSelectionnee == null) return;
        try {
            boolean newState = !recetteSelectionnee.isFavori();
            dao.toggleFavori(
                SessionManager.getInstance().getUtilisateur().getId(),
                recetteSelectionnee.getId(), newState);
            recetteSelectionnee.setFavori(newState);
            btnFavori.setText(newState ? "Retirer favori" : "Ajouter favori");
            lblStatus.setText(newState ? "Ajoute aux favoris" : "Retire des favoris");
        } catch (SQLException e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    private boolean validerFormulaire() {
        if (!ValidationUtil.titreValide(txtTitre.getText())) {
            lblStatus.setText("Titre invalide (3 a 200 caracteres).");
            return false;
        }
        if (!ValidationUtil.entierPositif(txtPreparation.getText())) {
            lblStatus.setText("Temps de preparation invalide.");
            return false;
        }
        if (!ValidationUtil.entierPositif(txtCuisson.getText())) {
            lblStatus.setText("Temps de cuisson invalide.");
            return false;
        }
        return true;
    }

    private Recette construireRecette(Recette r) {
        r.setTitre(ValidationUtil.capitaliser(txtTitre.getText()));
        r.setDescription(txtDescription != null ? txtDescription.getText() : "");
        r.setTempsPreparation(Integer.parseInt(txtPreparation.getText().trim()));
        r.setTempsCuisson(Integer.parseInt(txtCuisson.getText().trim()));
        r.setPortions(txtPortions != null
            ? Integer.parseInt(txtPortions.getText().trim()) : 4);
        r.setDifficulte(cbDiffForm != null
            ? cbDiffForm.getValue() : Recette.Difficulte.FACILE);
        return r;
    }

    private void remplirFormulaire(Recette r) {
        if (r == null) { viderFormulaire(); return; }
        txtTitre.setText(r.getTitre());
        if (txtDescription != null) txtDescription.setText(r.getDescription());
        txtPreparation.setText(String.valueOf(r.getTempsPreparation()));
        txtCuisson.setText(String.valueOf(r.getTempsCuisson()));
        if (txtPortions != null) txtPortions.setText(String.valueOf(r.getPortions()));
        if (cbDiffForm  != null) cbDiffForm.setValue(r.getDifficulte());
        btnFavori.setText(r.isFavori() ? "Retirer favori" : "Ajouter favori");
    }

    private void viderFormulaire() {
        txtTitre.clear();
        if (txtDescription != null) txtDescription.clear();
        txtPreparation.clear();
        txtCuisson.clear();
        if (txtPortions != null) txtPortions.clear();
        recetteSelectionnee = null;
    }
}