/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.util;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ValidazioneException;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per la classe di utilità {@link ValidatoriInput}.
 *
 * @author Christian Rauccio
 */
public class ValidatoriInputTest {

    public ValidatoriInputTest() {
    }

    @Test
    public void testValidaStringaNonVuota() throws Exception {
        assertDoesNotThrow(() -> ValidatoriInput.validaStringaNonVuota("Aula Magna", "nome"));
        assertDoesNotThrow(() -> ValidatoriInput.validaStringaNonVuota("  F1  ", "codice"));

        ValidazioneException ex = assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaStringaNonVuota(null, "nome"));
        assertTrue(ex.getMessage().contains("nome"));

        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaStringaNonVuota("", "nome"));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaStringaNonVuota("   ", "nome"));
    }

    @Test
    public void testValidaAssenzaDelimitatoreCsv() throws Exception {
        // Null, stringa vuota e testi privi di ';' sono ammessi
        assertDoesNotThrow(() -> ValidatoriInput.validaAssenzaDelimitatoreCsv(null, "nome"));
        assertDoesNotThrow(() -> ValidatoriInput.validaAssenzaDelimitatoreCsv("", "nome"));
        assertDoesNotThrow(() -> ValidatoriInput.validaAssenzaDelimitatoreCsv("Ingegneria del Software - Gruppi A, B", "nomeAttivita"));

        // Presenza del delimitatore CSV ';' in qualsiasi posizione
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaAssenzaDelimitatoreCsv(";", "nome"));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaAssenzaDelimitatoreCsv("Aula;Magna", "nome"));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaAssenzaDelimitatoreCsv(";Prefisso", "nome"));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaAssenzaDelimitatoreCsv("Suffisso;", "nome"));
    }

    @Test
    public void testValidaEmail() throws Exception {
        assertDoesNotThrow(() -> ValidatoriInput.validaEmail("m.rossi@unisa.it"));
        assertDoesNotThrow(() -> ValidatoriInput.validaEmail("  docente_1+test@studenti.unisa.it  "));

        assertThrows(ValidazioneException.class, () -> ValidatoriInput.validaEmail(null));
        assertThrows(ValidazioneException.class, () -> ValidatoriInput.validaEmail(""));
        assertThrows(ValidazioneException.class, () -> ValidatoriInput.validaEmail("   "));
        assertThrows(ValidazioneException.class, () -> ValidatoriInput.validaEmail("m.rossi"));
        assertThrows(ValidazioneException.class, () -> ValidatoriInput.validaEmail("m.rossi@"));
        assertThrows(ValidazioneException.class, () -> ValidatoriInput.validaEmail("@unisa.it"));
        assertThrows(ValidazioneException.class, () -> ValidatoriInput.validaEmail("m.rossi@unisa"));
        assertThrows(ValidazioneException.class, () -> ValidatoriInput.validaEmail("m.rossi@unisa.c"));
        assertThrows(ValidazioneException.class, () -> ValidatoriInput.validaEmail("mario rossi@unisa.it"));
        assertThrows(ValidazioneException.class, () -> ValidatoriInput.validaEmail("m.rossi;test@unisa.it"));
    }

    @Test
    public void testValidaInteroPositivo() throws Exception {
        // Valore limite positivo = 1
        assertDoesNotThrow(() -> ValidatoriInput.validaInteroPositivo(1, "capienza"));
        assertDoesNotThrow(() -> ValidatoriInput.validaInteroPositivo(150, "capienza"));

        // Valori limite non validi <= 0
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaInteroPositivo(0, "capienza"));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaInteroPositivo(-1, "capienza"));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaInteroPositivo(-50, "capienza"));
    }

    @Test
    public void testValidaGiornoLavorativo() throws Exception {
        // Dal lunedì (2026-12-14) al venerdì (2026-12-18)
        assertDoesNotThrow(() -> ValidatoriInput.validaGiornoLavorativo(LocalDate.of(2026, 12, 14)));
        assertDoesNotThrow(() -> ValidatoriInput.validaGiornoLavorativo(LocalDate.of(2026, 12, 15)));
        assertDoesNotThrow(() -> ValidatoriInput.validaGiornoLavorativo(LocalDate.of(2026, 12, 16)));
        assertDoesNotThrow(() -> ValidatoriInput.validaGiornoLavorativo(LocalDate.of(2026, 12, 17)));
        assertDoesNotThrow(() -> ValidatoriInput.validaGiornoLavorativo(LocalDate.of(2026, 12, 18)));

        // Null, sabato (2026-12-19) e domenica (2026-12-20)
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaGiornoLavorativo(null));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaGiornoLavorativo(LocalDate.of(2026, 12, 19)));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaGiornoLavorativo(LocalDate.of(2026, 12, 20)));
    }

    @Test
    public void testValidaSlotOrario() throws Exception {
        // Fasce valide agli estremi (08:30-18:30) e multi-slot
        assertDoesNotThrow(() -> ValidatoriInput.validaSlotOrario(LocalTime.of(8, 30), LocalTime.of(9, 30)));
        assertDoesNotThrow(() -> ValidatoriInput.validaSlotOrario(LocalTime.of(17, 30), LocalTime.of(18, 30)));
        assertDoesNotThrow(() -> ValidatoriInput.validaSlotOrario(LocalTime.of(8, 30), LocalTime.of(18, 30)));
        assertDoesNotThrow(() -> ValidatoriInput.validaSlotOrario(LocalTime.of(10, 30), LocalTime.of(13, 30)));

        // Orari nulli
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaSlotOrario(null, LocalTime.of(9, 30)));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaSlotOrario(LocalTime.of(8, 30), null));

        // Orari uguali o invertiti
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaSlotOrario(LocalTime.of(9, 30), LocalTime.of(9, 30)));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaSlotOrario(LocalTime.of(11, 30), LocalTime.of(10, 30)));

        // Disallineamento rispetto al 30° minuto (o secondi/nanosecondi != 0)
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaSlotOrario(LocalTime.of(8, 0), LocalTime.of(9, 0)));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaSlotOrario(LocalTime.of(8, 30), LocalTime.of(9, 0)));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaSlotOrario(LocalTime.of(8, 30, 1), LocalTime.of(9, 30)));

        // Fuori fascia di apertura/chiusura (08:30 - 18:30)
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaSlotOrario(LocalTime.of(7, 30), LocalTime.of(8, 30)));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaSlotOrario(LocalTime.of(18, 30), LocalTime.of(19, 30)));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaSlotOrario(LocalTime.of(17, 30), LocalTime.of(19, 30)));
    }

    @Test
    public void testValidaIntervalloDate() throws Exception {
        LocalDate inizio = LocalDate.of(2026, 12, 14);
        LocalDate fine = LocalDate.of(2026, 12, 21);

        // Intervallo valido e caso limite dataInizio == dataFine
        assertDoesNotThrow(() -> ValidatoriInput.validaIntervalloDate(inizio, fine));
        assertDoesNotThrow(() -> ValidatoriInput.validaIntervalloDate(inizio, inizio));

        // Date nulle o invertite
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaIntervalloDate(null, fine));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaIntervalloDate(inizio, null));
        assertThrows(ValidazioneException.class, () ->
            ValidatoriInput.validaIntervalloDate(fine, inizio));
    }
}