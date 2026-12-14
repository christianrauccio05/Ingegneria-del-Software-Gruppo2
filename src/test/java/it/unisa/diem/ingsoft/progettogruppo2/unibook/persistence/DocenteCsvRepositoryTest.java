/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per il repository CSV dei docenti {@link DocenteCsvRepository}.
 *
 * @author marco
 */
public class DocenteCsvRepositoryTest {

    @TempDir
    Path tempDir;

    private Path csvFile;
    private DocenteCsvRepository repository;

    public DocenteCsvRepositoryTest() {
    }

    @BeforeEach
    public void setUp() {
        csvFile = tempDir.resolve("docenti.csv");
        repository = new DocenteCsvRepository(csvFile);
    }

    @Test
    public void testGetHeaderCsv() {
        assertEquals("email;nome;cognome", repository.getHeaderCsv());
    }

    @Test
    public void testToCsvRow() {
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        assertEquals("m.rossi@unisa.it;Mario;Rossi", repository.toCsvRow(docente));

        Docente docenteAccento = new Docente("a.nicolo@unisa.it", "Antonio", "Nicolò");
        assertEquals("a.nicolo@unisa.it;Antonio;Nicolò", repository.toCsvRow(docenteAccento));
    }

    @Test
    public void testFromCsvRow() throws Exception {
        // Riga valida standard
        Docente d1 = repository.fromCsvRow("m.rossi@unisa.it;Mario;Rossi");
        assertEquals("m.rossi@unisa.it", d1.getEmail());
        assertEquals("Mario", d1.getNome());
        assertEquals("Rossi", d1.getCognome());

        // Riga valida con caratteri accentati UTF-8
        Docente d2 = repository.fromCsvRow("a.nicolo@unisa.it;Antonio;Nicolò");
        assertEquals("a.nicolo@unisa.it", d2.getEmail());
        assertEquals("Antonio", d2.getNome());
        assertEquals("Nicolò", d2.getCognome());

        // Numero di colonne errato (< 3 o > 3)
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow(""));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("m.rossi@unisa.it;Mario"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("m.rossi@unisa.it;Mario;Rossi;extra"));

        // Indirizzo e-mail malformato o assente
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("email_non_valida;Mario;Rossi"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow(";Mario;Rossi"));

        // Nome o cognome vuoti o composti da soli spazi
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("m.rossi@unisa.it;;Rossi"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("m.rossi@unisa.it;Mario;"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("m.rossi@unisa.it;   ;Rossi"));
    }

    @Test
    public void testSalvaECaricaTutti() throws Exception {
        // Se il file non esiste ancora, caricaTutti restituisce una lista vuota
        assertTrue(repository.caricaTutti().isEmpty());

        Docente d1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("a.nicolo@unisa.it", "Antonio", "Nicolò");

        repository.salvaTutti(Arrays.asList(d1, d2));
        assertTrue(Files.exists(csvFile));

        List<Docente> caricati = repository.caricaTutti();
        assertEquals(2, caricati.size());
        assertEquals("m.rossi@unisa.it", caricati.get(0).getEmail());
        assertEquals("Mario", caricati.get(0).getNome());
        assertEquals("Rossi", caricati.get(0).getCognome());

        assertEquals("a.nicolo@unisa.it", caricati.get(1).getEmail());
        assertEquals("Antonio", caricati.get(1).getNome());
        assertEquals("Nicolò", caricati.get(1).getCognome());

        // Sovrascrittura con lista vuota
        repository.salvaTutti(Collections.emptyList());
        assertTrue(repository.caricaTutti().isEmpty());
    }

    @Test
    public void testCaricaTuttiFileCorrotto() throws Exception {
        List<String> righeCorrotte = Arrays.asList(
                "email;nome;cognome",
                "indirizzo_malformato;Mario;Rossi"
        );
        Files.write(csvFile, righeCorrotte, StandardCharsets.UTF_8);

        assertThrows(PersistenzaException.class, () -> repository.caricaTutti());
    }
}