/**
 * @file PrenotazioneDialogController.java
 * @brief Controller JavaFX per la finestra modale di creazione e modifica di una prenotazione (requisiti UC3.1, UC3.2, IU3).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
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
     * @brief Inizializza il modulo in modalità inserimento precompilando i parametri provenienti dalla ricerca disponibilità (requisiti FI4.4, UC3.1).
     * @param[in] aulaService Servizio per la gestione delle aule.
     * @param[in] docenteService Servizio per la gestione dei docenti.
     * @param[in] prenotazioneService Servizio per il salvataggio della prenotazione.
     * @param[in] aulaPreselezionata Aula selezionata dai risultati della ricerca.
     * @param[in] docentePreselezionato Docente opzionale selezionato nella ricerca (`null` se non specificato).
     * @param[in] dataInizio Data singola o data iniziale della serie ricorrente.
     * @param[in] dataFineSerie Data finale della serie ricorrente (`null` se prenotazione singola).
     * @param[in] oraInizio Orario di inizio preselezionato.
     * @param[in] oraFine Orario di fine preselezionato.
     * @pre `aulaService != null && docenteService != null && prenotazioneService != null`
     * @post Il modulo è pronto per una nuova creazione (`prenotazioneInModifica == null`) con i campi preimpostati.
     */
    public void initPrecompilato(AulaService aulaService, DocenteService docenteService,
                                 PrenotazioneService prenotazioneService, Aula aulaPreselezionata,
                                 Docente docentePreselezionato, LocalDate dataInizio,
                                 LocalDate dataFineSerie, LocalTime oraInizio, LocalTime oraFine) {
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