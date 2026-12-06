/**
 * @file Repository.java
 * @brief Interfaccia generica per le operazioni di persistenza delle entità del dominio (requisiti FI5.1, FI5.2, IS1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import java.util.List;

/**
 * @brief Contratto generico per il caricamento e il salvataggio persistente di collezioni di entità.
 * @param <T> Tipo dell'entità gestita dal repository.
 * @author marco
 */
public interface Repository<T> {

    /**
     * @brief Carica tutti gli elementi dall'archivio persistente.
     * @return Lista degli elementi caricati dall'archivio (vuota se l'archivio non esiste o non contiene record).
     * @post Il valore restituito non è mai `null`.
     * @throws PersistenzaException In caso di errore di I/O, formato non valido o file corrotto durante la lettura.
     */
    List<T> caricaTutti() throws PersistenzaException;

    /**
     * @brief Salva l'intera collezione di elementi sull'archivio persistente.
     * @param[in] elementi Lista degli elementi da persistere.
     * @pre `elementi != null`
     * @post Tutti gli elementi contenuti in `elementi` risultano salvati in modo persistente nell'archivio.
     * @throws PersistenzaException In caso di errore di I/O durante la scrittura su archivio.
     */
    void salvaTutti(List<T> elementi) throws PersistenzaException;
}