/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.DuplicatoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ValidazioneException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAttivita;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per la logica applicativa di gestione dei docenti {@link DocenteService}.
 *
 * @author domenicoroseti
 */
public class DocenteServiceTest {

    private InMemoryDocenteRepository repository;
    private DocenteService docenteService;
    private Docente docenteRossi;
    private Docente docenteBianchi;

    public DocenteServiceTest() {
    }

    @BeforeEach
    public void setUp() {
        repository = new InMemoryDocenteRepository();
        docenteService = new DocenteService(repository);
        docenteRossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docenteBianchi = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
    }

    @Test
    public void testCarica() throws Exception {
        repository.setDatiIniziali(Arrays.asList(docenteRossi, docenteBianchi));

        docenteService.carica();

        List<Docente> caricati = docenteService.getTutti();
        assertEquals(2, caricati.size());
        assertTrue(caricati.contains(docenteRossi));
        assertTrue(caricati.contains(docenteBianchi));

        // Un secondo caricamento sostituisce lo stato in memoria senza duplicare i record
        docenteService.carica();
        assertEquals(2, docenteService.getTutti().size());

        // Verifica propagazione PersistenzaException in caso di errore di lettura
        repository.setSimulaErroreLettura(true);
        assertThrows(PersistenzaException.class, () -> docenteService.carica());
    }

    @Test
    public void testSalva() throws Exception {
        docenteService.aggiungi(docenteRossi);
        docenteService.aggiungi(docenteBianchi);

        docenteService.salva();

        assertEquals(2, repository.getDatiSalvati().size());
        assertTrue(repository.getDatiSalvati().contains(docenteRossi));
        assertTrue(repository.getDatiSalvati().contains(docenteBianchi));

        // Verifica propagazione PersistenzaException in caso di errore di scrittura
        repository.setSimulaErroreScrittura(true);
        assertThrows(PersistenzaException.class, () -> docenteService.salva());
    }

    @Test
    public void testGetTutti() throws Exception {
        assertNotNull(docenteService.getTutti());
        assertTrue(docenteService.getTutti().isEmpty());

        docenteService.aggiungi(docenteRossi);
        docenteService.aggiungi(docenteBianchi);

        List<Docente> tutti = docenteService.getTutti();
        assertEquals(2, tutti.size());
        assertTrue(tutti.contains(docenteRossi));
        assertTrue(tutti.contains(docenteBianchi));
    }

    @Test
    public void testCercaPerEmail() throws Exception {
        docenteService.aggiungi(docenteRossi);

        Optional<Docente> trovatoEsatto = docenteService.cercaPerEmail("m.rossi@unisa.it");
        assertTrue(trovatoEsatto.isPresent());
        assertEquals(docenteRossi, trovatoEsatto.get());

        // Ricerca case-insensitive e con spazi ai bordi
        Optional<Docente> trovatoCaseInsensitive = docenteService.cercaPerEmail("  M.ROSSI@UNISA.IT  ");
        assertTrue(trovatoCaseInsensitive.isPresent());
        assertEquals("Mario", trovatoCaseInsensitive.get().getNome());

        // E-mail assente, nulla o vuota
        assertFalse(docenteService.cercaPerEmail("inesistente@unisa.it").isPresent());
        assertFalse(docenteService.cercaPerEmail(null).isPresent());
        assertFalse(docenteService.cercaPerEmail("   ").isPresent());
    }

    @Test
    public void testAggiungi() throws Exception {
        docenteService.aggiungi(docenteRossi);

        assertEquals(1, docenteService.getTutti().size());
        assertEquals(1, repository.getDatiSalvati().size());

        // Duplicato esatto e case-insensitive -> DuplicatoException (FI2.2)
        Docente duplicatoEsatto = new Docente("m.rossi@unisa.it", "Marco", "Rossi");
        assertThrows(DuplicatoException.class, () -> docenteService.aggiungi(duplicatoEsatto));

        Docente duplicatoCaseInsensitive = new Docente("M.ROSSI@UNISA.IT", "Marco", "Rossi");
        assertThrows(DuplicatoException.class, () -> docenteService.aggiungi(duplicatoCaseInsensitive));

        // E-mail non valida -> ValidazioneException
        Docente emailMalformata = new Docente("email-non-valida", "Paolo", "Verdi");
        assertThrows(ValidazioneException.class, () -> docenteService.aggiungi(emailMalformata));

        // Presenza del delimitatore CSV ';' nei campi testuali -> ValidazioneException (FI5.1)
        Docente nomeConPuntoEVirgola = new Docente("p.verdi@unisa.it", "Paolo;II", "Verdi");
        assertThrows(ValidazioneException.class, () -> docenteService.aggiungi(nomeConPuntoEVirgola));

        Docente cognomeConPuntoEVirgola = new Docente("p.verdi@unisa.it", "Paolo", "Verdi;Jr");
        assertThrows(ValidazioneException.class, () -> docenteService.aggiungi(cognomeConPuntoEVirgola));
    }

    @Test
    public void testModifica() throws Exception {
        docenteService.aggiungi(docenteRossi);

        // Aggiornamento anagrafico con ricerca case-insensitive sull'e-mail
        Docente aggiornato = new Docente("M.ROSSI@UNISA.IT", "Mariano", "Rossi-Verdi");
        docenteService.modifica(aggiornato);

        Optional<Docente> verificato = docenteService.cercaPerEmail("m.rossi@unisa.it");
        assertTrue(verificato.isPresent());
        assertEquals("Mariano", verificato.get().getNome());
        assertEquals("Rossi-Verdi", verificato.get().getCognome());
        assertEquals("Mariano", repository.getDatiSalvati().get(0).getNome());

        // Tentativo di modifica di docente non censito -> ValidazioneException
        Docente nonEsistente = new Docente("sconosciuto@unisa.it", "Anna", "Neri");
        assertThrows(ValidazioneException.class, () -> docenteService.modifica(nonEsistente));

        // Tentativo di modifica con delimitatore ';' -> ValidazioneException
        Docente conDelimitatore = new Docente("m.rossi@unisa.it", "Mario;Test", "Rossi");
        assertThrows(ValidazioneException.class, () -> docenteService.modifica(conDelimitatore));
    }

    @Test
    public void testElimina() throws Exception {
        docenteService.aggiungi(docenteRossi);
        docenteService.aggiungi(docenteBianchi);

        // Docente con prenotazioni future -> eliminazione bloccata (FI2.4)
        assertThrows(ValidazioneException.class, () ->
            docenteService.elimina("m.rossi@unisa.it", true));
        assertEquals(2, docenteService.getTutti().size());

        // Docente senza prenotazioni future -> eliminazione consentita (case-insensitive)
        docenteService.elimina("M.ROSSI@UNISA.IT", false);
        assertEquals(1, docenteService.getTutti().size());
        assertFalse(docenteService.cercaPerEmail("m.rossi@unisa.it").isPresent());
        assertEquals(1, repository.getDatiSalvati().size());

        // Docente inesistente o e-mail vuota/nulla -> ValidazioneException
        assertThrows(ValidazioneException.class, () ->
            docenteService.elimina("inesistente@unisa.it", false));
        assertThrows(ValidazioneException.class, () ->
            docenteService.elimina("", false));
        assertThrows(ValidazioneException.class, () ->
            docenteService.elimina(null, false));
    }

    @Test
    public void testCerca() throws Exception {
        Docente docenteRossini = new Docente("a.rossini@unisa.it", "Anna", "Rossini");
        docenteService.aggiungi(docenteRossi);
        docenteService.aggiungi(docenteBianchi);
        docenteService.aggiungi(docenteRossini);

        // Filtro nullo o vuoto -> restituisce tutti i docenti
        assertEquals(3, docenteService.cerca(null).size());
        assertEquals(3, docenteService.cerca("").size());
        assertEquals(3, docenteService.cerca("   ").size());

        // Ricerca parziale per cognome (case-insensitive)
        List<Docente> perCognome = docenteService.cerca("ross");
        assertEquals(2, perCognome.size());
        assertTrue(perCognome.contains(docenteRossi));
        assertTrue(perCognome.contains(docenteRossini));

        // Ricerca parziale per e-mail istituzionale (case-insensitive)
        List<Docente> perEmail = docenteService.cerca("L.BIANCHI@");
        assertEquals(1, perEmail.size());
        assertEquals(docenteBianchi, perEmail.get(0));

        // Nessuna corrispondenza
        assertTrue(docenteService.cerca("cognomeinesistente").isEmpty());
    }

    @Test
    public void testCalcolaCaricoDidatticoSemestrale() {
        Aula aulaF01 = new Aula("F-01", "Aula F1", "F", 0, 220, TipologiaAula.AULA, true);

        // Primo Semestre accademico (1 Settembre – 31 Gennaio)
        Prenotazione lezioneAutunno = creaPrenotazione(
                "PREN-01", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                LocalDate.of(2026, 9, 21), LocalTime.of(8, 30), LocalTime.of(10, 30) // +2h
        );
        Prenotazione lezioneDicembreUpperCase = new Prenotazione(
                "PREN-02", "F-01", "M.ROSSI@UNISA.IT", aulaF01, docenteRossi,
                TipologiaAttivita.LEZIONE, "Corso", LocalDate.of(2026, 12, 14),
                LocalTime.of(10, 30), LocalTime.of(13, 30), null // +3h
        );
        Prenotazione lezioneGennaioAnnoSuccessivo = creaPrenotazione(
                "PREN-03", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                LocalDate.of(2027, 1, 15), LocalTime.of(9, 30), LocalTime.of(11, 30) // +2h (ancora 1° semestre)
        );

        // Attività non di tipo LEZIONE nello stesso semestre (non devono concorrere al carico)
        Prenotazione esame = creaPrenotazione(
                "PREN-04", aulaF01, docenteRossi, TipologiaAttivita.ESAME,
                LocalDate.of(2026, 12, 18), LocalTime.of(14, 30), LocalTime.of(16, 30)
        );
        Prenotazione seminario = creaPrenotazione(
                "PREN-05", aulaF01, docenteRossi, TipologiaAttivita.SEMINARIO,
                LocalDate.of(2026, 11, 10), LocalTime.of(11, 30), LocalTime.of(13, 30)
        );
        Prenotazione altro = creaPrenotazione(
                "PREN-06", aulaF01, docenteRossi, TipologiaAttivita.ALTRO,
                LocalDate.of(2026, 10, 5), LocalTime.of(15, 30), LocalTime.of(17, 30)
        );

        // Lezione nel Secondo Semestre (1 Febbraio – 31 Luglio) -> esclusa dal 1° semestre
        Prenotazione lezioneSecondoSemestre = creaPrenotazione(
                "PREN-07", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                LocalDate.of(2026, 5, 12), LocalTime.of(8, 30), LocalTime.of(10, 30) // +2h nel 2° semestre
        );

        // Lezione di un altro docente nel 1° semestre -> esclusa
        Prenotazione lezioneAltroDocente = creaPrenotazione(
                "PREN-08", aulaF01, docenteBianchi, TipologiaAttivita.LEZIONE,
                LocalDate.of(2026, 12, 14), LocalTime.of(8, 30), LocalTime.of(10, 30)
        );

        List<Prenotazione> tutte = Arrays.asList(
                lezioneAutunno,
                lezioneDicembreUpperCase,
                lezioneGennaioAnnoSuccessivo,
                esame,
                seminario,
                altro,
                lezioneSecondoSemestre,
                lezioneAltroDocente
        );

        // Verifica carico Primo Semestre (2 + 3 + 2 = 7 ore)
        int orePrimoSemestre = docenteService.calcolaCaricoDidatticoSemestrale(
                "m.rossi@unisa.it",
                LocalDate.of(2026, 12, 14),
                tutte
        );
        assertEquals(7, orePrimoSemestre);

        // Verifica carico Secondo Semestre (solo PREN-07 = 2 ore)
        int oreSecondoSemestre = docenteService.calcolaCaricoDidatticoSemestrale(
                "m.rossi@unisa.it",
                LocalDate.of(2026, 5, 20),
                tutte
        );
        assertEquals(2, oreSecondoSemestre);

        // Lista prenotazioni vuota -> 0 ore
        assertEquals(0, docenteService.calcolaCaricoDidatticoSemestrale(
                "m.rossi@unisa.it",
                LocalDate.of(2026, 12, 14),
                Collections.emptyList()
        ));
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

    /**
     * Stub in-memory di {@link Repository} per isolare i test di {@link DocenteService} dal file system.
     */
    private static class InMemoryDocenteRepository implements Repository<Docente> {

        private List<Docente> storage = new ArrayList<>();
        private boolean simulaErroreLettura = false;
        private boolean simulaErroreScrittura = false;

        public void setDatiIniziali(List<Docente> iniziali) {
            this.storage = new ArrayList<>(iniziali);
        }

        public List<Docente> getDatiSalvati() {
            return new ArrayList<>(storage);
        }

        public void setSimulaErroreLettura(boolean simulaErroreLettura) {
            this.simulaErroreLettura = simulaErroreLettura;
        }

        public void setSimulaErroreScrittura(boolean simulaErroreScrittura) {
            this.simulaErroreScrittura = simulaErroreScrittura;
        }

        @Override
        public List<Docente> caricaTutti() throws PersistenzaException {
            if (simulaErroreLettura) {
                throw new PersistenzaException("Errore simulato in lettura CSV docenti");
            }
            return new ArrayList<>(storage);
        }

        @Override
        public void salvaTutti(List<Docente> elementi) throws PersistenzaException {
            if (simulaErroreScrittura) {
                throw new PersistenzaException("Errore simulato in scrittura CSV docenti");
            }
            this.storage = new ArrayList<>(elementi);
        }
    }
}