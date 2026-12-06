/**
 * @file AulaCsvRepository.java
 * @brief Implementazione della persistenza CSV per le entità Aula (requisiti ED1, IS1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import java.nio.file.Path;

/**
 * @brief Repository concreto per la serializzazione e deserializzazione delle aule su file `aule.csv`.
 * @author marco
 * @invariant `filePath != null`
 */
public class AulaCsvRepository extends CsvRepository<Aula> {

    /**
     * @brief Costruisce un repository CSV per la gestione dell'anagrafica aule.
     * @param[in] filePath Percorso del file CSV delle aule.
     * @pre `filePath != null`
     * @post L'istanza è inizializzata con il percorso `filePath` fornito.
     */
    public AulaCsvRepository(Path filePath) {
        super(filePath);
    }

    /**
     * @brief Restituisce l'intestazione CSV per l'anagrafica aule (`codice;nome;edificio;piano;capienza;tipologia;elettrificata`).
     * @return Riga di intestazione del file `aule.csv`.
     */
    @Override
    protected String getHeaderCsv() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Serializza un'istanza di `Aula` in una riga CSV nel formato `codice;nome;edificio;piano;capienza;tipologia;elettrificata`.
     * @param[in] elemento Istanza di `Aula` da serializzare.
     * @pre `elemento != null`
     * @return Riga CSV rappresentante l'aula.
     */
    @Override
    protected String toCsvRow(Aula elemento) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Deserializza una riga del file `aule.csv` ricostruendo la corrispondente istanza di `Aula`.
     * @param[in] riga Riga letta dal file CSV delle aule.
     * @pre `riga != null`
     * @return Istanza di `Aula` ricostruita.
     * @throws PersistenzaException Se la riga non contiene esattamente 7 colonne valide o contiene valori malformati.
     */
    @Override
    protected Aula fromCsvRow(String riga) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
