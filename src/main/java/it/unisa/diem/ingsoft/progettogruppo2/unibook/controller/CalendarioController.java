/**
 * @file CalendarioController.java
 * @brief Controller JavaFX per la visualizzazione del calendario e la gestione delle prenotazioni (requisiti BF03, UC3, IU1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAttivita;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @brief Gestisce la griglia/lista delle prenotazioni, i filtri di visualizzazione e l'apertura dei dialoghi di creazione/modifica.
 * @author Andrea
 */
public class CalendarioController {

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    @FXML
    private TableView<Prenotazione> tablePrenotazioni;

    @FXML
    private ComboBox<Aula> cmbFiltroAula;

    @FXML
    private ComboBox<Docente> cmbFiltroDocente;

    @FXML
    private ComboBox<TipologiaAttivita> cmbFiltroTipologia;

    @FXML
    private DatePicker dpDal;

    @FXML
    private DatePicker dpAl;

    private final ObservableList<Prenotazione> listaPrenotazioni = FXCollections.observableArrayList();

    /**
     * @brief Inietta i servizi necessari al controller del calendario e carica le prenotazioni attive.
     * @param[in] aulaService Servizio per il recupero delle aule nei filtri e nei dialoghi.
     * @param[in] docenteService Servizio per il recupero dei docenti nei filtri e nei dialoghi.
     * @param[in] prenotazioneService Servizio per la gestione e il filtraggio delle prenotazioni.
     * @pre `aulaService != null && docenteService != null && prenotazioneService != null`
     * @post I servizi sono inizializzati e la vista del calendario è popolata.
     */
    public void initServices(AulaService aulaService, DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.aulaService = Objects.requireNonNull(aulaService, "aulaService non può essere null");
        this.docenteService = Objects.requireNonNull(docenteService, "docenteService non può essere null");
        this.prenotazioneService = Objects.requireNonNull(prenotazioneService, "prenotazioneService non può essere null");

        if (cmbFiltroAula != null) {
            cmbFiltroAula.getItems().setAll(aulaService.getTutte());
        }
        if (cmbFiltroDocente != null) {
            cmbFiltroDocente.getItems().setAll(docenteService.getTutti());
        }
        if (cmbFiltroTipologia != null) {
            cmbFiltroTipologia.getItems().setAll(TipologiaAttivita.values());
        }

        aggiornaVista(prenotazioneService.getTutte());
    }

    /**
     * @brief Apre la finestra di dialogo per l'inserimento di una nuova prenotazione singola (UC3.2) o ricorrente (UC3.3).
     */
    @FXML
    private void onNuovaPrenotazione() {
        apriDialogPrenotazione(null);
    }

    /**
     * @brief Apre la finestra di dialogo precompilata per modificare la prenotazione selezionata (UC3.6).
     */
    @FXML
    private void onModificaPrenotazione() {
        Prenotazione selezionata = getPrenotazioneSelezionata();
        if (selezionata == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona una prenotazione dall'elenco per modificarla.");
            return;
        }
        apriDialogPrenotazione(selezionata);
    }

    /**
     * @brief Gestisce la cancellazione della prenotazione selezionata (singola occorrenza o intera serie ricorrente) (UC3.7 / UC3.8).
     */
    @FXML
    private void onEliminaPrenotazione() {
        Prenotazione selezionata = getPrenotazioneSelezionata();
        if (selezionata == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona una prenotazione dall'elenco da eliminare.");
            return;
        }

        try {
            if (selezionata.isRicorrente()) {
                ButtonType btnSingola = new ButtonType("Solo questa occorrenza");
                ButtonType btnSerie = new ButtonType("Tutta la serie futura");
                ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

                Alert scelta = new Alert(Alert.AlertType.CONFIRMATION,
                        "La prenotazione selezionata appartiene a una serie ricorrente. Come vuoi procedere?",
                        btnSingola, btnSerie, btnAnnulla);
                scelta.setTitle("Eliminazione prenotazione ricorrente");
                scelta.setHeaderText(null);

                Optional<ButtonType> risultato = scelta.showAndWait();
                if (risultato.isPresent() && risultato.get() == btnSingola) {
                    prenotazioneService.eliminaSingola(selezionata.getId());
                } else if (risultato.isPresent() && risultato.get() == btnSerie) {
                    prenotazioneService.eliminaSerie(selezionata.getIdSerieRicorrente());
                } else {
                    return;
                }
            } else {
                Alert conferma = new Alert(Alert.AlertType.CONFIRMATION,
                        "Confermi l'eliminazione definitiva della prenot