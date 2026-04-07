package com.cuisine.controller;

import com.cuisine.dao.PlanningDAO;
import com.cuisine.dao.RecetteDAO;
import com.cuisine.model.PlanningRepas;
import com.cuisine.model.Recette;
import com.cuisine.util.SessionManager;
import com.cuisine.util.ValidationUtil;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.time.*;
import java.util.*;

public class PlanningController {

    @FXML private Label     lblSemaine;
    @FXML private GridPane  gridPlanning;
    @FXML private ComboBox<Recette>              cbRecette;
    @FXML private ComboBox<PlanningRepas.Moment> cbMoment;
    @FXML private DatePicker dpDate;
    @FXML private TextField  txtPortions;
    @FXML private Label      lblStatus;

    private LocalDate semaineDebut;
    private PlanningDAO planningDAO;
    private RecetteDAO  recetteDAO;

    private static final PlanningRepas.Moment[] MOMENTS = PlanningRepas.Moment.values();
    private static final String[] JOURS = {"Lun","Mar","Mer","Jeu","Ven","Sam","Dim"};

    @FXML
    public void initialize() {
        try {
            planningDAO  = new PlanningDAO();
            recetteDAO   = new RecetteDAO();
            semaineDebut = LocalDate.now().with(DayOfWeek.MONDAY);
            cbMoment.getItems().addAll(MOMENTS);
            cbMoment.setValue(PlanningRepas.Moment.DEJEUNER);
            txtPortions.setText("4");
            dpDate.setValue(LocalDate.now());
            chargerRecettes();
            afficherSemaine();
        } catch (SQLException e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML private void semainePrecedente() {
        semaineDebut = semaineDebut.minusWeeks(1);
        afficherSemaine();
    }

    @FXML private void semaineSuivante() {
        semaineDebut = semaineDebut.plusWeeks(1);
        afficherSemaine();
    }

    @FXML
    private void ajouterRepas() {
        Recette rec            = cbRecette.getValue();
        PlanningRepas.Moment m = cbMoment.getValue();
        LocalDate date         = dpDate.getValue();
        if (rec == null || m == null || date == null) {
            lblStatus.setText("Remplir tous les champs.");
            return;
        }
        if (!ValidationUtil.entierPositif(txtPortions.getText())) {
            lblStatus.setText("Portions invalides.");
            return;
        }
        try {
            PlanningRepas p = new PlanningRepas(
                SessionManager.getInstance().getUtilisateur().getId(),
                rec.getId(), date, m,
                Integer.parseInt(txtPortions.getText().trim())
            );
            planningDAO.ajouter(p);
            afficherSemaine();
            lblStatus.setText("Repas ajoute !");
        } catch (SQLException e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void genererListeCourses() {
        try {
            planningDAO.genererListeCourses(
                SessionManager.getInstance().getUtilisateur().getId(),
                semaineDebut
            );
            lblStatus.setText("Liste de courses generee !");
        } catch (SQLException e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    private void afficherSemaine() {
        lblSemaine.setText(
            "Semaine du " + ValidationUtil.formatDate(semaineDebut) +
            " au "        + ValidationUtil.formatDate(semaineDebut.plusDays(6))
        );
        gridPlanning.getChildren().clear();

        for (int j = 0; j < 7; j++) {
            LocalDate jour = semaineDebut.plusDays(j);
            Label lj = new Label(JOURS[j] + " " + jour.getDayOfMonth());
            lj.setStyle("-fx-font-weight:bold;-fx-padding:4;");
            gridPlanning.add(lj, j + 1, 0);
        }
        for (int i = 0; i < MOMENTS.length; i++) {
            Label lm = new Label(MOMENTS[i].getLabel());
            lm.setStyle("-fx-font-size:11px;-fx-padding:4;");
            gridPlanning.add(lm, 0, i + 1);
        }

        try {
            int idUser = SessionManager.getInstance().getUtilisateur().getId();
            List<PlanningRepas> repas = planningDAO.getSemaine(idUser, semaineDebut);
            for (int i = 0; i < MOMENTS.length; i++) {
                for (int j = 0; j < 7; j++) {
                    LocalDate jour           = semaineDebut.plusDays(j);
                    PlanningRepas.Moment mom = MOMENTS[i];
                    Optional<PlanningRepas> cell = repas.stream()
                        .filter(r -> r.getDateRepas().equals(jour)
                                  && r.getMoment() == mom)
                        .findFirst();
                    VBox vbox = new VBox(4);
                    vbox.setPadding(new Insets(4));
                    vbox.setMinWidth(90);
                    vbox.setMinHeight(50);
                    if (cell.isPresent()) {
                        PlanningRepas pr = cell.get();
                        Label lt = new Label(pr.getTitreRecette());
                        lt.setStyle("-fx-font-size:10px;-fx-font-weight:bold;");
                        lt.setWrapText(true);
                        Button del = new Button("X");
                        del.setStyle("-fx-font-size:9px;");
                        final int pid = pr.getId();
                        del.setOnAction(e -> {
                            try {
                                planningDAO.supprimer(pid);
                                afficherSemaine();
                            } catch (SQLException ex) {
                                lblStatus.setText("Erreur : " + ex.getMessage());
                            }
                        });
                        vbox.getChildren().addAll(lt, del);
                        vbox.setStyle(
                            "-fx-background-color:#FFF3E0;" +
                            "-fx-border-color:#FFB74D;" +
                            "-fx-border-radius:4;" +
                            "-fx-background-radius:4;");
                    } else {
                        vbox.setStyle(
                            "-fx-background-color:#F5F5F5;" +
                            "-fx-border-color:#E0E0E0;" +
                            "-fx-border-radius:4;" +
                            "-fx-background-radius:4;");
                    }
                    gridPlanning.add(vbox, j + 1, i + 1);
                }
            }
        } catch (SQLException e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    private void chargerRecettes() throws SQLException {
        List<Recette> liste = recetteDAO.getTous();
        cbRecette.getItems().setAll(liste);
        if (!liste.isEmpty()) cbRecette.setValue(liste.get(0));
    }
}