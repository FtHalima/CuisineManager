package com.cuisine.controller;

import com.cuisine.dao.DatabaseConnection;
import com.cuisine.util.SessionManager;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.CheckBoxTableCell;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ListeCoursesController {

    // ── Classe interne définie EN PREMIER ──
    public static class CourseItem {
        public final int    id;
        public final String nom;
        public final String quantiteFormatee;
        public final SimpleBooleanProperty achete;

        public CourseItem(int id, String nom, double quantite,
                          String unite, boolean achete) {
            this.id  = id;
            this.nom = nom;
            String q = (quantite == (int) quantite)
                ? String.valueOf((int) quantite)
                : String.format("%.1f", quantite);
            this.quantiteFormatee = q + (unite != null ? " " + unite : "");
            this.achete = new SimpleBooleanProperty(achete);
        }
    }

    // ── Composants FXML ──
    @FXML private TableView<CourseItem>           tableItems;
    @FXML private TableColumn<CourseItem,Boolean> colAchete;
    @FXML private TableColumn<CourseItem,String>  colIngredient;
    @FXML private TableColumn<CourseItem,String>  colQuantite;
    @FXML private Label                           lblTotal;
    @FXML private Label                           lblStatus;
    @FXML private ProgressBar                     progressAchats;

    private ObservableList<CourseItem> items = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        tableItems.setEditable(true);

        colAchete.setCellValueFactory(c -> c.getValue().achete);
        colAchete.setCellFactory(CheckBoxTableCell.forTableColumn(colAchete));
        colAchete.setEditable(true);

        colIngredient.setCellValueFactory(
            c -> new SimpleStringProperty(c.getValue().nom));
        colQuantite.setCellValueFactory(
            c -> new SimpleStringProperty(c.getValue().quantiteFormatee));

        tableItems.setItems(items);
        charger();
    }

    public void charger() {
        items.clear();

        if (!SessionManager.getInstance().estConnecte()) return;

        int idUser = SessionManager.getInstance().getUtilisateur().getId();

        String sql =
            "SELECT lc.id, i.nom, lc.quantite, i.unite, lc.achete " +
            "FROM liste_courses lc " +
            "JOIN ingredients i ON lc.id_ingredient = i.id " +
            "WHERE lc.id_user = ? ORDER BY i.nom";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idUser);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                CourseItem item = new CourseItem(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getDouble("quantite"),
                    rs.getString("unite"),
                    rs.getBoolean("achete")
                );
                item.achete.addListener((obs, o, nv) -> majAchete(item.id, nv));
                items.add(item);
            }
            rs.close();
            ps.close();

            lblTotal.setText(items.size() + " article(s)");
            majProgression();

            if (items.isEmpty()) {
                lblStatus.setText("Generez la liste depuis le Planning !");
            } else {
                lblStatus.setText("Liste chargee !");
            }

        } catch (Exception e) {
            lblStatus.setText("Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void toutCocher() {
        items.forEach(i -> i.achete.set(true));
    }

    @FXML
    public void toutDecocher() {
        items.forEach(i -> i.achete.set(false));
    }

    @FXML
    public void viderListe() {
        if (!SessionManager.getInstance().estConnecte()) return;
        int idUser = SessionManager.getInstance().getUtilisateur().getId();
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM liste_courses WHERE id_user=?");
            ps.setInt(1, idUser);
            ps.executeUpdate();
            ps.close();
            items.clear();
            lblTotal.setText("0 article(s)");
            progressAchats.setProgress(0);
            lblStatus.setText("Liste videe.");
        } catch (Exception e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    private void majAchete(int id, boolean achete) {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE liste_courses SET achete=? WHERE id=?");
            ps.setBoolean(1, achete);
            ps.setInt(2, id);
            ps.executeUpdate();
            ps.close();
            majProgression();
        } catch (Exception e) {
            lblStatus.setText("Erreur : " + e.getMessage());
        }
    }

    private void majProgression() {
        if (items.isEmpty()) {
            progressAchats.setProgress(0);
            return;
        }
        long coches = items.stream().filter(i -> i.achete.get()).count();
        double prog = (double) coches / items.size();
        progressAchats.setProgress(prog);
        lblStatus.setText(coches + "/" + items.size() + " achetes");
    }
}