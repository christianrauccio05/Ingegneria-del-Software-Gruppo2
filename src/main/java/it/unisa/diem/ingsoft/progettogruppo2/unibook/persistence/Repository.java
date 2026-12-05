/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file Repository.java
 * @brief Interfaccia generica per le operazioni di persistenza delle entità.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import java.util.List;

 /**
 *
 * @author marco
 */
public interface Repository<T> {

    /**
     * @brief Carica tutti gli elementi dall'archivio persistente.
     * @return Lista degli elementi caricati.
     * @throws PersistenzaException In caso di errore di lettura o parsing.
     */
    List<T> caricaTutti() throws PersistenzaException;

    /**
     * @brief Salva l'intera collezione di elementi sull'archivio persistente.
     * @param elementi Lista degli elementi da salvare.
     * @throws PersistenzaException In caso di errore di scrittura su file.
     */
    void salvaTutti(List<T> elementi) throws PersistenzaException;
}

