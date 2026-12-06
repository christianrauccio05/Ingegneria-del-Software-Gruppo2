/**
 * @file DocentiController.java
 * @brief Controller JavaFX per la gestione grafica dell'anagrafica dei docenti e del carico didattico (requisiti BF02, UC2, IU2).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import javafx.fxml.FXML;

/**
 * @brief Gestisce la tabella dei docenti, il calcolo del carico didattico semestrale e le operazioni CRUD.
 * @author Andrea
 */
public class DocentiController {

    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    /**
     * @brief Inietta i servizi necessari al controller e popola la tabella dei docenti con il relativo carico didattico.
     * @param[in] docenteService Servizio per la gestione dell'anagrafica docenti.
     * @param[in] prenotazioneService Servizio prenotazioni utilizzato per calcolare le ore di lezione semestrali e verificare prenotazioni future.
     * @pre `docenteService != null && prenotazioneService != null`
     * @post I servizi sono inizializzati e l'elenco dei docenti è caricato nella vista.
     */
    public void initServices(DocenteService docenteService, PrenotazioneService prenotazioneService) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Gestisce l'inserimento di un nuovo docente previa validazione dell'e-mail istituzionale (UC2.1).
     */
    @FXML
    private void onAggiungiDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Gestisce la modifica di nome e/o cognome del docente selezionato nella tabella (UC2.2).
     */
    @FXML
    private void onModificaDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Gestisce l'eliminazione del docente selezionato verificando l'assenza di prenotazioni future (UC2.3).
     */
    @FXML
    private void onEliminaDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Filtra dinamicamente l'elenco dei docenti per cognome o indirizzo e-mail istituzionale (UC2.5).
     */
    @FXML
    private void onFiltraDocenti() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}