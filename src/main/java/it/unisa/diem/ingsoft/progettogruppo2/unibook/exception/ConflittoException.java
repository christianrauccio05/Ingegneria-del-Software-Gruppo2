/**
 * @file ConflittoException.java
 * @brief Eccezione lanciata quando una prenotazione genera sovrapposizioni temporali o viola il blocco post-esame.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.exception;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Eccezione checked che segnala conflitti su aula, docente o margine post-esame.
 * @author Christian Rauccio
 */
public class ConflittoException extends Exception {

    private final List<LocalDate> dateInConflitto;

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo.
     * @param[in] message Messaggio di errore descrittivo.
     * @post `getMessage().equals(message) && getDateInConflitto().isEmpty()`
     */
    public ConflittoException(String message) {
        super(message);
        this.dateInConflitto = Collections.emptyList();
    }

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo e l'elenco delle date in conflitto.
     * @param[in] message Messaggio di errore descrittivo.
     * @param[in] dateInConflitto Lista delle date in cui si è verificato un conflitto (per serie ricorrenti).
     * @post `getMessage().equals(message)`
     */
    public ConflittoException(String message, List<LocalDate> dateInConflitto) {
        super(message);
        this.dateInConflitto = (dateInConflitto == null)
                ? Collections.<LocalDate>emptyList()
                : Collections.unmodifiableList(new ArrayList<LocalDate>(dateInConflitto));
    }

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo e la causa originale.
     * @param[in] message Messaggio di errore descrittivo.
     * @param[in] cause Eccezione originale che ha causato l'errore.
     * @post `getMessage().equals(message) && getCause() == cause && getDateInConflitto().isEmpty()`
     */
    public ConflittoException(String message, Throwable cause) {
        super(message, cause);
        this.dateInConflitto = Collections.emptyList();
    }

    /**
     * @brief Restituisce l'elenco immutabile delle date in cui si è verificato un conflitto.
     * @return Lista non modificabile delle date in conflitto (vuota se non applicabile).
     */
    public List<LocalDate> getDateInConflitto() {
        return this.dateInConflitto;
    }
}



