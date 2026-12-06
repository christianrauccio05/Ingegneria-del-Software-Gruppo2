/**
 * @file CsvRepository.java
 * @brief Classe astratta che implementa la persistenza su file CSV in codifica UTF-8 (requisiti FI5.1, FI5.2, NF2, IS1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import java.nio.file.Path;
import java.util.List;

/**
 * @brief Implementazione base astratta del pattern Repository su file di testo CSV con delimitatore `;` e codifica UTF-8.
 * @param <T> Tipo dell'entità serializzata nel file CSV.
 * @author marco
 * @invariant `filePath != null`
 */
public abstract class CsvRepository<T> implements Repository<T> {

    protected final Path filePath;

    /**
     * @brief Costruisce un repository CSV associato al percorso specificato.
     * @param[in] filePath Percorso del file CSV su file system locale.
     * @pre `filePath != null`
     * @post L'istanza è inizializzata con il percorso `filePath` fornito.
     */
    protected CsvRepository(Path filePath) {
        this.filePath = filePath;
    }

    /**
     * @brief Carica tutti i record dal file CSV in codifica UTF-8 saltando la riga di intestazione.
     * @return Lista delle entità deserializzate dal file CSV (vuota se il file non esiste ancora).
     * @post Il valore restituito non è mai `null`.
     * @throws PersistenzaException Se si verifica un errore di lettura I/O oppure una riga del file risulta malformata o corrotta.
     */
    @Override
    public List<T> caricaTutti() throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Salva in modo atomico l'intera collezione di entità sul file CSV in codifica UTF-8.
     * @param[in] elementi Lista delle entità da serializzare e scrivere su file.
     * @pre `elementi != null`
     * @post Il file CSV contiene la riga di intestazione seguita da una riga per ciascun elemento della lista.
     * @throws PersistenzaException Se si verifica un errore di scrittura su file system.
     */
    @Override
    public void salvaTutti(List<T> elementi) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la riga di intestazione del file CSV.
     * @return Stringa contenente i nomi delle colonne separati dal delimitatore `;`.
     * @post Il valore restituito non è nullo né vuoto.
     */
    protected abstract String getHeaderCsv();

    /**
     * @brief Serializza un'entità in una riga CSV.
     * @param[in] elemento Entità da convertire in formato testuale CSV.
     * @pre `elemento != null`
     * @return Riga formattata con i campi dell'entità separati dal delimitatore `;`.
     */
    protected abstract String toCsvRow(T elemento);

    /**
     * @brief Deserializza una riga CSV nella corrispondente entità di dominio.
     * @param[in] riga Riga letta dal file CSV.
     * @pre `riga != null`
     * @return Istanza dell'entità ricostruita a partire dai campi della riga.
     * @throws PersistenzaException Se il numero di colonne o il formato dei campi nella riga non è valido.
     */
    protected abstract T fromCsvRow(String riga) throws PersistenzaException;
}
