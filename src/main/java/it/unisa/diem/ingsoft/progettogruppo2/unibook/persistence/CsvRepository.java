/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file CsvRepository.java
 * @brief Classe astratta che implementa la persistenza su file CSV in codifica UTF-8.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import java.nio.file.Path;
import java.util.List;

 /**
 *
 * @author marco
 */
public abstract class CsvRepository<T> implements Repository<T> {

    protected final Path filePath;

    /**
     * @brief Costruisce un repository CSV associato al percorso specificato.
     * @param filePath Percorso del file CSV.
     */
    protected CsvRepository(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<T> caricaTutti() throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void salvaTutti(List<T> elementi) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la riga di intestazione del file CSV.
     * @return Intestazione CSV.
     */
    protected abstract String getHeaderCsv();

    /**
     * @brief Serializza un'entità in una riga CSV.
     * @param elemento Entità da convertire.
     * @return Riga formattata in CSV.
     */
    protected abstract String toCsvRow(T elemento);

    /**
     * @brief Deserializza una riga CSV nella corrispondente entità.
     * @param riga Riga letta dal file CSV.
     * @return Istanza dell'entità ricostruita.
     * @throws PersistenzaException Se la riga ha formato invalido.
     */
    protected abstract T fromCsvRow(String riga) throws PersistenzaException;
}

