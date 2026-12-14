/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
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
 * Test unitari per il repository CSV delle aule {@link AulaCsvRepository}.
 *
 * @author marco
 */
public class AulaCsvRepositoryTest {

    @TempDir
    Path tempDir;

    private Path csvFile;
    private AulaCsvRepository repository;

    public AulaCsvRepositoryTest() {
    }

    @BeforeEach
    public void setUp() {
        csvFile = tempDir.resolve("aule.csv");
        repository = new AulaCsvRepository(csvFile);
    }

    @Test
    public void testGetHeaderCsv() {
        assertEquals(
                "codice;nome;edificio;piano;capienza;tipologia;elettrificata",
                repository.getHeaderCsv()
        );
    }

    @Test
    public void testToCsvRow() {
        Aula aula = new Aula("F1", "Aula Magna", "Edificio F", 0, 120, TipologiaAula.AULA, true);
        assertEquals(
                "F1;Aula Magna;Edificio F;0;120;AULA;true",
                repository.toCsvRow(aula)
        );

        Aula laboratorio = new Aula("LAB2", "Lab Reti", "Edificio F3", -1, 35, TipologiaAula.LABORATORIO, false);
        assertEquals(
                "LAB2;Lab Reti;Edificio F3;-1;35;LABORATORIO;false",
                repository.toCsvRow(laboratorio)
        );
    }

    @Test
    public void testFromCsvRow() throws Exception {
        // Riga valida di tipo AULA
        Aula aula = repository.fromCsvRow("F1;Aula Magna;Edificio F;0;120;AULA;true");
        assertEquals("F1", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(120, aula.getCapienza());
        assertEquals(TipologiaAula.AULA, aula.getTipologia());
        assertTrue(aula.isElettrificata());

        // Riga valida di tipo LABORATORIO con piano interrato e non elettrificata
        Aula lab = repository.fromCsvRow("LAB2;Lab Reti;Edificio F3;-1;35;LABORATORIO;false");
        assertEquals("LAB2", lab.getCodice());
        assertEquals("Lab Reti", lab.getNome());
        assertEquals("Edificio F3", lab.getEdificio());
        assertEquals(-1, lab.getPiano());
        assertEquals(35, lab.getCapienza());
        assertEquals(TipologiaAula.LABORATORIO, lab.getTipologia());
        assertFalse(lab.isElettrificata());

        // Numero di colonne errato (< 7 o > 7)
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("F1;Aula Magna;Edificio F"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("F1;Aula Magna;Edificio F;0;120;AULA;true;extra"));

        // Campi numerici malformati o non validi
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("F1;Aula Magna;Edificio F;terra;120;AULA;true"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("F1;Aula Magna;Edificio F;0;cento;AULA;true"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("F1;Aula Magna;Edificio F;0;0;AULA;true"));

        // TipologiaAula inesistente o campi obbligatori vuoti
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow("F1;Aula Magna;Edificio F;0;120;PALESTRA;true"));
        assertThrows(PersistenzaException.class, () ->
            repository.fromCsvRow(";Aula Magna;Edificio F;0;120;AULA;true"));
    }

    @Test
    public void testSalvaECaricaTutti() throws Exception {
        // Se il file non esiste ancora, caricaTutti restituisce una lista vuota
        assertTrue(repository.caricaTutti().isEmpty());

        Aula a1 = new Aula("F1", "Aula Magna", "Edificio F", 0, 120, TipologiaAula.AULA, true);
        Aula a2 = new Aula("LAB1", "Lab Informatico", "Edificio F3", 1, 40, TipologiaAula.LABORATORIO, false);

        repository.salvaTutti(Arrays.asList(a1, a2));
        assertTrue(Files.exists(csvFile));

        List<Aula> caricate = repository.caricaTutti();
        assertEquals(2, caricate.size());
        assertEquals("F1", caricate.get(0).getCodice());
        assertEquals("Aula Magna", caricate.get(0).getNome());
        assertEquals(120, caricate.get(0).getCapienza());
        assertTrue(caricate.get(0).isElettrificata());

        assertEquals("LAB1", caricate.get(1).getCodice());
        assertEquals(TipologiaAula.LABORATORIO, caricate.get(1).getTipologia());
        assertFalse(caricate.get(1).isElettrificata());

        // Sovrascrittura con lista vuota
        repository.salvaTutti(Collections.emptyList());
        assertTrue(repository.caricaTutti().isEmpty());
    }

    @Test
    public void testCaricaTuttiFileCorrotto() throws Exception {
        List<String> righeCorrotte = Arrays.asList(
                "codice;nome;edificio;piano;capienza;tipologia;elettrificata",
                "F1;Aula Magna;Edificio F;0;NON_UN_NUMERO;AULA;true"
        );
        Files.write(csvFile, righeCorrotte, StandardCharsets.UTF_8);

        assertThrows(PersistenzaException.class, () -> repository.caricaTutti());
    }
}