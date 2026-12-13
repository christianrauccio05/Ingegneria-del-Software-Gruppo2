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
        initDati(aulaService, docenteService, prenotazioneService, null);

        if (cmbAula != null) cmbAula.setValue(aulaPreselezionata);
        if (cmbDocente != null) cmbDocente.setValue(docentePreselezionato);
        if (dpDataInizio != null) dpDataInizio.setValue(dataInizio);
        if (cmbOraInizio != null) cmbOraInizio.setValue(oraInizio);
        if (cmbOraFine != null) cmbOraFine.setValue(oraFine);

        boolean isSerie = (dataFineSerie != null && !dataFineSerie.equals(dataInizio));
        if (chkRicorrente != null) chkRicorrente.setSelected(isSerie);
        if (dpDataFineSerie != null) dpDataFineSerie.setValue(isSerie ? dataFineSerie : null);
    }

    /**
     * @brief Valida i dati inseriti nel modulo, invoca il servizio prenotazioni e chiude la finestra in caso di successo.
     */
    @FXML
    private void onConferma() {
        try {
            Aula aula = (cmbAula != null) ? cmbAula.getValue() : null;
            Docente docente = (cmbDocente != null) ? cmbDocente.getValue() : null;
            TipologiaAttivita tipologia = (cmbTipologiaAttivita != null) ? cmbTipologiaAttivita.getValue() : null;
            String descrizione = (txtNomeAttivita != null) ? txtNomeAttivita.getText().trim() : "";
            LocalDate dataInizio = (dpDataInizio != null) ? dpDataInizio.getValue() : null;
            LocalTime oraInizio = (cmbOraInizio != null) ? cmbOraInizio.getValue() : null;
            LocalTime oraFine = (cmbOraFine != null) ? cmbOraFine.getValue() : null;

            if (aula == null || docente == null || tipologia == null || descrizione.isEmpty()
                    || dataInizio == null || oraInizio == null || oraFine == null) {
                mostraErrore("Campi mancanti", "Compila tutti i campi obbligatori prima di confermare.");
                return;
            }

            if (prenotazioneInModifica != null) {
                Prenotazione aggiornata = new Prenotazione(
                        prenotazioneInModifica.getId(),
                        aula.getCodice(),
                        docente.getEmail(),
                        aula,
                        docente,
                        tipologia,
                        descrizione,
                        dataInizio,
                        oraInizio,
                        oraFine,
                        prenotazioneInModifica.getIdSerieRicorrente()
                );
                prenotazioneService.modificaSingola(aggiornata);
            } else if (chkRicorrente != null && chkRicorrente.isSelected()) {
                LocalDate dataFineSerie = (dpDataFineSerie != null) ? dpDataFineSerie.getValue() : null;
                if (dataFineSerie == null) {
                    mostraErrore("Data fine mancante", "Specifica la data di fine ricorrenza (Al) per la serie settimanale.");
                    return;
                }
                prenotazioneService.creaRicorrente(
                        aula, docente, dataInizio, dataFineSerie, oraInizio, oraFine, tipologia, descrizione
                );
            } else {
                prenotazioneService.creaSingola(
                        aula, docente, dataInizio, oraInizio, oraFine, tipologia, descrizione
                );
            }

            prenotazioneService.salva();
            chiudiDialog();
        } catch (Exception e) {
            mostraErrore("Errore salvataggio prenotazione", e.getMessage());
        }
    }

    /**
     * @brief Chiude la finestra modale senza salvare alcuna modifica.
     */
    @FXML
    private void onAnnulla() {
        chiudiDialog();
    }

    /**
     * @brief Popola i menu a tendina con le aule, i docenti, le tipologie di attività e le fasce orarie 08:30-18:30.
     */
    private void popolaComboBase() {
        if (cmbAula != null) {
            cmbAula.getItems().setAll(aulaService.getTutte());
        }
        if (cmbDocente != null) {
            cmbDocente.getItems().setAll(docenteService.getTutti());
        }
        if (cmbTipologiaAttivita != null) {
            cmbTipologiaAttivita.getItems().setAll(TipologiaAttivita.values());
        }
        if (cmbOraInizio != null) {
            cmbOraInizio.getItems().clear();
            for (int ora = 8; ora <= 17; ora++) {
                cmbOraInizio.getItems().add(LocalTime.of(ora, 30));
            }
        }
        if (cmbOraFine != null) {
            cmbOraFine.getItems().clear();
            for (int ora = 9; ora <= 18; ora++) {
                cmbOraFine.getItems().add(LocalTime.of(ora, 30));
            }
        }
    }

    /**
     * @brief Chiude lo stage corrente della finestra modale.
     */
    private void chiudiDialog() {
        if (txtNomeAttivita != null && txtNomeAttivita.getScene() != null) {
            Stage stage = (Stage) txtNomeAttivita.getScene().getWindow();
            stage.close();
        }
    }

    /**
     * @brief Visualizza una finestra modale di errore (requisito IU3).
     * @param[in] titolo Titolo della finestra di avviso.
     * @param[in] messaggio Testo descrittivo dell'errore.
     */
    private void mostraErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}