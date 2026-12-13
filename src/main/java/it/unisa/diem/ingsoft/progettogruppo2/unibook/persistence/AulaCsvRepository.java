/**
 * @file AulaCsvRepository.java
 * @brief Implementazione della persistenza CSV per le entità Aula (requisiti ED1, IS1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
import java.nio.file.Path;

/**
 * @brief Repository concreto per la serializzazione e deserializzazione delle aule su file `aule.csv`.
 * @author marco
 * @invariant `filePath != null`
 */
public class AulaCsvRepository extends CsvRepository<Aula> {

    private static final String HEADER = "codice;nome;edificio;piano;capienza;tipologia;elettrificata";
    private static final int NUMERO_COLONNE = 7;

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
        return HEADER;
    }

    /**
     * @brief Serializza un'istanza di `Aula` in una riga CSV nel formato `codice;nome;edificio;piano;capienza;tipologia;elettrificata`.
     * @param[in] elemento Istanza di `Aula` da serializzare.
     * @pre `elemento != null`
     * @return Riga CSV rappresentante l'aula.
     */
    @Override
    protected String toCsvRow(Aula elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("L'aula da serializzare non può essere null.");
        }
        return String.join(";",
                elemento.getCodice(),
                elemento.getNome(),
                elemento.getEdificio(),
                String.valueOf(elemento.getPiano()),
                String.valueOf(elemento.getCapienza()),
                elemento.getTipologia().name(),
                String.valueOf(elemento.isElettrificata())
        );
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
        if (riga == null || riga.trim().isEmpty()) {
            throw new PersistenzaException("Riga CSV aula vuota o nulla.");
        }

        String[] colonne = riga.split(";", -1);
        if (colonne.length != NUMERO_COLONNE) {
            throw new PersistenzaException("Formato riga aula non valido (attese "
                    + NUMERO_COLONNE + " colonne, trovate " + colonne.length + "): " + riga);
        }

        try {
            String codice = colonne[0].trim();
            String nome = colonne[1].trim();
            String edificio = colonne[2].trim();
            int piano = Integer.parseInt(colonne[3].trim());
            int capienza = Integer.parseInt(colonne[4].trim());
            TipologiaAula tipologia = TipologiaAula.valueOf(colonne[5].trim().toUpperCase());
            boolean elettrificata = parseBooleanoStretto(colonne[6].trim());

            return new Aula(codice, nome, edificio, piano, capienza, tipologia, elettrificata);
        } catch (IllegalArgumentException e) {
            throw new PersistenzaException("Dati malformati nella riga aula: " + riga, e);
        }
    }

    private boolean parseBooleanoStretto(String valore) {
        if ("true".equalsIgnoreCase(valore)) {
            return true;
        }
        if ("false".equalsIgnoreCase(valore)) {
            return false;
        }
        throw new IllegalArgumentException("Valore booleano non valido: " + valore);
    }
}