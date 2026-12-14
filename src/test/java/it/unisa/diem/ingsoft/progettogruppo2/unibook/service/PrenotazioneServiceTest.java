/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ConflittoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ValidazioneException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAttivita;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.Repository;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.recurrence.WeeklyRecurrence;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per il servizio centrale delle prenotazioni {@link PrenotazioneService}.
 *
 * @author domenicoroseti
 */
public class PrenotazioneServiceTest {

    private RepositoryStub repositoryStub;
    private ConflictChecker conflictChecker;
    private WeeklyRecurrence weeklyRecurrence;
    private PrenotazioneService service;

    private Aula aulaF01;
    private Aula aulaLab1;
    private Aula aulaPiccola;
    private Docente docenteRossi;
    private Docente docenteBianchi;
    private LocalDate lunediFuturo;

    public PrenotazioneServiceTest() {
    }

    @BeforeEach
    public void setUp() {
        repositoryStub = new RepositoryStub();
        conflictChecker = new ConflictChecker();
        weeklyRecurrence = new WeeklyRecurrence();
        service = new PrenotazioneService(repositoryStub, conflictChecker, weeklyRecurrence);

        aulaF01 = new Aula("F-01", "Aula F1", "F", 0, 220, TipologiaAula.AULA, true);
        aulaLab1 = new Aula("LAB-01", "Laboratorio Informatica 1", "F", 1, 80, TipologiaAula.LABORATORIO, true);
        aulaPiccola = new Aula("F-05", "Aula F5", "F", 2, 30, TipologiaAula.AULA, false);

        docenteRossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docenteBianchi = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");

        lunediFuturo = LocalDate.now()
                .plusWeeks(2)
                .with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
    }

    @Test
    public void testCarica() throws Exception {
        Prenotazione p1 = creaPrenotazioneManuale(
                "PREN-01", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                "Ingegneria del Software", lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(10, 30), null
        );
        Prenotazione p2 = creaPrenotazioneManuale(
                "PREN-02", aulaLab1, docenteBianchi, TipologiaAttivita.ESAME,
                "Basi di Dati", lunediFuturo.plusDays(1),
                LocalTime.of(14, 30), LocalTime.of(16, 30), null
        );
        repositoryStub.datiPersistiti = Arrays.asList(p1, p2);

        service.carica();

        assertEquals(2, service.getTutte().size());
        assertTrue(service.getTutte().contains(p1));
        assertTrue(service.getTutte().contains(p2));

        // Un nuovo caricamento deve sostituire la lista precedente in memoria
        repositoryStub.datiPersistiti = Collections.singletonList(p1);
        service.carica();
        assertEquals(1, service.getTutte().size());

        // Propagazione errore di I/O dal repository
        repositoryStub.fallisciInLettura = true;
        assertThrows(PersistenzaException.class, () -> service.carica());
    }

    @Test
    public void testSalva() throws Exception {
        service.creaSingola(
                aulaF01, docenteRossi, lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Programmazione I"
        );
        repositoryStub.datiPersistiti.clear();

        service.salva();

        assertEquals(1, repositoryStub.datiPersistiti.size());
        assertEquals("Programmazione I", repositoryStub.datiPersistiti.get(0).getNomeAttivita());

        repositoryStub.fallisciInScrittura = true;
        assertThrows(PersistenzaException.class, () -> service.salva());
    }

    @Test
    public void testGetTutte() throws Exception {
        assertNotNull(service.getTutte());
        assertTrue(service.getTutte().isEmpty());

        service.creaSingola(
                aulaF01, docenteRossi, lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Analisi I"
        );
        service.creaSingola(
                aulaLab1, docenteBianchi, lunediFuturo,
                LocalTime.of(10, 30), LocalTime.of(12, 30),
                TipologiaAttivita.SEMINARIO, "Seminario AI"
        );

        assertEquals(2, service.getTutte().size());
    }

    @Test
    public void testCreaSingola() throws Exception {
        // Caso nominale
        Prenotazione creata = service.creaSingola(
                aulaF01, docenteRossi, lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Ingegneria del Software"
        );

        assertNotNull(creata);
        assertNotNull(creata.getId());
        assertFalse(creata.getId().trim().isEmpty());
        assertNull(creata.getIdSerieRicorrente());
        assertFalse(creata.isRicorrente());
        assertEquals(1, service.getTutte().size());
        assertEquals(1, repositoryStub.datiPersistiti.size());

        // Violazioni di validazione (ValidazioneException)
        LocalDate sabato = lunediFuturo.plusDays(5);
        assertThrows(ValidazioneException.class, () ->
            service.creaSingola(null, docenteRossi, lunediFuturo,
                    LocalTime.of(10, 30), LocalTime.of(12, 30), TipologiaAttivita.LEZIONE, "Corso"));

        assertThrows(ValidazioneException.class, () ->
            service.creaSingola(aulaF01, null, lunediFuturo,
                    LocalTime.of(10, 30), LocalTime.of(12, 30), TipologiaAttivita.LEZIONE, "Corso"));

        assertThrows(ValidazioneException.class, () ->
            service.creaSingola(aulaF01, docenteRossi, sabato,
                    LocalTime.of(10, 30), LocalTime.of(12, 30), TipologiaAttivita.LEZIONE, "Corso"));

        // Fuori fascia 08:30 - 18:30
        assertThrows(ValidazioneException.class, () ->
            service.creaSingola(aulaF01, docenteRossi, lunediFuturo,
                    LocalTime.of(8, 0), LocalTime.of(10, 0), TipologiaAttivita.LEZIONE, "Corso"));

        assertThrows(ValidazioneException.class, () ->
            service.creaSingola(aulaF01, docenteRossi, lunediFuturo,
                    LocalTime.of(17, 30), LocalTime.of(19, 0), TipologiaAttivita.LEZIONE, "Corso"));

        // Durata inferiore a 1 ora o minuti non allineati al 30Â° minuto
        assertThrows(ValidazioneException.class, () ->
            service.creaSingola(aulaF01, docenteRossi, lunediFuturo,
                    LocalTime.of(11, 0), LocalTime.of(11, 30), TipologiaAttivita.LEZIONE, "Corso"));

        assertThrows(ValidazioneException.class, () ->
            service.creaSingola(aulaF01, docenteRossi, lunediFuturo,
                    LocalTime.of(11, 15), LocalTime.of(12, 15), TipologiaAttivita.LEZIONE, "Corso"));

        // Conflitto su stessa aula e fascia oraria (ConflittoException)
        assertThrows(ConflittoException.class, () ->
            service.creaSingola(aulaF01, docenteBianchi, lunediFuturo,
                    LocalTime.of(9, 30), LocalTime.of(11, 30), TipologiaAttivita.SEMINARIO, "Conflitto Aula"));

        // Conflitto su stesso docente in un'altra aula
        assertThrows(ConflittoException.class, () ->
            service.creaSingola(aulaLab1, docenteRossi, lunediFuturo,
                    LocalTime.of(8, 30), LocalTime.of(10, 30), TipologiaAttivita.LEZIONE, "Conflitto Docente"));

        // Verifica margine post-esame di 60 minuti
        service.creaSingola(
                aulaLab1, docenteBianchi, lunediFuturo,
                LocalTime.of(14, 30), LocalTime.of(16, 30),
                TipologiaAttivita.ESAME, "Appello Basi di Dati"
        );
        assertThrows(ConflittoException.class, () ->
            service.creaSingola(aulaLab1, docenteRossi, lunediFuturo,
                    LocalTime.of(16, 30), LocalTime.of(17, 30), TipologiaAttivita.LEZIONE, "Subito dopo esame"));

        // Dopo i 60 minuti di tolleranza (alle 17:30) l'aula torna prenotabile
        assertDoesNotThrow(() ->
            service.creaSingola(aulaLab1, docenteRossi, lunediFuturo,
                    LocalTime.of(17, 30), LocalTime.of(18, 30), TipologiaAttivita.LEZIONE, "Dopo tolleranza"));
    }

    @Test
    public void testCreaRicorrente() throws Exception {
        LocalDate fineSerie = lunediFuturo.plusWeeks(2); // 3 occorrenze settimanali

        List<Prenotazione> serie = service.creaRicorrente(
                aulaF01, docenteRossi, lunediFuturo, fineSerie,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Corso Ricorrente"
        );

        assertEquals(3, serie.size());
        String idSerie = serie.get(0).getIdSerieRicorrente();
        assertNotNull(idSerie);
        assertFalse(idSerie.trim().isEmpty());

        for (int i = 0; i < serie.size(); i++) {
            Prenotazione occorrenza = serie.get(i);
            assertTrue(occorrenza.isRicorrente());
            assertEquals(idSerie, occorrenza.getIdSerieRicorrente());
            assertEquals(lunediFuturo.plusWeeks(i), occorrenza.getData());
        }
        assertEquals(3, service.getTutte().size());
        assertEquals(3, repositoryStub.datiPersistiti.size());

        // Data fine antecedente alla data inizio -> ValidazioneException
        assertThrows(ValidazioneException.class, () ->
            service.creaRicorrente(
                    aulaLab1, docenteBianchi, lunediFuturo, lunediFuturo.minusDays(1),
                    LocalTime.of(8, 30), LocalTime.of(10, 30),
                    TipologiaAttivita.LEZIONE, "Intervallo Errato"
            ));

        // AtomicitÃ in caso di conflitto intermedio (requisito FI4.8):
        // Occorrenza singola sulla 2Âª settimana di aulaLab1
        LocalDate secondaSettimana = lunediFuturo.plusWeeks(1);
        service.creaSingola(
                aulaLab1, docenteRossi, secondaSettimana,
                LocalTime.of(14, 30), LocalTime.of(16, 30),
                TipologiaAttivita.SEMINARIO, "Occupazione intermedia"
        );
        int totalePrima = service.getTutte().size();

        ConflittoException ex = assertThrows(ConflittoException.class, () ->
            service.creaRicorrente(
                    aulaLab1, docenteBianchi, lunediFuturo, fineSerie,
                    LocalTime.of(14, 30), LocalTime.of(16, 30),
                    TipologiaAttivita.LEZIONE, "Serie in conflitto"
            ));
        assertTrue(ex.getDateInConflitto().contains(secondaSettimana));
        // Nessuna occorrenza parziale deve essere salvata
        assertEquals(totalePrima, service.getTutte().size());
        assertEquals(totalePrima, repositoryStub.datiPersistiti.size());
    }

    @Test
    public void testModificaSingola() throws Exception {
        Prenotazione p1 = service.creaSingola(
                aulaF01, docenteRossi, lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Lezione Originale"
        );
        Prenotazione p2 = service.creaSingola(
                aulaF01, docenteBianchi, lunediFuturo,
                LocalTime.of(11, 30), LocalTime.of(13, 30),
                TipologiaAttivita.LEZIONE, "Lezione Successiva"
        );

        // Modifica valida (estensione fino alle 11:30 senza auto-conflitto)
        Prenotazione aggiornata = creaPrenotazioneManuale(
                p1.getId(), aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                "Lezione Aggiornata", lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(11, 30), null
        );
        service.modificaSingola(aggiornata);

        Prenotazione recuperata = service.getTutte().stream()
                .filter(p -> p.getId().equals(p1.getId()))
                .findFirst()
                .orElseThrow(AssertionError::new);
        assertEquals("Lezione Aggiornata", recuperata.getNomeAttivita());
        assertEquals(LocalTime.of(11, 30), recuperata.getOraFine());

        // Modifica che invade la fascia di p2 -> ConflittoException
        Prenotazione inConflitto = creaPrenotazioneManuale(
                p1.getId(), aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                "Lezione Aggiornata", lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(12, 30), null
        );
        assertThrows(ConflittoException.class, () -> service.modificaSingola(inConflitto));

        // Prenotazione inesistente -> ValidazioneException
        Prenotazione inesistente = creaPrenotazioneManuale(
                "ID-INESISTENTE", aulaF01, docenteRossi, TipologiaAttivita.LEZIONE,
                "Test", lunediFuturo,
                LocalTime.of(14, 30), LocalTime.of(16, 30), null
        );
        assertThrows(ValidazioneException.class, () -> service.modificaSingola(inesistente));
        assertThrows(ValidazioneException.class, () -> service.modificaSingola(null));
        assertNotNull(p2);
    }

    @Test
    public void testEliminaSingola() throws Exception {
        List<Prenotazione> serie = service.creaRicorrente(
                aulaF01, docenteRossi, lunediFuturo, lunediFuturo.plusWeeks(1),
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Corso Settimanale"
        );
        assertEquals(2, service.getTutte().size());

        // Eliminazione di una sola occorrenza della serie non deve eliminare l'altra
        String idDaRimuovere = serie.get(0).getId();
        String idSuperstite = serie.get(1).getId();

        service.eliminaSingola(idDaRimuovere);

        assertEquals(1, service.getTutte().size());
        assertEquals(idSuperstite, service.getTutte().get(0).getId());
        assertEquals(1, repositoryStub.datiPersistiti.size());
    }

    @Test
    public void testEliminaSerie() throws Exception {
        List<Prenotazione> serie = service.creaRicorrente(
                aulaF01, docenteRossi, lunediFuturo, lunediFuturo.plusWeeks(2),
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Serie da Eliminare"
        );
        Prenotazione singolaAltra = service.creaSingola(
                aulaLab1, docenteBianchi, lunediFuturo,
                LocalTime.of(10, 30), LocalTime.of(12, 30),
                TipologiaAttivita.SEMINARIO, "Seminario Indipendente"
        );
        assertEquals(4, service.getTutte().size());

        String idSerie = serie.get(0).getIdSerieRicorrente();
        service.eliminaSerie(idSerie);

        assertEquals(1, service.getTutte().size());
        assertEquals(singolaAltra.getId(), service.getTutte().get(0).getId());
        assertEquals(1, repositoryStub.datiPersistiti.size());
    }

    @Test
    public void testFiltraPrenotazioni() throws Exception {
        LocalDate martediFuturo = lunediFuturo.plusDays(1);
        LocalDate mercolediFuturo = lunediFuturo.plusDays(2);

        service.creaSingola(
                aulaF01, docenteRossi, lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Lezione LunedÃ¬"
        );
        service.creaSingola(
                aulaLab1, docenteBianchi, martediFuturo,
                LocalTime.of(10, 30), LocalTime.of(12, 30),
                TipologiaAttivita.ESAME, "Esame MartedÃ¬"
        );
        service.creaSingola(
                aulaF01, docenteBianchi, mercolediFuturo,
                LocalTime.of(14, 30), LocalTime.of(16, 30),
                TipologiaAttivita.SEMINARIO, "Seminario MercoledÃ¬"
        );

        // Nessun filtro -> restituisce tutte
        assertEquals(3, service.filtraPrenotazioni(null, null, null, null, null).size());

        // Filtro per aula
        assertEquals(2, service.filtraPrenotazioni(aulaF01, null, null, null, null).size());

        // Filtro per docente
        assertEquals(2, service.filtraPrenotazioni(null, docenteBianchi, null, null, null).size());

        // Filtro per tipologia
        assertEquals(1, service.filtraPrenotazioni(null, null, TipologiaAttivita.ESAME, null, null).size());

        // Filtro per intervallo date inclusivo
        assertEquals(2, service.filtraPrenotazioni(null, null, null, lunediFuturo, martediFuturo).size());

        // Filtro combinato
        List<Prenotazione> combinato = service.filtraPrenotazioni(
                aulaF01, docenteBianchi, TipologiaAttivita.SEMINARIO, martediFuturo, mercolediFuturo
        );
        assertEquals(1, combinato.size());
        assertEquals("Seminario MercoledÃ¬", combinato.get(0).getNomeAttivita());
    }

    @Test
    public void testTrovaAuleLibere() throws Exception {
        List<Aula> catalogo = Arrays.asList(aulaF01, aulaLab1, aulaPiccola);

        // Prenotazione su aulaF01 lunedÃ¬ 08:30 - 10:30
        service.creaSingola(
                aulaF01, docenteRossi, lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Occupazione F-01"
        );

        // Ricerca su data singola senza vincoli extra: aulaF01 Ã¨ occupata, restano aulaLab1 e aulaPiccola
        List<Aula> libere = service.trovaAuleLibere(
                catalogo, lunediFuturo, null,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                0, null, false, null
        );
        assertEquals(2, libere.size());
        assertFalse(libere.contains(aulaF01));

        // Filtro capienza minima >= 50 ed elettrificazione: resta solo aulaLab1
        List<Aula> filtrate = service.trovaAuleLibere(
                catalogo, lunediFuturo, null,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                50, null, true, null
        );
        assertEquals(1, filtrate.size());
        assertEquals(aulaLab1, filtrate.get(0));

        // Filtro tipologia LABORATORIO
        List<Aula> soloLab = service.trovaAuleLibere(
                catalogo, lunediFuturo, null,
                LocalTime.of(14, 30), LocalTime.of(16, 30),
                0, TipologiaAula.LABORATORIO, false, null
        );
        assertEquals(1, soloLab.size());
        assertEquals(aulaLab1, soloLab.get(0));

        // Verifica disponibilitÃ contestuale docente: docenteRossi Ã¨ impegnato 08:30 - 10:30 -> nessuna aula utilizzabile da lui
        List<Aula> conDocenteOccupato = service.trovaAuleLibere(
                catalogo, lunediFuturo, null,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                0, null, false, docenteRossi
        );
        assertTrue(conDocenteOccupato.isEmpty());

        // Ricerca su serie ricorrente (2 settimane): aulaLab1 viene occupata nella 2Âª settimana
        LocalDate secondaSettimana = lunediFuturo.plusWeeks(1);
        service.creaSingola(
                aulaLab1, docenteBianchi, secondaSettimana,
                LocalTime.of(14, 30), LocalTime.of(16, 30),
                TipologiaAttivita.LEZIONE, "Occupazione 2a settimana"
        );
        List<Aula> libereSuSerie = service.trovaAuleLibere(
                catalogo, lunediFuturo, secondaSettimana,
                LocalTime.of(14, 30), LocalTime.of(16, 30),
                0, null, false, null
        );
        assertFalse(libereSuSerie.contains(aulaLab1));
        assertTrue(libereSuSerie.contains(aulaF01));

        // Parametri temporali non validi -> ValidazioneException
        assertThrows(ValidazioneException.class, () ->
            service.trovaAuleLibere(
                    catalogo, lunediFuturo.plusDays(5), null,
                    LocalTime.of(8, 30), LocalTime.of(10, 30),
                    0, null, false, null
            ));
    }

    @Test
    public void testHaPrenotazioniFuturePerAula() throws Exception {
        LocalDateTime adesso = LocalDateTime.now();
        assertFalse(service.haPrenotazioniFuturePerAula("F-01", adesso));

        service.creaSingola(
                aulaF01, docenteRossi, lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Lezione Futura"
        );

        assertTrue(service.haPrenotazioniFuturePerAula("F-01", adesso));
        assertTrue(service.haPrenotazioniFuturePerAula("f-01", adesso)); // case-insensitive
        assertFalse(service.haPrenotazioniFuturePerAula("LAB-01", adesso));

        // Se il riferimento temporale Ã¨ successivo alla prenotazione, non risulta futura
        LocalDateTime dopoPrenotazione = LocalDateTime.of(lunediFuturo.plusDays(1), LocalTime.of(12, 0));
        assertFalse(service.haPrenotazioniFuturePerAula("F-01", dopoPrenotazione));
    }

    @Test
    public void testHaPrenotazioniFuturePerDocente() throws Exception {
        LocalDateTime adesso = LocalDateTime.now();
        assertFalse(service.haPrenotazioniFuturePerDocente("m.rossi@unisa.it", adesso));

        service.creaSingola(
                aulaF01, docenteRossi, lunediFuturo,
                LocalTime.of(8, 30), LocalTime.of(10, 30),
                TipologiaAttivita.LEZIONE, "Lezione Futura"
        );

        assertTrue(service.haPrenotazioniFuturePerDocente("m.rossi@unisa.it", adesso));
        assertTrue(service.haPrenotazioniFuturePerDocente("M.ROSSI@UNISA.IT", adesso)); // case-insensitive
        assertFalse(service.haPrenotazioniFuturePerDocente("l.bianchi@unisa.it", adesso));

        LocalDateTime dopoPrenotazione = LocalDateTime.of(lunediFuturo.plusDays(1), LocalTime.of(12, 0));
        assertFalse(service.haPrenotazioniFuturePerDocente("m.rossi@unisa.it", dopoPrenotazione));
    }

    private Prenotazione creaPrenotazioneManuale(String id, Aula aula, Docente docente,
                                                 TipologiaAttivita tipologia, String nomeAttivita,
                                                 LocalDate data, LocalTime oraInizio, LocalTime oraFine,
                                                 String idSerie) {
        return new Prenotazione(
                id,
                aula.getCodice(),
                docente.getEmail(),
                aula,
                docente,
                tipologia,
                nomeAttivita,
                data,
                oraInizio,
                oraFine,
                idSerie
        );
    }

    /**
     * Stub in-memory di {@link Repository} per isolare i test di {@link PrenotazioneService} dal file system.
     */
    private static class RepositoryStub implements Repository<Prenotazione> {

        private List<Prenotazione> datiPersistiti = new ArrayList<>();
        private boolean fallisciInLettura = false;
        private boolean fallisciInScrittura = false;

        @Override
        public List<Prenotazione> caricaTutti() throws PersistenzaException {
            if (fallisciInLettura) {
                throw new PersistenzaException("Errore simulato in lettura CSV prenotazioni");
            }
            return new ArrayList<>(datiPersistiti);
        }

        @Override
        public void salvaTutti(List<Prenotazione> elementi) throws PersistenzaException {
            if (fallisciInScrittura) {
                throw new PersistenzaException("Errore simulato in scrittura CSV prenotazioni");
            }
            datiPersistiti = new ArrayList<>(elementi);
        }
    }
}