/**
 * @file DocenteCsvRepository.java
 * @brief Implementazione della persistenza CSV per le entità Docente (requisiti ED2, IS1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import java.nio.file.Path;

/**
 * @brief Repository concreto per la serializzazione e deserializzazione dei docenti su file `docenti.csv`.
 * @author marco
 * @invariant `filePath != null`
 */
public class DocenteCsvRepository extends CsvRepository<Docente> {

    /**
     * @brief Costruisce un repository CSV per la gestione dell'anagrafica docenti.
     * @param[in] filePath Percorso del file CSV dei docenti.
     * @pre `filePath != null`
     * @post L'istanza è inizializzata con il percorso `filePath` fornito.
     */
    public DocenteCsvRepository(Path filePath) {
        super(filePath);
    }

    /**
     * @brief Restituisce l'intestazione CSV per l'anagrafica docenti (`email;nome;cognome`).
     * @return Riga di intestazione del file `docenti.csv`.
     */
    @Override
    protected String getHeaderCsv() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Serializza un'istanza di `Docente` in una riga CSV nel formato `email;nome;cognome`.
     * @param[in] elemento Istanza di `Docente` da serializzare.
     * @pre `elemento != null`
     * @return Riga CSV rappresentante il docente.
     */
    @Override
    protected String toCsvRow(Docente elemento) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Deserializza una riga del file `docenti.csv` ricostruendo la corrispondente istanza di `Docente`.
     * @param[in] riga Riga letta dal file CSV dei docenti.
     * @pre `riga != null`
     * @return Istanza di `Docente` ricostruita.
     * @throws PersistenzaException Se la riga non contiene esattamente 3 colonne valide o l'e-mail risulta malformata.
     */
    @Override
    protected Docente fromCsvRow(String riga) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}