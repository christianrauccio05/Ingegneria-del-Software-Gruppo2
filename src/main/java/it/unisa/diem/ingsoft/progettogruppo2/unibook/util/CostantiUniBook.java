/**
 * @file CostantiUniBook.java
 * @brief Costanti di dominio e di configurazione globali dell'applicazione UniBook (requisiti ED3, IS1, FI2.5, FI3.1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.util;

import java.time.LocalTime;
import java.time.MonthDay;

/**
 * @brief Classe di utilità non istanziabile che raccoglie le costanti condivise del sistema.
 * @author Christian Rauccio
 */
public final class CostantiUniBook {

    /** @brief Carattere delimitatore utilizzato nei file CSV di persistenza. */
    public static final String DELIMITATORE_CSV = ";";

    /** @brief Percorso relativo del file CSV contenente l'anagrafica delle aule. */
    public static final String FILE_AULE = "data/aule.csv";

    /** @brief Percorso relativo del file CSV contenente l'anagrafica dei docenti. */
    public static final String FILE_DOCENTI = "data/docenti.csv";

    /** @brief Percorso relativo del file CSV contenente l'archivio delle prenotazioni. */
    public static final String FILE_PRENOTAZIONI = "data/prenotazioni.csv";

    /** @brief Orario di apertura del dipartimento per le attività prenotabili. */
    public static final LocalTime ORA_APERTURA = LocalTime.of(8, 30);

    /** @brief Orario di chiusura del dipartimento per le attività prenotabili. */
    public static final LocalTime ORA_CHIUSURA = LocalTime.of(18, 30);

    /** @brief Durata standard minima e granularità degli slot orari in minuti. */
    public static final int DURATA_SLOT_MINUTI = 60;

    /** @brief Margine di blocco automatico in minuti successivo a una prenotazione di tipo ESAME. */
    public static final int MINUTI_BLOCCO_POST_ESAME = 60;

    /** @brief Pattern standard ISO per la formattazione delle date nei file CSV. */
    public static final String FORMATO_DATA = "yyyy-MM-dd";

    /** @brief Pattern standard per la formattazione degli orari nei file CSV. */
    public static final String FORMATO_ORA = "HH:mm";

    /** @brief Giorno e mese di inizio del Primo Semestre accademico (1 Settembre). */
    public static final MonthDay INIZIO_PRIMO_SEMESTRE = MonthDay.of(9, 1);

    /** @brief Giorno e mese di fine del Primo Semestre accademico (31 Gennaio). */
    public static final MonthDay FINE_PRIMO_SEMESTRE = MonthDay.of(1, 31);

    /** @brief Giorno e mese di inizio del Secondo Semestre accademico (1 Febbraio). */
    public static final MonthDay INIZIO_SECONDO_SEMESTRE = MonthDay.of(2, 1);

    /** @brief Giorno e mese di fine del Secondo Semestre accademico (31 Luglio). */
    public static final MonthDay FINE_SECONDO_SEMESTRE = MonthDay.of(7, 31);

    /**
     * @brief Costruttore privato per impedire l'istanziazione della classe di utilità.
     */
    private CostantiUniBook() {
    }
}