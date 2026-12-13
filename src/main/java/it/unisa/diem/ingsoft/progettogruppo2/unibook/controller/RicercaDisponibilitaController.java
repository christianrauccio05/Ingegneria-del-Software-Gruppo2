/**
 * @file RicercaDisponibilitaController.java
 * @brief Controller JavaFX per la ricerca delle aule libere in base a fascia oraria e requisiti strutturali (requisiti BF04, UC3.1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * @brief Gestisce il modulo di ricerca rapida delle aule disponibili e l'avvio della prenotazione diretta dall'esito.
 * @author Andrea
 */
public class RicercaDisponibilitaController {

    private static final String DIALOG_PRENOTAZIONE_PATH =
            "/it/unisa/diem/ingsoft/progettogruppo2/unibook/view/PrenotazioneDialog.fxml";

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    @FXML
    private DatePicker dpDataInizio;

    @FXML
    private DatePicker dpDataFineSerie;

    @FXML
    private ComboBox<LocalTime> cmbOraInizio;

    @FXML
    private ComboBox<LocalTime> cmbOraFine;

    @FXML
    private TextField txtCapienzaMinima;

    @FXML
    private ComboBox<TipologiaAula> cmbTipologiaAula;

    @FXML
    private CheckBox chkSoloElettrificate;

    @FXML
    private ComboBox<Docente> cmbDocente;

    @FXML
    private TableView<Aula> tableAuleLibere;

    @FXML
    private TableColumn<Aula, String> colCodice;

    @FXML
    private TableColumn<Aula, String> colNome;

    @FXML
    private TableColumn<Aula, String> colEdificio;

    @FXML
    private TableColumn<Aula, Integer> colPiano;

    @FXML
    private TableColumn<Aula, Integer> colCapienza;

    @FXML
    private TableColumn<Aula, TipologiaAula> colTipologia;

    @FXML
    private TableColumn<Aula, String> colElettrificata;

    private final ObservableList<Aula> listaAuleLibere = FXCollections.observableArrayList();

    /**
     * @brief Inietta i servizi necessari alla ricerca delle aule disponibili e popola i filtri della vista (requisiti FI4.1–FI4.4, UC3.1).
     * @param[in] aulaService Servizio per accedere al catalogo completo delle aule.
     * @param[in] docenteService Servizio per popolare la selezione opzionale del docente nel filtro di disponibilità.
     * @param[in] prenotazioneService Servizio per filtrare le aule prive di conflitti nella fascia oraria indicata.
     * @pre `aulaService != null && docenteService != null && prenotazioneService != null`
     * @post I servizi sono inizializzati e la vista di ricerca è pronta all'uso con i filtri popolati.
     */
    public void initServices(AulaService aulaService, DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.aulaService = Objects.requireNonNull(aulaService, "aulaService non può essere null");
        this.docenteService = Objects.requireNonNull(docenteService, "docenteService non può essere null");
        this.prenotazioneService = Objects.requireNonNull(prenotazioneService, "prenotazioneService non può essere null");

        if (cmbDocente != null) {
            cmbDocente.getItems().setAll(docenteService.getTutti());
        }
        if (cmbTipologiaAula != null) {
            cmbTipologiaAula.getItems().setAll(TipologiaAula.values());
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

        inizializzaTabella();
    }

    /**
     * @brief Configura le colonne e il ridimensionamento della tabella delle aule libere.
     */
    private void inizializzaTabella() {
        if (colCodice != null) {
            colCodice.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCodice()));
        }
        if (colNome != null) {
            colNome.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNome()));
        }
        if (colEdificio != null) {
            colEdificio.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEdificio()));
        }
        if (colPiano != null) {
            colPiano.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getPiano()));
        }
        if (colCapienza != null) {
            colCapienza.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getCapienza()));
        }
        if (colTipologia != null) {
            colTipologia.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getTipologia()));
        }
        if (colElettrificata != null) {
            colElettrificata.setCellValueFactory(cellData ->
                    new SimpleStringProperty(cellData.getValue().isElettrificata() ? "Sì" : "No"));
        }
        if (tableAuleLibere != null) {
            tableAuleLibere.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        }
    }

    /**
     * @brief Esegue la ricerca delle aule libere in base a data, fascia oraria, capienza minima e tipologia selezionate (FI4.1).
     */
    @FXML
    private void onCercaAuleLibere() {
        try {
            LocalDate dataInizio = (dpDataInizio != null) ? dpDataInizio.getValue() : null;
            LocalDate dataFineSerie = (dpDataFineSerie != null && dpDataFineSerie.getValue() != null)
                    ? dpDataFineSerie.getValue() : dataInizio;
            LocalTime oraInizio = (cmbOraInizio != null) ? cmbOraInizio.getValue() : null;
            LocalTime oraFine = (cmbOraFine != null) ? cmbOraFine.getValue() : null;

            if (dataInizio == null || oraInizio == null || oraFine == null) {
                mostraAlert(Alert.AlertType.WARNING, "Parametri mancanti", "Seleziona data, ora di inizio e ora di fine.");
                return;
            }

            if (!oraFine.isAfter(oraInizio)) {
                mostraAlert(Alert.AlertType.ERROR, "Intervallo orario non valido", "L'ora di fine deve essere successiva all'ora di inizio.");
                return;
            }

            if (dataFineSerie != null && dataInizio.isAfter(dataFineSerie)) {
                mostraAlert(Alert.AlertType.ERROR, "Intervallo date non valido", "La data di inizio (Dal) non può essere successiva alla data di fine (Al).");
                return;
            }

            int capienzaMinima = 0;
            if (txtCapienzaMinima != null && !txtCapienzaMinima.getText().trim().isEmpty()) {
                capienzaMinima = Integer.parseInt(txtCapienzaMinima.getText().trim());
                if (capienzaMinima < 0) {
                    mostraAlert(Alert.AlertType.ERROR, "Capienza non valida", "La capienza minima non può essere negativa.");
                    return;
                }
            }

            TipologiaAula tipologia = (cmbTipologiaAula != null) ? cmbTipologiaAula.getValue() : null;
            boolean soloElettrificate = (chkSoloElettrificate != null) && chkSoloElettrificate.isSelected();
            Docente docente = (cmbDocente != null) ? cmbDocente.getValue() : null;

            List<Aula> auleLibere = prenotazioneService.trovaAuleLibere(
                    aulaService.getTutte(),
                    dataInizio,
                    dataFineSerie,
                    oraInizio,
                    oraFine,
                    capienzaMinima,
                    tipologia,
                    soloElettrificate,
                    docente
            );

            listaAuleLibere.setAll(auleLibere);
            if (tableAuleLibere != null) {
                tableAuleLibere.setItems(listaAuleLibere);
            }

            if (auleLibere.isEmpty()) {
                mostraAlert(Alert.AlertType.INFORMATION, "Nessun risultato",
                        "Nessuna aula disponibile soddisfa i criteri e la fascia oraria selezionati.");
            }
        } catch (NumberFormatException e) {
            mostraAlert(Alert.AlertType.ERROR, "Formato non valido", "La capienza minima deve essere un valore numerico intero.");
        } catch (Exception e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore durante la ricerca", e.getMessage());
        }
    }

    /**
     * @brief Apre il dialogo di prenotazione precompilato con l'aula disponibile selezionata e i parametri di ricerca (FI4.4).
     */
    @FXML
    private void onPrenotaAulaSelezionata() {
        Aula selezionata = (tableAuleLibere != null) ? tableAuleLibere.getSelectionModel().getSelectedItem() : null;
        if (selezionata == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona un'aula libera dall'elenco prima di procedere.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(DIALOG_PRENOTAZIONE_PATH));
            Parent root = loader.load();

            PrenotazioneDialogController controller = loader.getController();

            LocalDate dataInizio = (dpDataInizio != null) ? dpDataInizio.getValue() : null;
            LocalDate dataFineSerie = (dpDataFineSerie != null) ? dpDataFineSerie.getValue() : null;
            LocalTime oraInizio = (cmbOraInizio != null) ? cmbOraInizio.getValue() : null;
            LocalTime oraFine = (cmbOraFine != null) ? cmbOraFine.getValue() : null;
            Docente docente = (cmbDocente != null) ? cmbDocente.getValue() : null;

            controller.initPrecompilato(
                    aulaService,
                    docenteService,
                    prenotazioneService,
                    selezionata,
                    docente,
                    dataInizio,
                    dataFineSerie,
                    oraInizio,
                    oraFine
            );

            Stage dialog = new Stage();
            if (tableAuleLibere != null && tableAuleLibere.getScene() != null) {
                Window owner = tableAuleLibere.getScene().getWindow();
                dialog.initOwner(owner);
                if (owner instanceof Stage) {
                    dialog.getIcons().addAll(((Stage) owner).getIcons());
                }
            }
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Prenota Aula " + selezionata.getCodice());
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

            onCercaAuleLibere();
        } catch (IOException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore apertura finestra", "Impossibile aprire il modulo prenotazione: " + e.getMessage());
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
        if (tableAuleLibere != null && tableAuleLibere.getScene() != null) {
            alert.initOwner(tableAuleLibere.getScene().getWindow());
        }
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}