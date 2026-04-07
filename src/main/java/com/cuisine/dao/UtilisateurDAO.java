package com.cuisine.dao;

import com.cuisine.model.Utilisateur;
import com.cuisine.util.SecurityUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    private final Connection conn;

    public UtilisateurDAO() throws SQLException {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    public Utilisateur authentifier(String email, String motDePasse)
            throws SQLException {
       // String hash = SecurityUtil.sha256(motDePasse);
        String hash = motDePasse;
        String sql  = "SELECT * FROM utilisateurs WHERE email=? AND mot_de_passe=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, hash);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    public int ajouter(Utilisateur u, String motDePasseClair) throws SQLException {
        String sql = "INSERT INTO utilisateurs " +
                     "(nom,prenom,email,mot_de_passe,role) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, SecurityUtil.sha256(motDePasseClair));
            ps.setString(5, u.getRole().name());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) { u.setId(rs.getInt(1)); return u.getId(); }
        }
        return -1;
    }

    public List<Utilisateur> getTous() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT * FROM utilisateurs ORDER BY nom")) {
            while (rs.next()) liste.add(mapRow(rs));
        }
        return liste;
    }

    public void modifier(Utilisateur u) throws SQLException {
        String sql = "UPDATE utilisateurs SET nom=?,prenom=?,email=?,role=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getRole().name());
            ps.setInt   (5, u.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM utilisateurs WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public boolean emailExiste(String email) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM utilisateurs WHERE email=?")) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private Utilisateur mapRow(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setRole(Utilisateur.Role.valueOf(rs.getString("role")));
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null) u.setDateCreation(ts.toLocalDateTime());
        return u;
    }
}