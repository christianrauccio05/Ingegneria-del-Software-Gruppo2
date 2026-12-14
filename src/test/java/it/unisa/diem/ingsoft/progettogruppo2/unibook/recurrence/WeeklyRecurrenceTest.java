/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.recurrence;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per la strategia di ricorrenza settimanale {@link WeeklyRecurrence}.
 *
 * @author domenicoroseti
 */
public class WeeklyRecurrenceTest {

    private RecurrencePolicy recurrencePolicy;

    public WeeklyRecurrenceTest() {
    }

    @BeforeEach
    public void setUp() {
        recurrencePolicy = new WeeklyRecurrence();
    }

    @Test
    public void testGeneraDate() {
        // 1. Caso nominale su piÃ¹ settimane con estremo finale incluso (multiplo esatto di +7 giorni)
        LocalDate inizio = LocalDate.of(2026, 11, 30);
        LocalDate fineEsatta = LocalDate.of(2026, 12, 21);

        List<LocalDate> serieEsatta = recurrencePolicy.generaDate(inizio, fineEsatta);
        assertNotNull(serieEsatta);
        assertEquals(
                Arrays.asList(
                        LocalDate.of(2026, 11, 30),
                        LocalDate.of(2026, 12, 7),
                        LocalDate.of(2026, 12, 14),
                        LocalDate.of(2026, 12, 21)
                ),
                serieEsatta
        );

        // 2. Intervallo in cui dataFine non cade esattamente a +7 giorni dall'ultima occorrenza
        LocalDate fineIntermedia = LocalDate.of(2026, 12, 18);
        List<LocalDate> serieTronca = recurrencePolicy.generaDate(inizio, fineIntermedia);
        assertEquals(
                Arrays.asList(
                        LocalDate.of(2026, 11, 30),
                        LocalDate.of(2026, 12, 7),
                        LocalDate.of(2026, 12, 14)
                ),
                serieTronca
        );

        // 3. Caso limite: dataInizio == dataFine -> lista con la sola data iniziale
        List<LocalDate> singolaData = recurrencePolicy.generaDate(inizio, inizio);
        assertEquals(Collections.singletonList(inizio), singolaData);

        // 4. Scavalcamento di fine anno e gestione anno bisestile (2028)
        List<LocalDate> cavalloAnno = recurrencePolicy.generaDate(
                LocalDate.of(2026, 12, 21),
                LocalDate.of(2027, 1, 11)
        );
        assertEquals(
                Arrays.asList(
                        LocalDate.of(2026, 12, 21),
                        LocalDate.of(2026, 12, 28),
                        LocalDate.of(2027, 1, 4),
                        LocalDate.of(2027, 1, 11)
                ),
                cavalloAnno
        );

        List<LocalDate> annoBisestile = recurrencePolicy.generaDate(
                LocalDate.of(2028, 2, 21),
                LocalDate.of(2028, 3, 6)
        );
        assertEquals(
                Arrays.asList(
                        LocalDate.of(2028, 2, 21),
                        LocalDate.of(2028, 2, 28),
                        LocalDate.of(2028, 3, 6)
                ),
                annoBisestile
        );

        // 5. Violazione delle precondizioni (date nulle o dataInizio successiva a dataFine)
        assertThrows(IllegalArgumentException.class, () ->
            recurrencePolicy.generaDate(null, fineEsatta));
        assertThrows(IllegalArgumentException.class, () ->
            recurrencePolicy.generaDate(inizio, null));
        assertThrows(IllegalArgumentException.class, () ->
            recurrencePolicy.generaDate(fineEsatta, inizio));
    }
}