/**
 * @file TipologiaAttivita.java
 * @brief Enumerazione delle tipologie di attività prenotabili.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.model;

/**
 * 
 * @author Christian Rauccio
 */
public enum TipologiaAttivita {
    /**
     * @brief Attività di lezione frontale o esercitazione.
     */
    LEZIONE,
    
    /**
     * @brief Prova d'esame (comporta il blocco automatico dell'ora successiva).
     */
    ESAME,
    
    /**
     * @brief Seminario accademico o convegno.
     */
    SEMINARIO,
    
    /**
     * @brief Altro evento istituzionale.
     */
    ALTRO
}
