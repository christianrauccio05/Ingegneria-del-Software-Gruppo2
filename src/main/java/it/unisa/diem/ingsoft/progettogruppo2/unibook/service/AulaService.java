/**
 * @file AulaService.java
 * @brief Servizio di business logic per la gestione dell'anagrafica delle aule.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.DuplicatoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ValidazioneException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.Repository;
import java.util.List;
import java.util.Optional;

public class AulaService {

    private final Repository<Aula> repository;
    private final List<Aula> aule;

    public AulaService(Repository<Aula> repository) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void carica() throws PersistenzaException { throw new UnsupportedOperationException("Not supported yet."); }
    public void salva() throws PersistenzaException { throw new UnsupportedOperationException("Not supported yet."); }
    public List<Aula> getTutte() { throw new UnsupportedOperationException("Not supported yet."); }
    public Optional<Aula> cercaPerCodice(String codice) { throw new UnsupportedOperationException("Not supported yet."); }

    public void aggiungi(Aula aula) throws ValidazioneException, DuplicatoException, PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void modifica(Aula aulaModificata) throws ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void elimina(String codice, boolean haPrenotazioniAssociate) throws ValidazioneException, PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
