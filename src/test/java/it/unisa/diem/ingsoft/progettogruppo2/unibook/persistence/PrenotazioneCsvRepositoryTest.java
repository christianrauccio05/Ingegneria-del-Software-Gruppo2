/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAttivita;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per il repository CSV delle prenotazioni {@link PrenotazioneCsvRepository}.
 *
 * @author marco
 */
public class PrenotazioneCsvRepositoryTest {

    @TempDir
    Path tempDir;

    private Path csvFile;
    private Aula aulaF01;
    private Docente docenteRossi;
    private Map<String, Aula> mappaAule;
    private Map<String, Docente> mappaDocenti;
    private PrenotazioneCsvRepository repository;

    public PrenotazioneCsvRepositoryTest() {
    }

    @BeforeEach
    public void setUp() {
        csvFile = tempDir.resolve("prenotazioni.csv");
        aulaF01 = new Aula("F-01", "Aula F1", "F", 0, 220, TipologiaAula.AULA, true);
        docenteRossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        mappaAule = new HashMap<>();
        mappaAule.put("F-01", aulaF01);

        mappaDocenti = new HashMap<>();
        mappaDocenti.put("m.rossi@unisa.it", docenteRossi);

        repository = new PrenotazioneCsvRepository(csvFile, mappaAule, mappaDocenti);
    }

    @Test
    public void testGetHeaderCsv() {
        assertEquals(
                "id;codiceAula;emailDocente;tipologiaAttivita;denominazione;data;oraInizio;oraFine;idSerieRicorrente",
                repository.getHeaderCsv()
        );
    }

    @Test
    public void testToCsvRow() {
        // Prenotazione singola (idSerieRicorrente null -> campo vuoto dopo l'ultimo ';')
        Prenotazione singola = new Prenotazione(
                "PREN-001",
                "F-01",
                "m.rossi@unisa.it",
                aulaF01,
                docenteRossi,
                TipologiaAttivita.LEZIONE,
                "Ingegneria del Software",
                LocalDate.of(2026, 12, 14),
                LocalTime.of(8, 30),
                LocalTime.of(10, 30),
                null
        );
        assertEquals(
                "PREN-001;F-01;m.rossi@unisa.it;LEZIONE;Ingegneria del Software;2026-12-14;08:30;10:30;",
                repository.toCsvRow(singola)
        );

        // Prenotazione ricorrente e storica (con aula e docente rimossi -> riferimenti null)
        Prenotazione ricorrenteStorica = new Prenotazione(
                "PREN-002",
                "E-99",
                "ex.docente@unisa.it",
                null,
                null,
                TipologiaAttivita.ESAME,
                "Appello di Analisi I",
                LocalDate.of(2026, 12, 15),
                LocalTime.of(14, 30),
                LocalTime.of(16, 30),
                "SERIE-01"
        );
        assertEquals(
                "PREN-002;E-99;ex.docente@unisa.it;ESAME;Appello di Analisi I;2026-12-15;14:30;16:30;SERIE-01",
                repository.toCsvRow(ricorrenteStorica)
        );
    }

    @Test
    public void testFromCsvRow() throws Exception {
        // 1. Prenotazione singola con aula e docente presenti in anagrafica
        Prenotazione p1 = repository.fromCsvRow(
                "PREN-001;F-01;m.rossi@unisa.it;LEZIONE;Ingegneria del Software;2026-12-14;08:30;10:30;"
        );
        assertEquals("PREN-001", p1.getId());
        assertEquals("F-01", p1.getCodiceAula());
        assertEquals("m.rossi@unisa.it", p1.getEmailDocente());
        assertEquals(aulaF01, p1.getAula());
        assertEquals(docenteRossi, p1.getDocente());
        assertEquals(TipologiaAttivita.LEZIONE, p1.getTipologiaAttivita());
        assertEquals("Ingegneria del Software", p1.getNomeAttivita());
        assertEquals(LocalDate.of(2026, 12, 14), p1.getData());
        assertEquals(LocalTime.of(8, 30), p1.getOraInizio());
        assertEquals(LocalTime.of(10, 30), p1.getOraFine());
        assertNull(p1.getIdSerieRicorrente());
        assertFalse(p1.isRicorrente());

        // 2. Prenotazione ricorrente storica con aula e docente non più presenti in anagrafica
        Prenotazione p2 = repository.fromCsvRow(
                "PREN-002;AULA-ELIMINATA;ex.docente@unisa.it;SEMINARIO;Seminario Cloud;2026-12-18;15:30;17:30;SERIE-01"
        );
        assertEquals("PREN-002", p2.getId());
        assertEquals("AULA-ELIMINATA", p2.getCodiceAula());
        assertEquals("ex.docente@unisa.it", p2.getEmailDocente());
        assertNull(p2.getAula());
        assertNull(p2.getDocente());
        assertEquals(TipologiaAttivita.SEMINARIO, p2.getTipologiaAttivita());
        assertEquals("SERIE-01", p2.getIdSerieRicorrente());
        assertTrue(p2.isRicorrente());

        // 3. Numero di colonne errato (< 9 o > 9)
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("PREN-001;F-01;m.rossi@unisa.it;LEZIONE;Corso;2026-12-14;08:30;10:30"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("PREN-001;F-01;m.rossi@unisa.it;LEZIONE;Corso;2026-12-14;08:30;10:30;;extra"));

        // 4. TipologiaAttivita non valida o campi obbligatori vuoti
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("PREN-001;F-01;m.rossi@unisa.it;CONFERENZA;Corso;2026-12-14;08:30;10:30;"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow(";F-01;m.rossi@unisa.it;LEZIONE;Corso;2026-12-14;08:30;10:30;"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("PREN-001;;m.rossi@unisa.it;LEZIONE;Corso;2026-12-14;08:30;10:30;"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("PREN-001;F-01;;LEZIONE;Corso;2026-12-14;08:30;10:30;"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("PREN-001;F-01;m.rossi@unisa.it;LEZIONE;;2026-12-14;08:30;10:30;"));

        // 5. Data o orari malformati / non coerenti
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("PREN-001;F-01;m.rossi@unisa.it;LEZIONE;Corso;14/12/2026;08:30;10:30;"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("PREN-001;F-01;m.rossi@unisa.it;LEZIONE;Corso;2026-12-14;08.30;10:30;"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("PREN-001;F-01;m.rossi@unisa.it;LEZIONE;Corso;2026-12-14;10:30;08:30;"));
    }

    @Test
    public void testSalvaECaricaTutti() throws Exception {
        // Se il file non esiste ancora, caricaTutti restituisce una lista vuota
        assertTrue(repository.caricaTutti().isEmpty());

        Prenotazione singola = new Prenotazione(
                "PREN-001", "F-01", "m.rossi@unisa.it", aulaF01, docenteRossi,
                TipologiaAttivita.LEZIONE, "Ingegneria del Software",
                LocalDate.of(2026, 12, 14), LocalTime.of(8, 30), LocalTime.of(10, 30), null
        );
        Prenotazione ricorrente = new Prenotazione(
                "PREN-002", "F-01", "m.rossi@unisa.it", aulaF01, docenteRossi,
                TipologiaAttivita.ESAME, "Appello IS",
                LocalDate.of(2026, 12, 21), LocalTime.of(14, 30), LocalTime.of(16, 30), "SERIE-01"
        );

        repository.salvaTutti(Arrays.asList(singola, ricorrente));
        assertTrue(Files.exists(csvFile));

        List<Prenotazione> caricate = repository.caricaTutti();
        assertEquals(2, caricate.size());

        assertEquals("PREN-001", caricate.get(0).getId());
        assertEquals(aulaF01, caricate.get(0).getAula());
        assertEquals(docenteRossi, caricate.get(0).getDocente());
        assertFalse(caricate.get(0).isRicorrente());

        assertEquals("PREN-002", caricate.get(1).getId());
        assertEquals(TipologiaAttivita.ESAME, caricate.get(1).getTipologiaAttivita());
        assertEquals("SERIE-01", caricate.get(1).getIdSerieRicorrente());
        assertTrue(caricate.get(1).isRicorrente());

        // Sovrascrittura con lista vuota
        repository.salvaTutti(Collections.emptyList());
        assertTrue(repository.caricaTutti().isEmpty());
    }

    @Test
    public void testCaricaTuttiFileCorrotto() throws Exception {
        List<String> righeCorrotte = Arrays.asList(
                "id;codiceAula;emailDocente;tipologiaAttivita;denominazione;data;oraInizio;oraFine;idSerieRicorrente",
                "PREN-001;F-01;m.rossi@unisa.it;LEZIONE;Corso;DATA_ERRATA;08:30;10:30;"
        );
        Files.write(csvFile, righeCorrotte, StandardCharsets.UTF_8);

        assertThrows(PersistenzaException.class, () -> repository.caricaTutti());
    }
}