package com.cuisine.dao;

import com.cuisine.model.Recette;
import com.cuisine.model.RecetteIngredient;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecetteDAO {

    private final Connection conn;

    public RecetteDAO() throws SQLException {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public int ajouter(Recette r) throws SQLException {
        String sql = "INSERT INTO recettes " +
            "(titre,description,temps_prep,temps_cuisson,portions," +
            "difficulte,id_categorie,id_auteur,image_path) " +
            "VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getTitre());
            ps.setString(2, r.getDescription());
            ps.setInt   (3, r.getTempsPreparation());
            ps.setInt   (4, r.getTempsCuisson());
            ps.setInt   (5, r.getPortions());
            ps.setString(6, r.getDifficulte().name());
            ps.setInt   (7, r.getIdCategorie());
            ps.setInt   (8, r.getIdAuteur());
            ps.setString(9, r.getImagePath());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) { r.setId(rs.getInt(1)); return r.getId(); }
        }
        return -1;
    }

    public List<Recette> getTous() throws SQLException {
        String sql =
            "SELECT r.*, c.nom AS cat_nom, " +
            "CONCAT(u.prenom,' ',u.nom) AS auteur_nom " +
            "FROM recettes r " +
            "LEFT JOIN categories   c ON r.id_categorie = c.id " +
            "LEFT JOIN utilisateurs u ON r.id_auteur    = u.id " +
            "ORDER BY r.date_creation DESC";
        List<Recette> liste = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapRow(rs));
        }
        return liste;
    }

    public List<Recette> rechercher(String motCle, Recette.Difficulte diff)
            throws SQLException {
        String sql =
            "SELECT r.*, c.nom AS cat_nom, " +
            "CONCAT(u.prenom,' ',u.nom) AS auteur_nom " +
            "FROM recettes r " +
            "LEFT JOIN categories   c ON r.id_categorie = c.id " +
            "LEFT JOIN utilisateurs u ON r.id_auteur    = u.id " +
            "WHERE (r.titre LIKE ? OR r.description LIKE ?) " +
            (diff != null ? "AND r.difficulte = ? " : "") +
            "ORDER BY r.titre";
        List<Recette> liste = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + (motCle != null ? motCle : "") + "%");
            ps.setString(2, "%" + (motCle != null ? motCle : "") + "%");
            if (diff != null) ps.setString(3, diff.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) liste.add(mapRow(rs));
        }
        return liste;
    }

    public void modifier(Recette r) throws SQLException {
        String sql =
            "UPDATE recettes SET titre=?,description=?,temps_prep=?," +
            "temps_cuisson=?,portions=?,difficulte=?,id_categorie=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getTitre());
            ps.setString(2, r.getDescription());
            ps.setInt   (3, r.getTempsPreparation());
            ps.setInt   (4, r.getTempsCuisson());
            ps.setInt   (5, r.getPortions());
            ps.setString(6, r.getDifficulte().name());
            ps.setInt   (7, r.getIdCategorie());
            ps.setInt   (8, r.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM recettes WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void toggleFavori(int idUser, int idRecette, boolean ajouter)
            throws SQLException {
        String sql = ajouter
            ? "INSERT IGNORE INTO favoris (id_user,id_recette) VALUES (?,?)"
            : "DELETE FROM favoris WHERE id_user=? AND id_recette=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.setInt(2, idRecette);
            ps.executeUpdate();
        }
    }

    public List<Recette> getFavoris(int idUser) throws SQLException {
        String sql =
            "SELECT r.*, c.nom AS cat_nom, " +
            "CONCAT(u.prenom,' ',u.nom) AS auteur_nom " +
            "FROM recettes r " +
            "JOIN favoris f ON r.id = f.id_recette AND f.id_user = ? " +
            "LEFT JOIN categories   c ON r.id_categorie = c.id " +
            "LEFT JOIN utilisateurs u ON r.id_auteur    = u.id";
        List<Recette> liste = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Recette rec = mapRow(rs);
                rec.setFavori(true);
                liste.add(rec);
            }
        }
        return liste;
    }

    private Recette mapRow(ResultSet rs) throws SQLException {
        Recette r = new Recette();
        r.setId(rs.getInt("id"));
        r.setTitre(rs.getString("titre"));
        r.setDescription(rs.getString("description"));
        r.setTempsPreparation(rs.getInt("temps_prep"));
        r.setTempsCuisson(rs.getInt("temps_cuisson"));
        r.setPortions(rs.getInt("portions"));
        r.setDifficulte(Recette.Difficulte.valueOf(rs.getString("difficulte")));
        r.setIdCategorie(rs.getInt("id_categorie"));
        r.setNomCategorie(rs.getString("cat_nom"));
        r.setIdAuteur(rs.getInt("id_auteur"));
        r.setNomAuteur(rs.getString("auteur_nom"));
        r.setImagePath(rs.getString("image_path"));
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null) r.setDateCreation(ts.toLocalDateTime());
        return r;
    }
}