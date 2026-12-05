/**
 * @file RecurrencePolicy.java
 * @brief Interfaccia per le strategie di generazione di date ricorrenti.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.recurrence;

import java.time.LocalDate;
import java.util.List;

public interface RecurrencePolicy {

    /**
     * @brief Genera la lista ordinata delle date comprese nell'intervallo specificato.
     * @param dataInizio Prima data della serie.
     * @param dataFine Data limite inclusa della serie.
     * @return Lista delle date generate.
     */
    List<LocalDate> generaDate(LocalDate dataInizio, LocalDate dataFine);
}
