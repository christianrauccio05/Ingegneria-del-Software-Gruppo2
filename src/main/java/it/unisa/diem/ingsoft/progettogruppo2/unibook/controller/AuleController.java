/**
 * @file AuleController.java
 * @brief Controller per la gestione dell'anagrafica delle aule didattiche (requisiti BF01, FI1.1 - FI1.7).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;

/**
 * @brief Gestisce la vista anagrafica aule, consentendo inserimento, modifica, eliminazione e filtraggio (UC1).
 * @author Andrea
 */
public class AuleController {

    private AulaService aulaService;
    private PrenotazioneService prenotazioneService;

    @FXML
    private TableView<Aula> tableAule;
    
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

    @FXML
    private TextField txtFiltroTesto;

    @FXML
    private ComboBox<TipologiaAula> cmbFiltroTipologia;

    @FXML
    private TextField txtFiltroCapienza;

    @FXML
    private CheckBox chkSoloElettrificate;

    @FXML
    private TextField txtCodice;

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtEdificio;

    @FXML
    private TextField txtPiano;

    @FXML
    private TextField txtCapienza;

    @FXML
    private ComboBox<TipologiaAula> cmbTipologia;

    @FXML
    private CheckBox chkElettrificata;

    private final ObservableList<Aula> listaAule = FXCollections.observableArrayList();

    /**
     * @brief Inietta i servizi necessari e popola la tabella iniziale delle aule (UC1.4).
     * @param[in] aulaService Servizio per la gestione dell'anagrafica aule.
     * @param[in] prenotazioneService Servizio per verificare la presenza di prenotazioni future.
     * @pre `aulaService != null && prenotazioneService != null`
     * @post I riferimenti ai servizi sono inizializzati e l'elenco completo delle aule è caricato nella vista.
     */
    public void initServices(AulaService aulaService, PrenotazioneService prenotazioneService) {
        this.aulaService = Objects.requireNonNull(aulaService, "aulaService non può essere null");
        this.prenotazioneService = Objects.requireNonNull(prenotazioneService, "prenotazioneService non può essere null");

        if (cmbTipologia != null) {
            cmbTipologia.getItems().setAll(TipologiaAula.values());
        }
        if (cmbFiltroTipologia != null) {
            cmbFiltroTipologia.getItems().setAll(TipologiaAula.values());
        }

        inizializzaTabella();
        aggiornaTabella(aulaService.getTutte());
    }

    /**
     * @brief Configura le colonne della tabella aule, il ridimensionamento e il listener di selezione riga.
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

        if (tableAule != null) {
            tableAule.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            tableAule.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, selezionata) -> {
                if (selezionata != null) {
                    if (txtCodice != null) txtCodice.setText(selezionata.getCodice());
                    if (txtNome != null) txtNome.setText(selezionata.getNome());
                    if (txtEdificio != null) txtEdificio.setText(selezionata.getEdificio());
                    if (txtPiano != null) txtPiano.setText(String.valueOf(selezionata.getPiano()));
                    if (txtCapienza != null) txtCapienza.setText(String.valueOf(selezionata.getCapienza()));
                    if (cmbTipologia != null) cmbTipologia.setValue(selezionata.getTipologia());
                    if (chkElettrificata != null) chkElettrificata.setSelected(selezionata.isElettrificata());
                }
            });
        }
    }

    /**
     * @brief Gestisce l'inserimento di una nuova aula nell'archivio e il salvataggio persistente (UC1.1, UC4.1).
     */
    @FXML
    private void onAggiungiAula() {
        try {
            String codice = txtCodice.getText().trim();
            String nome = txtNome.getText().trim();
            String edificio = txtEdificio.getText().trim();
            int piano = Integer.parseInt(txtPiano.getText().trim());
            int capienza = Integer.parseInt(txtCapienza.getText().trim());
            TipologiaAula tipologia = cmbTipologia.getValue();
            boolean elettrificata = chkElettrificata.isSelected();

            Aula nuovaAula = new Aula(codice, nome, edificio, piano, capienza, tipologia, elettrificata);
            aulaService.aggiungi(nuovaAula);
            aulaService.salva();

            pulisciCampiForm();
            aggiornaTabella(aulaService.getTutte());
            mostraAlert(Alert.AlertType.INFORMATION, "Operazione completata", "Aula inserita con successo.");
        } catch (NumberFormatException e) {
            mostraAlert(Alert.AlertType.ERROR, "Formato non valido", "Piano e capienza devono essere valori numerici interi.");
        } catch (Exception e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore inserimento aula", e.getMessage());
        }
    }

    /**
     * @brief Gestisce l'aggiornamento dei dati dell'aula selezionata mantenendo invariato il codice univoco (UC1.2, UC4.1).
     */
    @FXML
    private void onModificaAula() {
        Aula selezionata = (tableAule != null) ? tableAule.getSelectionModel().getSelectedItem() : null;
        if (selezionata == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona un'aula dall'elenco per modificarla.");
            return;
        }

        try {
            String nome = txtNome.getText().trim();
            String edificio = txtEdificio.getText().trim();
            int piano = Integer.parseInt(txtPiano.getText().trim());
            int capienza = Integer.parseInt(txtCapienza.getText().trim());
            TipologiaAula tipologia = cmbTipologia.getValue();
            boolean elettrificata = chkElettrificata.isSelected();

            Aula aulaModificata = new Aula(selezionata.getCodice(), nome, edificio, piano, capienza, tipologia, elettrificata);
            aulaService.modifica(aulaModificata);
            aulaService.salva();

            aggiornaTabella(aulaService.getTutte());
            mostraAlert(Alert.AlertType.INFORMATION, "Operazione completata", "Dati dell'aula aggiornati con successo.");
        } catch (NumberFormatException e) {
            mostraAlert(Alert.AlertType.ERROR, "Formato non valido", "Piano e capienza devono essere valori numerici interi.");
        } catch (Exception e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore modifica aula", e.getMessage());
        }
    }

    /**
     * @brief Rimuove l'aula selezionata previa conferma e verifica dell'assenza di prenotazioni future (UC1.3, UC4.1).
     */
    @FXML
    private void onEliminaAula() {
        Aula selezionata = (tableAule != null) ? tableAule.getSelectionModel().getSelectedItem() : null;
        if (selezionata == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona un'aula dall'elenco da eliminare.");
            return;
        }

        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION,
                "Confermi l'eliminazione definitiva dell'aula " + selezionata.getCodice() + "?",
                ButtonType.YES, ButtonType.NO);
        conferma.setTitle("Conferma eliminazione");
        conferma.setHeaderText(null);

        if (conferma.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            boolean haPrenotazioniFuture = prenotazioneService.haPrenotazioniFuturePerAula(
                    selezionata.getCodice(), LocalDateTime.now());
            aulaService.elimina(selezionata.getCodice(), haPrenotazioniFuture);
            aulaService.salva();

            aggiornaTabella(aulaService.getTutte());
            mostraAlert(Alert.AlertType.INFORMATION, "Operazione completata", "Aula eliminata con successo.");
        } catch (Exception e) {
            mostraAlert(Alert.AlertType.ERROR, "Eliminazione non consentita", e.getMessage());
        }
    }

    /**
     * @brief Filtra dinamicamente l'elenco delle aule per testo, tipologia, capienza minima ed elettrificazione (UC1.5).
     */
    @FXML
    private void onFiltraAule() {
        String filtroTesto = (txtFiltroTesto != null) ? txtFiltroTesto.getText().trim() : null;
        TipologiaAula tipologia = (cmbFiltroTipologia != null) ? cmbFiltroTipologia.getValue() : null;
        boolean soloElettrificate = (chkSoloElettrificate != null) && chkSoloElettrificate.isSelected();

        Integer capienzaMinima = null;
        if (txtFiltroCapienza != null && !txtFiltroCapienza.getText().trim().isEmpty()) {
            try {
                capienzaMinima = Integer.parseInt(txtFiltroCapienza.getText().trim());
            } catch (NumberFormatException e) {
                mostraAlert(Alert.AlertType.ERROR, "Filtro non valido", "La capienza minima deve essere un numero intero.");
                return;
            }
        }

        List<Aula> auleFiltrate = aulaService.cerca(filtroTesto, tipologia, capienzaMinima, soloElettrificate);
        aggiornaTabella(auleFiltrate);
    }

    /**
     * @brief Aggiorna i dati visualizzati nella tabella delle aule.
     * @param[in] aule Lista delle aule da mostrare.
     */
    private void aggiornaTabella(List<Aula> aule) {
        listaAule.setAll(aule);
        if (tableAule != null) {
            tableAule.setItems(listaAule);
        }
    }

    /**
     * @brief Ripristina i campi del modulo di inserimento/modifica.
     */
    private void pulisciCampiForm() {
        if (txtCodice != null) txtCodice.clear();
        if (txtNome != null) txtNome.clear();
        if (txtEdificio != null) txtEdificio.clear();
        if (txtPiano != null) txtPiano.clear();
        if (txtCapienza != null) txtCapienza.clear();
        if (cmbTipologia != null) cmbTipologia.setValue(null);
        if (chkElettrificata != null) chkElettrificata.setSelected(false);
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