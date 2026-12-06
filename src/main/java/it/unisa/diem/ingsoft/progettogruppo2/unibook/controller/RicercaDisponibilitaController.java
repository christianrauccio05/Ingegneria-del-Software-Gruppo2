/**
 * @file RicercaDisponibilitaController.java
 * @brief Controller JavaFX per la ricerca delle aule libere in base a fascia oraria e requisiti strutturali (requisiti BF04, UC3.6).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import javafx.fxml.FXML;

/**
 * @brief Gestisce il modulo di ricerca rapida delle aule disponibili e l'avvio della prenotazione diretta dall'esito.
 * @author Andrea
 */
public class RicercaDisponibilitaController {

    private AulaService aulaService;
    private PrenotazioneService prenotazioneService;

    /**
     * @brief Inietta i servizi necessari alla verifica di disponibilità delle aule.
     * @param[in] aulaService Servizio per accedere al catalogo completo delle aule.
     * @param[in] prenotazioneService Servizio per filtrare le aule prive di conflitti nella fascia oraria indicata.
     * @pre `aulaService != null && prenotazioneService != null`
     * @post I servizi sono inizializzati e la vista di ricerca è pronta all'uso.
     */
    public void initServices(AulaService aulaService, PrenotazioneService prenotazioneService) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Esegue la ricerca delle aule libere in base a data, fascia oraria, capienza minima e tipologia selezionate (FI4.1).
     */
    @FXML
    private void onCercaAuleLibere() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Apre il dialogo di prenotazione precompilato con l'aula disponibile selezionata e i parametri di ricerca (FI4.2).
     */
    @FXML
    private void onPrenotaAulaSelezionata() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}