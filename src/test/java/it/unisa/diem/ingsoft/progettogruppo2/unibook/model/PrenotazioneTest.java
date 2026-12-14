/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.model;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.util.CostantiUniBook;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per la classe di dominio {@link Prenotazione}.
 *
 * @author cestien
 */
public class PrenotazioneTest {

    private Aula aula;
    private Docente docente;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private Prenotazione prenotazione;

    public PrenotazioneTest() {
    }

    @BeforeEach
    public void setUp() {
        aula = new Aula("F1", "Aula Magna", "Edificio F", 0, 120, TipologiaAula.AULA, true);
        docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        data = LocalDate.of(2026, 10, 12);
        oraInizio = LocalTime.of(9, 30);
        oraFine = LocalTime.of(11, 30);
        prenotazione = new Prenotazione(
                "PREN-001",
                "F1",
                "m.rossi@unisa.it",
                aula,
                docente,
                TipologiaAttivita.LEZIONE,
                "Ingegneria del Software",
                data,
                oraInizio,
                oraFine,
                null
        );
    }

    @Test
    public void testGetId() {
        assertEquals("PREN-001", prenotazione.getId());
    }

    @Test
    public void testGetCodiceAula() {
        assertEquals("F1", prenotazione.getCodiceAula());
    }

    @Test
    public void testGetEmailDocente() {
        assertEquals("m.rossi@unisa.it", prenotazione.getEmailDocente());
    }

    @Test
    public void testGetAula() {
        assertEquals(aula, prenotazione.getAula());
    }

    @Test
    public void testSetAula() {
        Aula nuovaAula = new Aula("LAB1", "Laboratorio Informatico", "Edificio F3", 1, 40, TipologiaAula.LABORATORIO, true);
        prenotazione.setAula(nuovaAula);
        assertEquals(nuovaAula, prenotazione.getAula());
        assertEquals("LAB1", prenotazione.getCodiceAula());

        // Se l'aula viene rimossa dall'anagrafica (null), il codice storico resta preservato
        prenotazione.setAula(null);
        assertNull(prenotazione.getAula());
        assertEquals("LAB1", prenotazione.getCodiceAula());
    }

    @Test
    public void testGetDocente() {
        assertEquals(docente, prenotazione.getDocente());
    }

    @Test
    public void testSetDocente() {
        Docente nuovoDocente = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
        prenotazione.setDocente(nuovoDocente);
        assertEquals(nuovoDocente, prenotazione.getDocente());
        assertEquals("l.bianchi@unisa.it", prenotazione.getEmailDocente());

        // Se il docente viene rimosso dall'anagrafica (null), l'email storica resta preservata
        prenotazione.setDocente(null);
        assertNull(prenotazione.getDocente());
        assertEquals("l.bianchi@unisa.it", prenotazione.getEmailDocente());
    }

    @Test
    public void testGetTipologiaAttivita() {
        assertEquals(TipologiaAttivita.LEZIONE, prenotazione.getTipologiaAttivita());
    }

    @Test
    public void testSetTipologiaAttivita() {
        prenotazione.setTipologiaAttivita(TipologiaAttivita.ESAME);
        assertEquals(TipologiaAttivita.ESAME, prenotazione.getTipologiaAttivita());
    }

    @Test
    public void testGetNomeAttivita() {
        assertEquals("Ingegneria del Software", prenotazione.getNomeAttivita());
    }

    @Test
    public void testSetNomeAttivita() {
        prenotazione.setNomeAttivita("Programmazione II");
        assertEquals("Programmazione II", prenotazione.getNomeAttivita());
    }

    @Test
    public void testGetData() {
        assertEquals(LocalDate.of(2026, 10, 12), prenotazione.getData());
    }

    @Test
    public void testSetData() {
        LocalDate nuovaData = LocalDate.of(2026, 10, 19);
        prenotazione.setData(nuovaData);
        assertEquals(nuovaData, prenotazione.getData());
    }

    @Test
    public void testGetOraInizio() {
        assertEquals(LocalTime.of(9, 30), prenotazione.getOraInizio());
    }

    @Test
    public void testSetOraInizio() {
        LocalTime nuovoInizio = LocalTime.of(10, 30);
        prenotazione.setOraInizio(nuovoInizio);
        assertEquals(nuovoInizio, prenotazione.getOraInizio());
    }

    @Test
    public void testGetOraFine() {
        assertEquals(LocalTime.of(11, 30), prenotazione.getOraFine());
    }

    @Test
    public void testSetOraFine() {
        LocalTime nuovaFine = LocalTime.of(12, 30);
        prenotazione.setOraFine(nuovaFine);
        assertEquals(nuovaFine, prenotazione.getOraFine());
    }

    @Test
    public void testGetIdSerieRicorrente() {
        assertNull(prenotazione.getIdSerieRicorrente());

        Prenotazione ricorrente = new Prenotazione(
                "PREN-002", "F1", "m.rossi@unisa.it", aula, docente,
                TipologiaAttivita.LEZIONE, "Ingegneria del Software",
                data, oraInizio, oraFine, "SERIE-01"
        );
        assertEquals("SERIE-01", ricorrente.getIdSerieRicorrente());
    }

    @Test
    public void testIsRicorrente() {
        assertFalse(prenotazione.isRicorrente());

        Prenotazione serieVuota = new Prenotazione(
                "PREN-002", "F1", "m.rossi@unisa.it", aula, docente,
                TipologiaAttivita.LEZIONE, "Corso", data, oraInizio, oraFine, "   "
        );
        assertFalse(serieVuota.isRicorrente());

        Prenotazione ricorrente = new Prenotazione(
                "PREN-003", "F1", "m.rossi@unisa.it", aula, docente,
                TipologiaAttivita.LEZIONE, "Corso", data, oraInizio, oraFine, "SERIE-01"
        );
        assertTrue(ricorrente.isRicorrente());
    }

    @Test
    public void testGetOraFineEffettiva() {
        // Per LEZIONE, SEMINARIO e ALTRO coincide con oraFine
        prenotazione.setTipologiaAttivita(TipologiaAttivita.LEZIONE);
        assertEquals(LocalTime.of(11, 30), prenotazione.getOraFineEffettiva());

        prenotazione.setTipologiaAttivita(TipologiaAttivita.SEMINARIO);
        assertEquals(LocalTime.of(11, 30), prenotazione.getOraFineEffettiva());

        prenotazione.setTipologiaAttivita(TipologiaAttivita.ALTRO);
        assertEquals(LocalTime.of(11, 30), prenotazione.getOraFineEffettiva());

        // Per ESAME aggiunge il blocco post-esame (60 minuti)
        prenotazione.setTipologiaAttivita(TipologiaAttivita.ESAME);
        assertEquals(
                LocalTime.of(11, 30).plusMinutes(CostantiUniBook.MINUTI_BLOCCO_POST_ESAME),
                prenotazione.getOraFineEffettiva()
        );
    }

    @Test
    public void testEquals() {
        Prenotazione stessaIstanza = prenotazione;
        Prenotazione stessoId = new Prenotazione(
                "PREN-001", "F2", "g.verdi@unisa.it", null, null,
                TipologiaAttivita.ESAME, "Altro Esame",
                LocalDate.of(2026, 11, 5), LocalTime.of(14, 30), LocalTime.of(16, 30), "SERIE-99"
        );
        Prenotazione idDiverso = new Prenotazione(
                "PREN-002", "F1", "m.rossi@unisa.it", aula, docente,
                TipologiaAttivita.LEZIONE, "Ingegneria del Software",
                data, oraInizio, oraFine, null
        );

        assertTrue(prenotazione.equals(stessaIstanza));
        assertTrue(prenotazione.equals(stessoId));
        assertFalse(prenotazione.equals(idDiverso));
        assertFalse(prenotazione.equals(null));
        assertFalse(prenotazione.equals("PREN-001"));
    }

    @Test
    public void testHashCode() {
        Prenotazione stessoId = new Prenotazione(
                "PREN-001", "F2", "g.verdi@unisa.it", null, null,
                TipologiaAttivita.ESAME, "Altro Esame",
                LocalDate.of(2026, 11, 5), LocalTime.of(14, 30), LocalTime.of(16, 30), null
        );
        assertEquals(prenotazione.hashCode(), stessoId.hashCode());
    }

    @Test
    public void testToString() {
        assertEquals(
                "[LEZIONE] Ingegneria del Software - 2026-10-12 (09:30-11:30) - Aula F1",
                prenotazione.toString()
        );
    }
}