/**
 * @file MainController.java
 * @brief Controller principale dell'applicazione incaricato della navigazione tra le viste FXML (requisito IU1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import javafx.fxml.FXML;

/**
 * @brief Gestisce la finestra principale e il cambio dinamico delle sezioni funzionali (Calendario, Aule, Docenti, Ricerca).
 * @author Andrea
 */
public class MainController {

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    /**
     * @brief Inietta i servizi di business logic nel controller principale e inizializza la vista predefinita.
     * @param[in] aulaService Servizio per la gestione dell'anagrafica aule.
     * @param[in] docenteService Servizio per la gestione dell'anagrafica docenti.
     * @param[in] prenotazioneService Servizio per la gestione delle prenotazioni e della disponibilità.
     * @pre `aulaService != null && docenteService != null && prenotazioneService != null`
     * @post I riferimenti ai servizi sono inizializzati e viene caricata la vista iniziale del calendario.
     */
    public void initServices(AulaService aulaService, DocenteService docenteService, PrenotazioneService prenotazioneService) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Carica e visualizza nell'area centrale la vista dedicata al calendario e alle prenotazioni (UC3).
     */
    @FXML
    private void mostraCalendario() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Carica e visualizza nell'area centrale la vista dedicata alla gestione dell'anagrafica aule (UC1).
     */
    @FXML
    private void mostraAule() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Carica e visualizza nell'area centrale la vista dedicata alla gestione dell'anagrafica docenti (UC2).
     */
    @FXML
    private void mostraDocenti() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Carica e visualizza nell'area centrale la vista dedicata alla ricerca rapida delle aule libere (UC3.6).
     */
    @FXML
    private void mostraRicercaDisponibilita() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}