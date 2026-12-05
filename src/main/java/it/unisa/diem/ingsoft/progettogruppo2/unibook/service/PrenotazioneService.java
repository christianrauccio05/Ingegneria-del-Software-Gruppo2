/**
 * @file PrenotazioneService.java
 * @brief Servizio centrale per creazione, modifica, cancellazione, filtro e ricerca disponibilità aule.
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
import it.unisa.diem.ingsoft.progettogruppo2.unibook.recurrence.RecurrencePolicy;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class PrenotazioneService {

    private final Repository<Prenotazione> repository;
    private final ConflictChecker conflictChecker;
    private final RecurrencePolicy recurrencePolicy;
    private final List<Prenotazione> prenotazioni;

    public PrenotazioneService(Repository<Prenotazione> repository,
                               ConflictChecker conflictChecker,
                               RecurrencePolicy recurrencePolicy) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void carica() throws PersistenzaException { throw new UnsupportedOperationException("Not supported yet."); }
    public void salva() throws PersistenzaException { throw new UnsupportedOperationException("Not supported yet."); }
    public List<Prenotazione> getTutte() { throw new UnsupportedOperationException("Not supported yet."); }

    public Prenotazione creaSingola(Aula aula, Docente docente, LocalDate data,
                                    LocalTime oraInizio, LocalTime oraFine,
                                    TipologiaAttivita tipologia, String descrizione)
            throws ValidazioneException, ConflittoException, PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Prenotazione> creaRicorrente(Aula aula, Docente docente, LocalDate dataInizio,
                                             LocalDate dataFineSerie, LocalTime oraInizio, LocalTime oraFine,
                                             TipologiaAttivita tipologia, String descrizione)
            throws ValidazioneException, ConflittoException, PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void modificaSingola(Prenotazione aggiornata)
            throws ValidazioneException, ConflittoException, PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void eliminaSingola(String idPrenotazione) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void eliminaSerie(String idSerie) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Prenotazione> filtraPrenotazioni(Aula aula, Docente docente, TipologiaAttivita tipologia,
                                                 LocalDate dal, LocalDate al) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Aula> trovaAuleLibere(List<Aula> catalogoAule, LocalDate data,
                                      LocalTime oraInizio, LocalTime oraFine,
                                      int capienzaMinima, TipologiaAula tipologia)
            throws ValidazioneException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
