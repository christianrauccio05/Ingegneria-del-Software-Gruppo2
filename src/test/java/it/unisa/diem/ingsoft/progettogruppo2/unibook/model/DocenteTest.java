/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per la classe di dominio {@link Docente}.
 *
 * @author Christian Rauccio
 */
public class DocenteTest {

    private Docente docente;

    public DocenteTest() {
    }

    @BeforeEach
    public void setUp() {
        docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
    }

    @Test
    public void testCostruttoreValido() {
        Docente d = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
        assertEquals("l.bianchi@unisa.it", d.getEmail());
        assertEquals("Laura", d.getNome());
        assertEquals("Bianchi", d.getCognome());
    }

    @Test
    public void testCostruttoreParametriNonValidi() {
        // E-mail nulla, vuota o solo spazi
        assertThrows(IllegalArgumentException.class, () ->
            new Docente(null, "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () ->
            new Docente("", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class, () ->
            new Docente("   ", "Mario", "Rossi"));

        // Nome nullo, vuoto o solo spazi
        assertThrows(IllegalArgumentException.class, () ->
            new Docente("m.rossi@unisa.it", null, "Rossi"));
        assertThrows(IllegalArgumentException.class, () ->
            new Docente("m.rossi@unisa.it", "", "Rossi"));
        assertThrows(IllegalArgumentException.class, () ->
            new Docente("m.rossi@unisa.it", "   ", "Rossi"));

        // Cognome nullo, vuoto o solo spazi
        assertThrows(IllegalArgumentException.class, () ->
            new Docente("m.rossi@unisa.it", "Mario", null));
        assertThrows(IllegalArgumentException.class, () ->
            new Docente("m.rossi@unisa.it", "Mario", ""));
        assertThrows(IllegalArgumentException.class, () ->
            new Docente("m.rossi@unisa.it", "Mario", "   "));
    }

    @Test
    public void testGetEmail() {
        assertEquals("m.rossi@unisa.it", docente.getEmail());
    }

    @Test
    public void testGetNome() {
        assertEquals("Mario", docente.getNome());
    }

    @Test
    public void testSetNome() {
        docente.setNome("Giuseppe");
        assertEquals("Giuseppe", docente.getNome());

        assertThrows(IllegalArgumentException.class, () -> docente.setNome(null));
        assertThrows(IllegalArgumentException.class, () -> docente.setNome(""));
        assertThrows(IllegalArgumentException.class, () -> docente.setNome("   "));
    }

    @Test
    public void testGetCognome() {
        assertEquals("Rossi", docente.getCognome());
    }

    @Test
    public void testSetCognome() {
        docente.setCognome("Verdi");
        assertEquals("Verdi", docente.getCognome());

        assertThrows(IllegalArgumentException.class, () -> docente.setCognome(null));
        assertThrows(IllegalArgumentException.class, () -> docente.setCognome(""));
        assertThrows(IllegalArgumentException.class, () -> docente.setCognome("   "));
    }

    @Test
    public void testGetNomeCompleto() {
        assertEquals("Mario Rossi", docente.getNomeCompleto());

        docente.setNome("Anna");
        docente.setCognome("Neri");
        assertEquals("Anna Neri", docente.getNomeCompleto());
    }

    @Test
    public void testEquals() {
        Docente stessaIstanza = docente;
        Docente stessaEmailCaseInsensitive = new Docente("M.ROSSI@UNISA.IT", "Altro", "Docente");
        Docente emailDiversa = new Docente("g.verdi@unisa.it", "Mario", "Rossi");

        assertTrue(docente.equals(stessaIstanza));
        assertTrue(docente.equals(stessaEmailCaseInsensitive));
        assertFalse(docente.equals(emailDiversa));
        assertFalse(docente.equals(null));
        assertFalse(docente.equals("m.rossi@unisa.it"));
    }

    @Test
    public void testHashCode() {
        Docente stessoDocenteMaiuscolo = new Docente("M.ROSSI@UNISA.IT", "Altro", "Docente");
        assertEquals(docente.hashCode(), stessoDocenteMaiuscolo.hashCode());
    }

    @Test
    public void testToString() {
        assertEquals("Mario Rossi (m.rossi@unisa.it)", docente.toString());
    }
}