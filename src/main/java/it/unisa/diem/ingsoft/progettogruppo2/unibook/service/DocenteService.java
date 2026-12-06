/**
 * @file DocenteService.java
 * @brief Servizio di business logic per la gestione dell'anagrafica dei docenti.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.DuplicatoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ValidazioneException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.Repository;
import java.util.List;
import java.util.Optional;

public class DocenteService {

    private final Repository<Docente> repository;
    private final List<Docente> docenti;

    public DocenteService(Repository<Docente> repository) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void carica() throws PersistenzaException { throw new UnsupportedOperationException("Not supported yet."); }
    public void salva() throws PersistenzaException { throw new UnsupportedOperationException("Not supported yet."); }
    public List<Docente> getTutti() { throw new UnsupportedOperationException("Not supported yet."); }
    public Optional<Docente> cercaPerMatricola(String matricola) { throw new UnsupportedOperationException("Not supported yet."); }

    public void aggiungi(Docente docente) throws ValidazioneException, DuplicatoException, PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void modifica(Docente docenteModificato) throws ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void elimina(String matricola, boolean haPrenotazioniAssociate) throws ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
