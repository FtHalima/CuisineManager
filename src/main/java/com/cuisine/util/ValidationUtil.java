package com.cuisine.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern MOT_DE_PASSE_PATTERN =
        Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{6,}$");

    private static final DateTimeFormatter DATE_FR =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ValidationUtil() {}

    public static boolean emailValide(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean motDePasseValide(String mdp) {
        return mdp != null && MOT_DE_PASSE_PATTERN.matcher(mdp).matches();
    }

    public static boolean titreValide(String titre) {
        return titre != null && !titre.isBlank()
            && titre.length() >= 3 && titre.length() <= 200;
    }

    public static boolean entierPositif(String valeur) {
        try {
            return Integer.parseInt(valeur.trim()) >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FR) : "";
    }

    public static String capitaliser(String texte) {
        if (texte == null || texte.isBlank()) return texte;
        String[] mots = texte.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String mot : mots) {
            if (!mot.isEmpty()) {
                sb.append(Character.toUpperCase(mot.charAt(0)))
                  .append(mot.substring(1)).append(" ");
            }
        }
        return sb.toString().trim();
    }

    public static String formatMinutes(int minutes) {
        if (minutes <= 0) return "0 min";
        long h = minutes / 60, m = minutes % 60;
        if (h == 0) return m + " min";
        if (m == 0) return h + "h";
        return h + "h " + m + "min";
    }
}