/**
 * @file AuleController.java
 * @brief Controller JavaFX per la gestione grafica dell'anagrafica delle aule (requisiti BF01, UC1, IU2).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import javafx.fxml.FXML;

/**
 * @brief Gestisce la tabella delle aule, i filtri di ricerca e le azioni di inserimento, modifica ed eliminazione.
 * @author Andrea
 */
public class AuleController {

    private AulaService aulaService;
    private PrenotazioneService prenotazioneService;

    /**
     * @brief Inietta i servizi necessari al controller e popola la tabella delle aule.
     * @param[in] aulaService Servizio per la gestione dell'anagrafica aule.
     * @param[in] prenotazioneService Servizio prenotazioni utilizzato per verificare eventuali prenotazioni future prima dell'eliminazione.
     * @pre `aulaService != null && prenotazioneService != null`
     * @post I servizi sono inizializzati e l'elenco delle aule è caricato nella vista.
     */
    public void initServices(AulaService aulaService, PrenotazioneService prenotazioneService) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Gestisce l'inserimento di una nuova aula previa validazione dei campi del modulo (UC1.1).
     */
    @FXML
    private void onAggiungiAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Gestisce la modifica dei dati dell'aula selezionata nella tabella (UC1.2).
     */
    @FXML
    private void onModificaAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Gestisce l'eliminazione dell'aula selezionata verificando l'assenza di prenotazioni future (UC1.3).
     */
    @FXML
    private void onEliminaAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Filtra dinamicamente l'elenco delle aule visualizzate in base ai criteri inseriti dall'utente (UC1.5).
     */
    @FXML
    private void onFiltraAule() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}