/**
 * @file PrenotazioneDialogController.java
 * @brief Controller JavaFX per la finestra modale di creazione e modifica di una prenotazione (requisiti UC3.1, UC3.2, IU3).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import javafx.fxml.FXML;

/**
 * @brief Gestisce il modulo modale per inserire una nuova prenotazione (singola o ricorrente) o modificarne una esistente.
 * @author Andrea
 */
public class PrenotazioneDialogController {

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;
    private Prenotazione prenotazioneInModifica;

    /**
     * @brief Inizializza i servizi e i dati del modulo in modalità creazione (`prenotazioneInModifica == null`) o modifica.
     * @param[in] aulaService Servizio per popolare la selezione delle aule.
     * @param[in] docenteService Servizio per popolare la selezione dei docenti.
     * @param[in] prenotazioneService Servizio per salvare la nuova prenotazione o aggiornare quella esistente.
     * @param[in] prenotazioneInModifica Prenotazione da modificare, oppure `null` in caso di nuovo inserimento.
     * @pre `aulaService != null && docenteService != null && prenotazioneService != null`
     * @post I controlli del dialogo sono inizializzati e precompilati se `prenotazioneInModifica != null`.
     */
    public void initDati(AulaService aulaService, DocenteService docenteService,
                         PrenotazioneService prenotazioneService, Prenotazione prenotazioneInModifica) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Valida i dati inseriti nel modulo, invoca il servizio prenotazioni e chiude la finestra in caso di successo.
     */
    @FXML
    private void onConferma() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Chiude la finestra modale senza salvare alcuna modifica.
     */
    @FXML
    private void onAnnulla() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}