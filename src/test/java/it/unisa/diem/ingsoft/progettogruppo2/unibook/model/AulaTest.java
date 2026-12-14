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
 * Test unitari per la classe di dominio {@link Aula}.
 *
 * @author Christian Rauccio
 */
public class AulaTest {

    private Aula aula;

    public AulaTest() {
    }

    @BeforeEach
    public void setUp() {
        aula = new Aula("F1", "Aula Magna", "Edificio F", 0, 120, TipologiaAula.AULA, true);
    }

    @Test
    public void testCostruttoreValidoETrim() {
        Aula a = new Aula("  LAB1  ", "  Laboratorio Informatico  ", "  Edificio F3  ", -1, 1, TipologiaAula.LABORATORIO, false);
        assertEquals("LAB1", a.getCodice());
        assertEquals("Laboratorio Informatico", a.getNome());
        assertEquals("Edificio F3", a.getEdificio());
        assertEquals(-1, a.getPiano());
        assertEquals(1, a.getCapienza());
        assertEquals(TipologiaAula.LABORATORIO, a.getTipologia());
        assertFalse(a.isElettrificata());
    }

    @Test
    public void testCostruttoreParametriNonValidi() {
        // Codice nullo, vuoto o solo spazi
        assertThrows(IllegalArgumentException.class, () ->
            new Aula(null, "Aula P1", "Edificio F", 1, 50, TipologiaAula.AULA, true));
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("", "Aula P1", "Edificio F", 1, 50, TipologiaAula.AULA, true));
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("   ", "Aula P1", "Edificio F", 1, 50, TipologiaAula.AULA, true));

        // Nome nullo, vuoto o solo spazi
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("F1", null, "Edificio F", 1, 50, TipologiaAula.AULA, true));
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("F1", "", "Edificio F", 1, 50, TipologiaAula.AULA, true));
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("F1", "   ", "Edificio F", 1, 50, TipologiaAula.AULA, true));

        // Edificio nullo, vuoto o solo spazi
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("F1", "Aula P1", null, 1, 50, TipologiaAula.AULA, true));
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("F1", "Aula P1", "", 1, 50, TipologiaAula.AULA, true));
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("F1", "Aula P1", "   ", 1, 50, TipologiaAula.AULA, true));

        // Capienza nulla o negativa (valori limite <= 0)
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("F1", "Aula P1", "Edificio F", 1, 0, TipologiaAula.AULA, true));
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("F1", "Aula P1", "Edificio F", 1, -10, TipologiaAula.AULA, true));

        // Tipologia nulla
        assertThrows(IllegalArgumentException.class, () ->
            new Aula("F1", "Aula P1", "Edificio F", 1, 50, null, true));
    }

    @Test
    public void testGetCodice() {
        assertEquals("F1", aula.getCodice());
    }

    @Test
    public void testGetNome() {
        assertEquals("Aula Magna", aula.getNome());
    }

    @Test
    public void testSetNome() {
        aula.setNome("Aula P1");
        assertEquals("Aula P1", aula.getNome());

        assertThrows(IllegalArgumentException.class, () -> aula.setNome(null));
        assertThrows(IllegalArgumentException.class, () -> aula.setNome(""));
        assertThrows(IllegalArgumentException.class, () -> aula.setNome("   "));
    }

    @Test
    public void testGetEdificio() {
        assertEquals("Edificio F", aula.getEdificio());
    }

    @Test
    public void testSetEdificio() {
        aula.setEdificio("Edificio F2");
        assertEquals("Edificio F2", aula.getEdificio());

        assertThrows(IllegalArgumentException.class, () -> aula.setEdificio(null));
        assertThrows(IllegalArgumentException.class, () -> aula.setEdificio(""));
        assertThrows(IllegalArgumentException.class, () -> aula.setEdificio("   "));
    }

    @Test
    public void testGetPiano() {
        assertEquals(0, aula.getPiano());
    }

    @Test
    public void testSetPiano() {
        aula.setPiano(2);
        assertEquals(2, aula.getPiano());

        aula.setPiano(-1);
        assertEquals(-1, aula.getPiano());
    }

    @Test
    public void testGetCapienza() {
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void testSetCapienza() {
        aula.setCapienza(1);
        assertEquals(1, aula.getCapienza());

        aula.setCapienza(80);
        assertEquals(80, aula.getCapienza());

        assertThrows(IllegalArgumentException.class, () -> aula.setCapienza(0));
        assertThrows(IllegalArgumentException.class, () -> aula.setCapienza(-5));
    }

    @Test
    public void testGetTipologia() {
        assertEquals(TipologiaAula.AULA, aula.getTipologia());
    }

    @Test
    public void testSetTipologia() {
        aula.setTipologia(TipologiaAula.LABORATORIO);
        assertEquals(TipologiaAula.LABORATORIO, aula.getTipologia());

        assertThrows(IllegalArgumentException.class, () -> aula.setTipologia(null));
    }

    @Test
    public void testIsElettrificata() {
        assertTrue(aula.isElettrificata());
    }

    @Test
    public void testSetElettrificata() {
        aula.setElettrificata(false);
        assertFalse(aula.isElettrificata());

        aula.setElettrificata(true);
        assertTrue(aula.isElettrificata());
    }

    @Test
    public void testEquals() {
        Aula stessaIstanza = aula;
        Aula stessoCodiceCaseInsensitive = new Aula("f1", "Altro Nome", "Altro Edificio", 3, 40, TipologiaAula.LABORATORIO, false);
        Aula codiceDiverso = new Aula("F2", "Aula Magna", "Edificio F", 0, 120, TipologiaAula.AULA, true);

        assertTrue(aula.equals(stessaIstanza));
        assertTrue(aula.equals(stessoCodiceCaseInsensitive));
        assertFalse(aula.equals(codiceDiverso));
        assertFalse(aula.equals(null));
        assertFalse(aula.equals("F1"));
    }

    @Test
    public void testHashCode() {
        Aula stessaAulaMinuscolo = new Aula("f1", "Altro Nome", "Altro Edificio", 3, 40, TipologiaAula.LABORATORIO, false);
        assertEquals(aula.hashCode(), stessaAulaMinuscolo.hashCode());
    }

    @Test
    public void testToString() {
        assertEquals("F1 - Aula Magna (Edificio F, piano 0)", aula.toString());
    }
}