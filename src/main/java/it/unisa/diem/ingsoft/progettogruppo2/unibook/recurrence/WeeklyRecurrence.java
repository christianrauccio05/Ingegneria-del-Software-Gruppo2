/**
* @file WeeklyRecurrence.java
* @brief Implementazione della ricorrenza settimanale (+7 giorni) tra due date (requisito FI3.1).
*/
package it.unisa.diem.ingsoft.progettogruppo2.unibook.recurrence;

import java.time.LocalDate;
import java.util.List;

/**
* @brief Strategia concreta che genera una serie di date a cadenza settimanale (intervalli di 7 giorni).
* @author Domenico Roseti
*/
public class WeeklyRecurrence implements RecurrencePolicy {

    /**     
    * @brief Genera la lista ordinata delle date a cadenza settimanale (+7 giorni) comprese tra dataInizio e dataFine.
    * @param[in] dataInizio Prima data della serie ricorrente (inclusa).
    * @param[in] dataFine Data limite entro cui generare le occorrenze settimanali (inclusa).
    * @return Lista cronologicamente ordinata delle date settimanali generate.
    * @pre dataInizio != null && dataFine != null && !dataInizio.isAfter(dataFine)
    * @post Il valore restituito non è null, il primo elemento coincide con dataInizio e ogni elemento successivo dista esattamente 7 giorni dal precedente senza superare dataFine.
    */
    @Override
    public List<LocalDate> generaDate(LocalDate dataInizio, LocalDate dataFine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}