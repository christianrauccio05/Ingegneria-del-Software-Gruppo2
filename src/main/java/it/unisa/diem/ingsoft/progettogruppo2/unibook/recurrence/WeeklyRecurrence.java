/**
 * @file WeeklyRecurrence.java
 * @brief Implementazione della ricorrenza settimanale (+7 giorni) tra due date.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.recurrence;

import java.time.LocalDate;
import java.util.List;

public class WeeklyRecurrence implements RecurrencePolicy {

    @Override
    public List<LocalDate> generaDate(LocalDate dataInizio, LocalDate dataFine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
