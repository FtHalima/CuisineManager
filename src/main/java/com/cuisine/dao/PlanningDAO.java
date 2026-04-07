package com.cuisine.dao;

import com.cuisine.model.PlanningRepas;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PlanningDAO {

    private final Connection conn;

    public PlanningDAO() throws SQLException {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public int ajouter(PlanningRepas p) throws SQLException {
        String sql = "INSERT INTO planning_repas " +
                     "(id_user,id_recette,date_repas,moment,portions) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, p.getIdUser());
            ps.setInt   (2, p.getIdRecette());
            ps.setDate  (3, Date.valueOf(p.getDateRepas()));
            ps.setString(4, p.getMoment().name());
            ps.setInt   (5, p.getPortions());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) { p.setId(rs.getInt(1)); return p.getId(); }
        }
        return -1;
    }

    public List<PlanningRepas> getSemaine(int idUser, LocalDate debut)
            throws SQLException {
        String sql =
            "SELECT pr.*, r.titre AS titre_recette " +
            "FROM planning_repas pr " +
            "JOIN recettes r ON pr.id_recette = r.id " +
            "WHERE pr.id_user=? AND pr.date_repas BETWEEN ? AND ? " +
            "ORDER BY pr.date_repas";
        List<PlanningRepas> liste = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt (1, idUser);
            ps.setDate(2, Date.valueOf(debut));
            ps.setDate(3, Date.valueOf(debut.plusDays(6)));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                PlanningRepas p = new PlanningRepas();
                p.setId(rs.getInt("id"));
                p.setIdUser(rs.getInt("id_user"));
                p.setIdRecette(rs.getInt("id_recette"));
                p.setTitreRecette(rs.getString("titre_recette"));
                p.setDateRepas(rs.getDate("date_repas").toLocalDate());
                p.setMoment(PlanningRepas.Moment.valueOf(rs.getString("moment")));
                p.setPortions(rs.getInt("portions"));
                liste.add(p);
            }
        }
        return liste;
    }

    public void supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM planning_repas WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void genererListeCourses(int idUser, LocalDate debut)
            throws SQLException {

        // Supprimer l'ancienne liste
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM liste_courses WHERE id_user=?")) {
            ps.setInt(1, idUser);
            ps.executeUpdate();
        }

        // Vérifier s'il y a des repas planifiés
        String checkSql =
            "SELECT COUNT(*) FROM planning_repas " +
            "WHERE id_user=? AND date_repas BETWEEN ? AND ?";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt (1, idUser);
            ps.setDate(2, Date.valueOf(debut));
            ps.setDate(3, Date.valueOf(debut.plusDays(6)));
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("Aucun repas planifie cette semaine.");
                return;
            }
        }

        // Générer la liste
        String sql =
            "INSERT INTO liste_courses (id_user, id_ingredient, quantite) " +
            "SELECT pr.id_user, ri.id_ingredient, " +
            "SUM(ri.quantite * pr.portions / r.portions) " +
            "FROM planning_repas pr " +
            "JOIN recettes r ON pr.id_recette = r.id " +
            "JOIN recette_ingredients ri ON ri.id_recette = r.id " +
            "WHERE pr.id_user=? AND pr.date_repas BETWEEN ? AND ? " +
            "GROUP BY pr.id_user, ri.id_ingredient";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt (1, idUser);
            ps.setDate(2, Date.valueOf(debut));
            ps.setDate(3, Date.valueOf(debut.plusDays(6)));
            int rows = ps.executeUpdate();
            System.out.println("Lignes inserees dans liste_courses : " + rows);
        }
    }
}