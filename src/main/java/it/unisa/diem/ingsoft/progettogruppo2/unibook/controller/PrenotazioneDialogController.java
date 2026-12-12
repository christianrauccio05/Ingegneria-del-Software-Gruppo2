/**
 * @file PrenotazioneDialogController.java
 * @brief Controller JavaFX per la finestra modale di creazione e modifica di una prenotazione (requisiti UC3.1, UC3.2, IU3).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAttivita;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * @brief Gestisce il modulo modale per inserire una nuova prenotazione (singola o ricorrente) o modificarne una esistente.
 * @author Andrea
 */
public class PrenotazioneDialogController {

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;
    private Prenotazione prenotazioneInModifica;

    @FXML
    private ComboBox<Aula> cmbAula;

    @FXML
    private ComboBox<Docente> cmbDocente;

    @FXML
    private ComboBox<TipologiaAttivita> cmbTipologiaAttivita;

    @FXML
    private TextField txtNomeAttivita;

    @FXML
    private DatePicker dpDataInizio;

    @FXML
    private DatePicker dpDataFineSerie;

    @FXML
    private CheckBox chkRicorrente;

    @FXML
    private ComboBox<LocalTime> cmbOraInizio;

    @FXML
    private ComboBox<LocalTime> cmbOraFine;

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
        this.aulaService = Objects.requireNonNull(aulaService, "aulaService non può essere null");
        this.docenteService = Objects.requireNonNull(docenteService, "docenteService non può essere null");
        this.prenotazioneService = Objects.requireNonNull(prenotazioneService, "prenotazioneService non può essere null");
        this.prenotazioneInModifica = prenotazioneInModifica;

        popolaComboBase();

        if (prenotazioneInModifica != null) {
            if (cmbAula != null) cmbAula.setValue(prenotazioneInModifica.getAula());
            if (cmbDocente != null) cmbDocente.setValue(prenotazioneInModifica.getDocente());
            if (cmbTipologiaAttivita != null) cmbTipologiaAttivita.setValue(prenotazioneInModifica.getTipologiaAttivita());
            if (txtNomeAttivita != null) txtNomeAttivita.setText(prenotazioneInModifica.getNomeAttivita());
            if (dpDataInizio != null) dpDataInizio.setValue(prenotazioneInModifica.getData());
            if (cmbOraInizio != null) cmbOraInizio.setValue(prenotazioneInModifica.getOraInizio());
            if (cmbOraFine != null) cmbOraFine.setValue(prenotazioneInModifica.getOraFine());

            if (chkRicorrente != null) {
                chkRicorrente.setSelected(prenotazioneInModifica.isRicorrente());
                chkRicorrente.setDisable(true);
            }
            if (dpDataFineSerie != null) {
                dpDataFineSerie.setDisable(true);
            }
        }
    }

    /**
     * @brief Inizializza il modulo in modalità inserimento precompilando i parametri provenienti dalla ricerca disponibilità (requisiti FI4.4, UC3.1).
     * @param[in] aulaService Servizio per la gestione delle a