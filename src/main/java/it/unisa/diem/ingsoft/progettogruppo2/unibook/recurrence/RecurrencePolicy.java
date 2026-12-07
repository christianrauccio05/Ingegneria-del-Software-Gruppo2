/**
* @file RecurrencePolicy.java
* @brief Interfaccia per le strategie di generazione di date ricorrenti (requisito FI3.1).
*/
package it.unisa.diem.ingsoft.progettogruppo2.unibook.recurrence;

import java.time.LocalDate;
import java.util.List;

/**
* @brief Contratto per la generazione delle occorrenze temporali di una prenotazione ricorrente (pattern Strategy).
* @author Domenico Roseti
*/
public interface RecurrencePolicy {

    /**
    * @brief Genera la lista ordinata delle date comprese nell'intervallo specificato secondo la regola di ricorrenza.
    * @param[in] dataInizio Prima data della serie ricorrente (inclusa).
    * @param[in] dataFine Data limite entro cui generare le occorrenze (inclusa).
    * @return Lista cronologicamente ordinata delle date generate.
    * @pre dataInizio != null && dataFine != null && !dataInizio.isAfter(dataFine)
    * @post Il valore restituito non è null, contiene almeno dataInizio ed è ordinato in senso strettamente crescente senza superare dataFine.
    */
    List<LocalDate> generaDate(LocalDate dataInizio, LocalDate dataFine);
}