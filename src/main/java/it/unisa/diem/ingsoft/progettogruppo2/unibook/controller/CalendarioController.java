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
import java.time.LocalTime;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;

/**
 * @brief Gestisce la griglia/lista delle prenotazioni, i filtri di visualizzazione e l'apertura dei dialoghi di creazione/modifica.
 * @author Andrea
 */
public class CalendarioController {

    private static final String DIALOG_PRENOTAZIONE_PATH =
            "/it/unisa/diem/ingsoft/progettogruppo2/unibook/view/PrenotazioneDialog.fxml";

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    @FXML
    private TableView<Prenotazione> tablePrenotazioni;
    
    @FXML
    private TableColumn<Prenotazione, LocalDate> colData;

    @FXML
    private TableColumn<Prenotazione, LocalTime> colOraInizio;

    @FXML
    private TableColumn<Prenotazione, LocalTime> colOraFine;

    @FXML
    private TableColumn<Prenotazione, String> colAula;

    @FXML
    private TableColumn<Prenotazione, String> colDocente;

    @FXML
    private TableColumn<Prenotazione, TipologiaAttivita> colTipologia;

    @FXML
    private TableColumn<Prenotazione, String> colNomeAttivita;

    @FXML
    private TableColumn<Prenotazione, String> colRicorrente;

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

        inizializzaTabella();
        aggiornaVista(prenotazioneService.getTutte());
    }

    /**
     * @brief Configura le colonne e il ridimensionamento della tabella delle prenotazioni, preservando eventuali riferimenti storici.
     */
    private void inizializzaTabella() {
        if (colData != null) {
            colData.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getData()));
        }
        if (colOraInizio != null) {
            colOraInizio.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getOraInizio()));
        }
        if (colOraFine != null) {
            colOraFine.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getOraFine()));
        }
        if (colAula != null) {
            colAula.setCellValueFactory(cellData -> {
                Prenotazione p = cellData.getValue();
                Aula aula = p.getAula();
                String labelAula = (aula != null)
                        ? aula.getCodice() + " - " + aula.getNome()
                        : p.getCodiceAula() + " (storico)";
                return new SimpleStringProperty(labelAula);
            });
        }
        if (colDocente != null) {
            colDocente.setCellValueFactory(cellData -> {
                Prenotazione p = cellData.getValue();
                Docente docente = p.getDocente();
                String labelDocente = (docente != null)
                        ? docente.getCognome() + " " + docente.getNome()
                        : p.getEmailDocente() + " (storico)";
                return new SimpleStringProperty(labelDocente);
            });
        }
        if (colTipologia != null) {
            colTipologia.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getTipologiaAttivita()));
        }
        if (colNomeAttivita != null) {
            colNomeAttivita.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNomeAttivita()));
        }
        if (colRicorrente != null) {
            colRicorrente.setCellValueFactory(cellData ->
                    new SimpleStringProperty(cellData.getValue().isRicorrente() ? "Settimanale" : "Singola"));
        }
        if (tablePrenotazioni != null) {
            tablePrenotazioni.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        }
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
                        "Confermi l'eliminazione definitiva della prenotazione selezionata?",
                        ButtonType.YES, ButtonType.NO);
                conferma.setTitle("Conferma eliminazione");
                conferma.setHeaderText(null);

                if (conferma.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
                    return;
                }
                prenotazioneService.eliminaSingola(selezionata.getId());
            }

            prenotazioneService.salva();
            onApplicaFiltri();
            mostraAlert(Alert.AlertType.INFORMATION, "Operazione completata", "Prenotazione eliminata con successo.");
        } catch (Exception e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore eliminazione", e.getMessage());
        }
    }

    /**
     * @brief Applica i filtri selezionati (aula, docente, tipologia attività, intervallo di date) all'elenco prenotazioni (UC3.5).
     */
    @FXML
    private void onApplicaFiltri() {
        Aula aula = (cmbFiltroAula != null) ? cmbFiltroAula.getValue() : null;
        Docente docente = (cmbFiltroDocente != null) ? cmbFiltroDocente.getValue() : null;
        TipologiaAttivita tipologia = (cmbFiltroTipologia != null) ? cmbFiltroTipologia.getValue() : null;
        LocalDate dal = (dpDal != null) ? dpDal.getValue() : null;
        LocalDate al = (dpAl != null) ? dpAl.getValue() : null;

        if (dal != null && al != null && dal.isAfter(al)) {
            mostraAlert(Alert.AlertType.WARNING, "Intervallo non valido", "La data di inizio filtro (Dal) non può essere successiva alla data di fine (Al).");
            return;
        }

        List<Prenotazione> filtrate = prenotazioneService.filtraPrenotazioni(aula, docente, tipologia, dal, al);
        aggiornaVista(filtrate);
    }

    /**
     * @brief Azzera tutti i filtri di ricerca ripristinando la visualizzazione completa delle prenotazioni (UC3.5).
     */
    @FXML
    private void onResetFiltri() {
        if (cmbFiltroAula != null) cmbFiltroAula.setValue(null);
        if (cmbFiltroDocente != null) cmbFiltroDocente.setValue(null);
        if (cmbFiltroTipologia != null) cmbFiltroTipologia.setValue(null);
        if (dpDal != null) dpDal.setValue(null);
        if (dpAl != null) dpAl.setValue(null);

        aggiornaVista(prenotazioneService.getTutte());
    }

    /**
     * @brief Carica e apre in modalità modale il dialog per la creazione o modifica di una prenotazione.
     * @param[in] daModificare Prenotazione esistente da modificare, oppure null per un nuovo inserimento.
     */
    private void apriDialogPrenotazione(Prenotazione daModificare) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(DIALOG_PRENOTAZIONE_PATH));
            Parent root = loader.load();

            PrenotazioneDialogController controller = loader.getController();
            controller.initDati(aulaService, docenteService, prenotazioneService, daModificare);

            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(daModificare == null ? "Nuova Prenotazione" : "Modifica Prenotazione");
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

            onApplicaFiltri();
        } catch (IOException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore apertura finestra", "Impossibile aprire il modulo prenotazione: " + e.getMessage());
        }
    }

    /**
     * @brief Restituisce la prenotazione attualmente selezionata nella tabella.
     * @return Prenotazione selezionata oppure null se nessuna riga è selezionata.
     */
    private Prenotazione getPrenotazioneSelezionata() {
        return (tablePrenotazioni != null) ? tablePrenotazioni.getSelectionModel().getSelectedItem() : null;
    }

    /**
     * @brief Aggiorna i record mostrati nella tabella delle prenotazioni.
     * @param[in] prenotazioni Lista di prenotazioni da visualizzare.
     */
    private void aggiornaVista(List<Prenotazione> prenotazioni) {
        listaPrenotazioni.setAll(prenotazioni);
        if (tablePrenotazioni != null) {
            tablePrenotazioni.setItems(listaPrenotazioni);
        }
    }

    /**
     * @brief Visualizza una finestra modale di notifica all'operatore (requisito IU3).
     * @param[in] tipo Tipologia di alert (INFO, WARNING, ERROR).
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Testo descrittivo da mostrare.
     */
    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}