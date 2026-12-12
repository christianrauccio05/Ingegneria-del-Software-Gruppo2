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

    private static final String HEADER = "email;nome;cognome";
    private static final int NUMERO_COLONNE = 3;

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
        return HEADER;
    }

    /**
     * @brief Serializza un'istanza di `Docente` in una riga CSV nel formato `email;nome;cognome`.
     * @param[in] elemento Istanza di `Docente` da serializzare.
     * @pre `elemento != null`
     * @return Riga CSV rappresentante il docente.
     */
    @Override
    protected String toCsvRow(Docente elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("Il docente da serializzare non può essere null.");
        }
        return String.join(";",
                elemento.getEmail(),
                elemento.getNome(),
                elemento.getCognome()
        );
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
        if (riga == null || riga.trim().isEmpty()) {
            throw new PersistenzaException("Riga CSV docente vuota o nulla.");
        }

        String[] colonne = riga.split(";", -1);
        if (colonne.length != NUMERO_COLONNE) {
            throw new PersistenzaException("Formato riga docente non valido (attese "
                    + NUMERO_COLONNE + " colonne, trovate " + colonne.length + "): " + riga);
        }

        String email = colonne[0].trim();
        String nome = colonne[1].trim();
        String cognome = colonne[2].trim();

        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new PersistenzaException("Indirizzo e-mail malformato nella riga docente: " + riga);
        }

        try {
            return new Docente(email, nome, cognome);
        } catch (IllegalArgumentException e) {
            throw new PersistenzaException("Dati malformati nella riga docente: " + riga, e);
        }
    }
}