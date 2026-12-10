package sn.isep.marche.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Dates saisies à l'écran au format jj/mm/aaaa (règles pures, testées sans fenêtre). */
public final class SaisieDate {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private SaisieDate() { }

    public static LocalDate parser(String saisie, String champ) throws MetierException {
        if (saisie == null || saisie.isBlank()) {
            throw new MetierException(champ + " est obligatoire (jj/mm/aaaa).");
        }
        try {
            return LocalDate.parse(saisie.trim(), FORMAT);
        } catch (DateTimeParseException e) {
            throw new MetierException(champ + " n'est pas une date valide (jj/mm/aaaa).");
        }
    }

    public static String formater(LocalDate d) {
        return d.format(FORMAT);
    }

    public static LocalDate debutDuMois(LocalDate aujourdhui) {
        return aujourdhui.withDayOfMonth(1);
    }

    public static LocalDate finDuMois(LocalDate aujourdhui) {
        return aujourdhui.withDayOfMonth(aujourdhui.lengthOfMonth());
    }
}
