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
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.Repository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per il servizio di gestione delle aule {@link AulaService}.
 *
 * @author domenicoroseti
 */
public class AulaServiceTest {

    /**
     * Stub in-memory di {@link Repository} per testare {@link AulaService} in isolamento dal file system.
     */
    private static class InMemoryAulaRepository implements Repository<Aula> {

        private final List<Aula> datiSalvati = new ArrayList<>();
        private int salvataggiEffettuati = 0;
        private boolean simulaErroreLettura = false;
        private boolean simulaErroreScrittura = false;

        @Override
        public List<Aula> caricaTutti() throws PersistenzaException {
            if (simulaErroreLettura) {
                throw new PersistenzaException("Errore simulato durante il caricamento delle aule.");
            }
            return new ArrayList<>(datiSalvati);
        }

        @Override
        public void salvaTutti(List<Aula> elementi) throws PersistenzaException {
            if (simulaErroreScrittura) {
                throw new PersistenzaException("Errore simulato durante il salvataggio delle aule.");
            }
            datiSalvati.clear();
            datiSalvati.addAll(elementi);
            salvataggiEffettuati++;
        }
    }

    private InMemoryAulaRepository repository;
    private AulaService aulaService;
    private Aula aulaF01;
    private Aula aulaF03;
    private Aula labE2;

    public AulaServiceTest() {
    }

    @BeforeEach
    public void setUp() {
        repository = new InMemoryAulaRepository();
        aulaService = new AulaService(repository);

        aulaF01 = new Aula("F-01", "Aula F1", "F", 0, 220, TipologiaAula.AULA, true);
        aulaF03 = new Aula("F-03", "Aula F3", "F", 1, 140, TipologiaAula.AULA, false);
        labE2 = new Aula("E2-L1", "Laboratorio Informatica", "E2", 1, 45, TipologiaAula.LABORATORIO, true);
    }

    @Test
    public void testCarica() throws Exception {
        repository.datiSalvati.addAll(Arrays.asList(aulaF01, aulaF03));

        aulaService.carica();

        List<Aula> caricate = aulaService.getTutte();
        assertEquals(2, caricate.size());
        assertTrue(caricate.contains(aulaF01));
        assertTrue(caricate.contains(aulaF03));

        repository.simulaErroreLettura = true;
        assertThrows(PersistenzaException.class, () -> aulaService.carica());
    }

    @Test
    public void testSalva() throws Exception {
        aulaService.aggiungi(aulaF01);
        aulaService.aggiungi(labE2);
        repository.salvataggiEffettuati = 0;

        aulaService.salva();

        assertEquals(1, repository.salvataggiEffettuati);
        assertEquals(2, repository.datiSalvati.size());
        assertTrue(repository.datiSalvati.contains(aulaF01));
        assertTrue(repository.datiSalvati.contains(labE2));

        repository.simulaErroreScrittura = true;
        assertThrows(PersistenzaException.class, () -> aulaService.salva());
    }

    @Test
    public void testGetTutte() throws Exception {
        assertNotNull(aulaService.getTutte());
        assertTrue(aulaService.getTutte().isEmpty());

        aulaService.aggiungi(aulaF01);
        aulaService.aggiungi(aulaF03);

        List<Aula> tutte = aulaService.getTutte();
        assertEquals(2, tutte.size());
        assertEquals("F-01", tutte.get(0).getCodice());
        assertEquals("F-03", tutte.get(1).getCodice());
    }

    @Test
    public void testCercaPerCodice() throws Exception {
        aulaService.aggiungi(aulaF01);
        aulaService.aggiungi(labE2);

        Optional<Aula> trovataEsatta = aulaService.cercaPerCodice("F-01");
        assertTrue(trovataEsatta.isPresent());
        assertEquals(aulaF01, trovataEsatta.get());

        Optional<Aula> trovataCaseInsensitive = aulaService.cercaPerCodice("f-01");
        assertTrue(trovataCaseInsensitive.isPresent());
        assertEquals(aulaF01, trovataCaseInsensitive.get());

        assertFalse(aulaService.cercaPerCodice("Z-99").isPresent());
        assertFalse(aulaService.cercaPerCodice(null).isPresent());
        assertFalse(aulaService.cercaPerCodice("   ").isPresent());
    }

    @Test
    public void testAggiungi() throws Exception {
        aulaService.aggiungi(aulaF01);
        assertEquals(1, aulaService.getTutte().size());
        assertEquals(1, repository.salvataggiEffettuati);

        // Aula nulla
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungi(null));

        // Presenza del delimitatore CSV ';' nei campi testuali
        Aula aulaConPuntoEVirgola = new Aula("F-02", "Aula;F2", "F", 0, 120, TipologiaAula.AULA, true);
        assertThrows(ValidazioneException.class, () -> aulaService.aggiungi(aulaConPuntoEVirgola));

        // Codice duplicato (sia esatto sia case-insensitive)
        Aula duplicataEsatta = new Aula("F-01", "Altra Aula", "F", 1, 100, TipologiaAula.AULA, false);
        Aula duplicataCaseInsensitive = new Aula("f-01", "Altra Aula", "F", 1, 100, TipologiaAula.AULA, false);
        assertThrows(DuplicatoException.class, () -> aulaService.aggiungi(duplicataEsatta));
        assertThrows(DuplicatoException.class, () -> aulaService.aggiungi(duplicataCaseInsensitive));

        // Propagazione errore di persistenza
        repository.simulaErroreScrittura = true;
        assertThrows(PersistenzaException.class, () -> aulaService.aggiungi(aulaF03));
    }

    @Test
    public void testModifica() throws Exception {
        aulaService.aggiungi(aulaF01);
        repository.salvataggiEffettuati = 0;

        Aula modificata = new Aula("F-01", "Aula Magna F1", "F", 0, 250, TipologiaAula.AULA, false);
        aulaService.modifica(modificata);

        assertEquals(1, repository.salvataggiEffettuati);
        Optional<Aula> aggiornata = aulaService.cercaPerCodice("F-01");
        assertTrue(aggiornata.isPresent());
        assertEquals("Aula Magna F1", aggiornata.get().getNome());
        assertEquals(250, aggiornata.get().getCapienza());
        assertFalse(aggiornata.get().isElettrificata());

        // Aula nulla o inesistente
        assertThrows(ValidazioneException.class, () -> aulaService.modifica(null));
        Aula inesistente = new Aula("Z-99", "Aula Inesistente", "Z", 0, 80, TipologiaAula.AULA, true);
        assertThrows(ValidazioneException.class, () -> aulaService.modifica(inesistente));

        // Campo contenente ';'
        Aula invalidaCsv = new Aula("F-01", "Aula;Invalida", "F", 0, 200, TipologiaAula.AULA, true);
        assertThrows(ValidazioneException.class, () -> aulaService.modifica(invalidaCsv));
    }

    @Test
    public void testElimina() throws Exception {
        aulaService.aggiungi(aulaF01);
        aulaService.aggiungi(aulaF03);
        repository.salvataggiEffettuati = 0;

        // Blocco eliminazione se esistono prenotazioni future associate (FI1.4)
        assertThrows(ValidazioneException.class, () -> aulaService.elimina("F-01", true));
        assertTrue(aulaService.cercaPerCodice("F-01").isPresent());
        assertEquals(0, repository.salvataggiEffettuati);

        // Eliminazione consentita se non ci sono prenotazioni future
        aulaService.elimina("F-01", false);
        assertFalse(aulaService.cercaPerCodice("F-01").isPresent());
        assertEquals(1, aulaService.getTutte().size());
        assertEquals(1, repository.salvataggiEffettuati);

        // Codice inesistente, nullo o vuoto
        assertThrows(ValidazioneException.class, () -> aulaService.elimina("Z-99", false));
        assertThrows(ValidazioneException.class, () -> aulaService.elimina(null, false));
        assertThrows(ValidazioneException.class, () -> aulaService.elimina("   ", false));
    }

    @Test
    public void testCerca() throws Exception {
        aulaService.aggiungi(aulaF01); // 220, AULA, elettrificata = true
        aulaService.aggiungi(aulaF03); // 140, AULA, elettrificata = false
        aulaService.aggiungi(labE2);   // 45, LABORATORIO, elettrificata = true

        // Nessun filtro attivo -> tutte le aule
        assertEquals(3, aulaService.cerca(null, null, null, false).size());

        // Filtro testuale case-insensitive su nome o codice
        List<Aula> perTesto = aulaService.cerca("laboratorio", null, null, false);
        assertEquals(1, perTesto.size());
        assertEquals(labE2, perTesto.get(0));

        // Filtro per tipologia
        List<Aula> soloAule = aulaService.cerca(null, TipologiaAula.AULA, null, false);
        assertEquals(2, soloAule.size());

        // Filtro per capienza minima
        List<Aula> capienzaAlta = aulaService.cerca(null, null, 150, false);
        assertEquals(1, capienzaAlta.size());
        assertEquals(aulaF01, capienzaAlta.get(0));

        // Filtro per elettrificazione
        List<Aula> elettrificate = aulaService.cerca(null, null, null, true);
        assertEquals(2, elettrificate.size());
        assertTrue(elettrificate.contains(aulaF01));
        assertTrue(elettrificate.contains(labE2));

        // Combinazione di tutti i filtri
        List<Aula> combinata = aulaService.cerca("F", TipologiaAula.AULA, 100, true);
        assertEquals(1, combinata.size());
        assertEquals(aulaF01, combinata.get(0));
    }
}