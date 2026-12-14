/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ConflittoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAttivita;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per il rilevatore di conflitti temporali {@link ConflictChecker}.
 *
 * @author domenicoroseti
 */
public class ConflictCheckerTest {

    private ConflictChecker conflictChecker;
    private Aula aulaF01;
    private Aula aulaF02;
    private Docente docenteRossi;
    private Docente docenteBianchi;
    private LocalDate dataTest;

    public ConflictCheckerTest() {
    }

    @BeforeEach
    public void setUp() {
        conflictChecker = new ConflictChecker();
        aulaF01 = new Aula("F-01", "Aula F1", "F", 0, 220, TipologiaAula.AULA, true);
        aulaF02 = new Aula("F-02", "Aula F2", "F", 0, 180, TipologiaAula.AULA, true);
        docenteRossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docenteBianchi = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
        dataTest = LocalDate.of(2026, 12, 14);
    }

    @Test
    public void testVerificaConflitti() {
        Prenotazione lezioneMattina = creaPrenotazione(
                "PREN-01", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(8, 30), LocalTime.of(10, 30)
        );
        List<Prenotazione> esistenti = Collections.singletonList(lezioneMattina);

        // Lista esistenti vuota -> nessun conflitto
        assertDoesNotThrow(() ->
            conflictChecker.verificaConflitti(lezioneMattina, Collections.emptyList(), null));

        // Slot contiguo successivo nella stessa aula e con lo stesso docente -> consentito
        Prenotazione lezioneContigua = creaPrenotazione(
                "PREN-02", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(10, 30), LocalTime.of(12, 30)
        );
        assertDoesNotThrow(() ->
            conflictChecker.verificaConflitti(lezioneContigua, esistenti, null));

        // Stessa fascia oraria ma in data diversa -> consentito
        Prenotazione altroGiorno = creaPrenotazione(
                "PREN-03", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                dataTest.plusDays(1), LocalTime.of(8, 30), LocalTime.of(10, 30)
        );
        assertDoesNotThrow(() ->
            conflictChecker.verificaConflitti(altroGiorno, esistenti, null));

        // Stessa data e stessa fascia oraria ma aula diversa e docente diverso -> consentito
        Prenotazione altraAulaAltroDocente = creaPrenotazione(
                "PREN-04", aulaF02, docenteBianchi, TipologiaAttivita.SEMINARIO,
                dataTest, LocalTime.of(8, 30), LocalTime.of(10, 30)
        );
        assertDoesNotThrow(() ->
            conflictChecker.verificaConflitti(altraAulaAltroDocente, esistenti, null));
    }

    @Test
    public void testSovrapposizioneAula() {
        Prenotazione esistente = creaPrenotazione(
                "PREN-01", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(9, 30), LocalTime.of(11, 30)
        );
        List<Prenotazione> esistenti = Collections.singletonList(esistente);

        // Sovrapposizione identica con docente diverso
        Prenotazione identica = creaPrenotazione(
                "PREN-02", aulaF01, docenteBianchi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(9, 30), LocalTime.of(11, 30)
        );
        assertThrows(ConflittoException.class, () ->
            conflictChecker.verificaConflitti(identica, esistenti, null));

        // Sovrapposizione parziale in testa
        Prenotazione parzialeTesta = creaPrenotazione(
                "PREN-03", aulaF01, docenteBianchi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(8, 30), LocalTime.of(10, 30)
        );
        assertThrows(ConflittoException.class, () ->
            conflictChecker.verificaConflitti(parzialeTesta, esistenti, null));

        // Sovrapposizione parziale in coda
        Prenotazione parzialeCoda = creaPrenotazione(
                "PREN-04", aulaF01, docenteBianchi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(10, 30), LocalTime.of(12, 30)
        );
        assertThrows(ConflittoException.class, () ->
            conflictChecker.verificaConflitti(parzialeCoda, esistenti, null));

        // Verifica confronto case-insensitive sul codice aula (es. record storico senza riferimento Aula)
        Prenotazione codiceLowerCase = new Prenotazione(
                "PREN-05", "f-01", "l.bianchi@unisa.it", null, docenteBianchi,
                TipologiaAttivita.ALTRO, "Riunione", dataTest,
                LocalTime.of(9, 30), LocalTime.of(10, 30), null
        );
        assertThrows(ConflittoException.class, () ->
            conflictChecker.verificaConflitti(codiceLowerCase, esistenti, null));
    }

    @Test
    public void testSovrapposizioneDocente() {
        Prenotazione esistente = creaPrenotazione(
                "PREN-01", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(10, 30), LocalTime.of(12, 30)
        );
        List<Prenotazione> esistenti = Collections.singletonList(esistente);

        // Stesso docente impegnato in un'altra aula nello stesso orario -> conflitto
        Prenotazione altraAulaStessoDocente = creaPrenotazione(
                "PREN-02", aulaF02, docenteRossi, TipologiaAttivita.SEMINARIO,
                dataTest, LocalTime.of(11, 30), LocalTime.of(13, 30)
        );
        assertThrows(ConflittoException.class, () ->
            conflictChecker.verificaConflitti(altraAulaStessoDocente, esistenti, null));

        // Confronto case-insensitive sull'e-mail del docente
        Prenotazione emailUpperCase = new Prenotazione(
                "PREN-03", "F-02", "M.ROSSI@UNISA.IT", aulaF02, null,
                TipologiaAttivita.LEZIONE, "Corso", dataTest,
                LocalTime.of(10, 30), LocalTime.of(11, 30), null
        );
        assertThrows(ConflittoException.class, () ->
            conflictChecker.verificaConflitti(emailUpperCase, esistenti, null));
    }

    @Test
    public void testBloccoPostEsame60Minuti() {
        // Esame esistente 08:30 - 10:30 -> blocco post-esame attivo fino alle 11:30 sulla stessa aula
        Prenotazione esameEsistente = creaPrenotazione(
                "PREN-01", aulaF01, docenteRossi, TipologiaAttivita.ESAME,
                dataTest, LocalTime.of(8, 30), LocalTime.of(10, 30)
        );
        List<Prenotazione> esistenti = Collections.singletonList(esameEsistente);

        // Nuova prenotazione nella stessa aula alle 10:30 (dentro i 60 min di tolleranza) -> conflitto
        Prenotazione duranteTolleranza = creaPrenotazione(
                "PREN-02", aulaF01, docenteBianchi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(10, 30), LocalTime.of(12, 30)
        );
        assertThrows(ConflittoException.class, () ->
            conflictChecker.verificaConflitti(duranteTolleranza, esistenti, null));

        // Nuova prenotazione nella stessa aula alle 11:30 (esattamente allo scadere dei 60 min) -> consentito
        Prenotazione dopoTolleranza = creaPrenotazione(
                "PREN-03", aulaF01, docenteBianchi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(11, 30), LocalTime.of(13, 30)
        );
        assertDoesNotThrow(() ->
            conflictChecker.verificaConflitti(dopoTolleranza, esistenti, null));

        // Il margine post-esame vale solo per l'aula: lo stesso docente puÃ² insegnare in un'altra aula alle 10:30
        Prenotazione stessoDocenteAltraAula = creaPrenotazione(
                "PREN-04", aulaF02, docenteRossi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(10, 30), LocalTime.of(12, 30)
        );
        assertDoesNotThrow(() ->
            conflictChecker.verificaConflitti(stessoDocenteAltraAula, esistenti, null));

        // Caso simmetrico: nuovo Esame (09:30 - 11:30, fine effettiva 12:30) prima di una lezione alle 11:30 -> conflitto
        Prenotazione lezioneSuccessiva = creaPrenotazione(
                "PREN-05", aulaF01, docenteBianchi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(11, 30), LocalTime.of(13, 30)
        );
        Prenotazione nuovoEsamePrimaDiLezione = creaPrenotazione(
                "PREN-06", aulaF01, docenteRossi, TipologiaAttivita.ESAME,
                dataTest, LocalTime.of(9, 30), LocalTime.of(11, 30)
        );
        assertThrows(ConflittoException.class, () ->
            conflictChecker.verificaConflitti(nuovoEsamePrimaDiLezione, Collections.singletonList(lezioneSuccessiva), null));

        // Esame nell'ultimo slot del pomeriggio (17:30 - 18:30) -> consentito
        Prenotazione esameUltimoSlot = creaPrenotazione(
                "PREN-07", aulaF01, docenteRossi, TipologiaAttivita.ESAME,
                dataTest, LocalTime.of(17, 30), LocalTime.of(18, 30)
        );
        assertDoesNotThrow(() ->
            conflictChecker.verificaConflitti(esameUltimoSlot, Collections.emptyList(), null));
    }

    @Test
    public void testModificaConIdDaIgnorare() {
        Prenotazione p1 = creaPrenotazione(
                "PREN-01", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(8, 30), LocalTime.of(10, 30)
        );
        Prenotazione p2 = creaPrenotazione(
                "PREN-02", aulaF01, docenteBianchi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(11, 30), LocalTime.of(13, 30)
        );
        List<Prenotazione> esistenti = Arrays.asList(p1, p2);

        // Modifica di PREN-01 estendendola fino alle 11:30 ignorando se stessa -> consentito
        Prenotazione p1ModificataValida = creaPrenotazione(
                "PREN-01", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(8, 30), LocalTime.of(11, 30)
        );
        assertDoesNotThrow(() ->
            conflictChecker.verificaConflitti(p1ModificataValida, esistenti, "PREN-01"));

        // Modifica di PREN-01 invadendo la fascia di PREN-02 (11:30 - 13:30) -> conflitto comunque rilevato
        Prenotazione p1ModificataInConflitto = creaPrenotazione(
                "PREN-01", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                dataTest, LocalTime.of(8, 30), LocalTime.of(12, 30)
        );
        assertThrows(ConflittoException.class, () ->
            conflictChecker.verificaConflitti(p1ModificataInConflitto, esistenti, "PREN-01"));
    }

    private Prenotazione creaPrenotazione(String id, Aula aula, Docente docente,
                                          TipologiaAttivita tipologia, LocalDate data,
                                          LocalTime inizio, LocalTime fine) {
        return new Prenotazione(
                id,
                aula.getCodice(),
                docente.getEmail(),
                aula,
                docente,
                tipologia,
                "Attivita " + id,
                data,
                inizio,
                fine,
                null
        );
    }
}