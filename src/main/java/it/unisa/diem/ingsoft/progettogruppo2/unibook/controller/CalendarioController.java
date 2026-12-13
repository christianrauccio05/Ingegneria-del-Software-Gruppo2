/**
 * @file CalendarioController.java
 * @brief Controller JavaFX per la visualizzazione tabellare del calendario (giornaliero/settimanale) e la gestione delle prenotazioni (requisiti BF03, UC3, IU1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAttivita;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.util.CostantiUniBook;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * @brief Gestisce la griglia oraria del dipartimento (vista giornaliera e settimanale), i filtri e le operazioni CRUD sulle prenotazioni.
 * @author Andrea
 */
public class CalendarioController {

    private static final String DIALOG_PRENOTAZIONE_PATH =
            "/it/unisa/diem/ingsoft/progettogruppo2/unibook/view/PrenotazioneDialog.fxml";

    private static final int NUMERO_FASCE_ORARIE = (int) (Duration.between(
            CostantiUniBook.ORA_APERTURA, CostantiUniBook.ORA_CHIUSURA).toMinutes()
            / CostantiUniBook.DURATA_SLOT_MINUTI);

    private static final DateTimeFormatter FORMATO_DATA_UI = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern(CostantiUniBook.FORMATO_ORA);

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    private Prenotazione prenotazioneSelezionata;
    private boolean aggiornamentoFiltriInCorso;

    @FXML
    private RadioButton rbGiornaliera;

    @FXML
    private RadioButton rbSettimanale;

    @FXML
    private DatePicker dpData;

    @FXML
    private Label lblPeriodoCorrente;

    @FXML
    private ComboBox<String> cmbFiltroEdificio;

    @FXML
    private ComboBox<Integer> cmbFiltroPiano;

    @FXML
    private ComboBox<Aula> cmbFiltroAula;

    @FXML
    private ComboBox<Docente> cmbFiltroDocente;

    @FXML
    private ComboBox<TipologiaAttivita> cmbFiltroTipologia;

    @FXML
    private GridPane gridCalendario;

    @FXML
    private Label lblSelezioneCorrente;

    /**
     * @brief Inietta i servizi necessari al controller del calendario, popola i filtri e costruisce la griglia iniziale (IU1).
     * @param[in] aulaService Servizio per il recupero delle aule nei filtri e nelle colonne della griglia.
     * @param[in] docenteService Servizio per il recupero dei docenti nei filtri e nei dialoghi.
     * @param[in] prenotazioneService Servizio per la gestione e il filtraggio delle prenotazioni.
     * @pre `aulaService != null && docenteService != null && prenotazioneService != null`
     * @post I servizi sono inizializzati e la vista giornaliera della data corrente è visualizzata nella griglia.
     */
    public void initServices(AulaService aulaService, DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.aulaService = Objects.requireNonNull(aulaService, "aulaService non può essere null");
        this.docenteService = Objects.requireNonNull(docenteService, "docenteService non può essere null");
        this.prenotazioneService = Objects.requireNonNull(prenotazioneService, "prenotazioneService non può essere null");

        aggiornamentoFiltriInCorso = true;
        try {
            if (dpData != null && dpData.getValue() == null) {
                dpData.setValue(LocalDate.now());
            }
            popolaComboFiltri();
        } finally {
            aggiornamentoFiltriInCorso = false;
        }

        aggiornaGriglia();
    }

    /**
     * @brief Alterna tra vista giornaliera (UC3.9) e vista settimanale (UC3.10), adeguando i filtri strutturali.
     */
    @FXML
    private void onCambioModalitaVista() {
        if (aggiornamentoFiltriInCorso) {
            return;
        }

        boolean settimanale = isVistaSettimanale();
        if (cmbFiltroEdificio != null) {
            cmbFiltroEdificio.setDisable(settimanale);
        }
        if (cmbFiltroPiano != null) {
            cmbFiltroPiano.setDisable(settimanale);
        }

        if (settimanale && cmbFiltroAula != null && cmbFiltroAula.getValue() == null) {
            List<Aula> tutteAule = aulaService.getTutte();
            if (!tutteAule.isEmpty()) {
                aggiornamentoFiltriInCorso = true;
                try {
                    cmbFiltroAula.setValue(tutteAule.get(0));
                } finally {
                    aggiornamentoFiltriInCorso = false;
                }
            }
        }

        aggiornaGriglia();
    }

    /**
     * @brief Sposta la data di riferimento indietro di 1 giorno (vista giornaliera) o 1 settimana (vista settimanale).
     */
    @FXML
    private void onPeriodoPrecedente() {
        LocalDate corrente = getDataSelezionata();
        LocalDate nuova = isVistaSettimanale() ? corrente.minusWeeks(1) : corrente.minusDays(1);
        impostaDataSenzaEvento(nuova);
        aggiornaGriglia();
    }

    /**
     * @brief Sposta la data di riferimento avanti di 1 giorno (vista giornaliera) o 1 settimana (vista settimanale).
     */
    @FXML
    private void onPeriodoSuccessivo() {
        LocalDate corrente = getDataSelezionata();
        LocalDate nuova = isVistaSettimanale() ? corrente.plusWeeks(1) : corrente.plusDays(1);
        impostaDataSenzaEvento(nuova);
        aggiornaGriglia();
    }

    /**
     * @brief Riporta la data di riferimento al giorno odierno.
     */
    @FXML
    private void onOggi() {
        impostaDataSenzaEvento(LocalDate.now());
        aggiornaGriglia();
    }

    /**
     * @brief Aggiorna dinamicamente la griglia oraria in risposta alla modifica di filtri o data (UC3.5).
     */
    @FXML
    private void onApplicaFiltri() {
        if (aggiornamentoFiltriInCorso) {
            return;
        }
        aggiornaGriglia();
    }

    /**
     * @brief Ripristina tutti i filtri al valore predefinito e torna alla vista giornaliera odierna (UC3.5).
     */
    @FXML
    private void onResetFiltri() {
        aggiornamentoFiltriInCorso = true;
        try {
            if (rbGiornaliera != null) rbGiornaliera.setSelected(true);
            if (cmbFiltroEdificio != null) {
                cmbFiltroEdificio.setDisable(false);
                cmbFiltroEdificio.setValue(null);
            }
            if (cmbFiltroPiano != null) {
                cmbFiltroPiano.setDisable(false);
                cmbFiltroPiano.setValue(null);
            }
            if (cmbFiltroAula != null) cmbFiltroAula.setValue(null);
            if (cmbFiltroDocente != null) cmbFiltroDocente.setValue(null);
            if (cmbFiltroTipologia != null) cmbFiltroTipologia.setValue(null);
            if (dpData != null) dpData.setValue(LocalDate.now());
        } finally {
            aggiornamentoFiltriInCorso = false;
        }

        aggiornaGriglia();
    }

    /**
     * @brief Apre la finestra di dialogo per l'inserimento di una nuova prenotazione singola (UC3.2) o ricorrente (UC3.3).
     */
    @FXML
    private void onNuovaPrenotazione() {
        apriDialogPrenotazione(null);
    }

    /**
     * @brief Apre la finestra di dialogo precompilata per modificare la prenotazione selezionata nella griglia (UC3.6).
     */
    @FXML
    private void onModificaPrenotazione() {
        if (prenotazioneSelezionata == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona prima una prenotazione cliccando sulla relativa cella nel calendario.");
            return;
        }
        apriDialogPrenotazione(prenotazioneSelezionata);
    }

    /**
     * @brief Gestisce la cancellazione della prenotazione selezionata (singola occorrenza o intera serie ricorrente) (UC3.7 / UC3.8).
     */
    @FXML
    private void onEliminaPrenotazione() {
        if (prenotazioneSelezionata == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona prima una prenotazione cliccando sulla relativa cella nel calendario.");
            return;
        }

        try {
            if (prenotazioneSelezionata.isRicorrente()) {
                ButtonType btnSingola = new ButtonType("Solo questa occorrenza");
                ButtonType btnSerie = new ButtonType("Tutta la serie futura");
                ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

                Alert scelta = new Alert(Alert.AlertType.CONFIRMATION,
                        "La prenotazione selezionata appartiene a una serie ricorrente. Come vuoi procedere?",
                        btnSingola, btnSerie, btnAnnulla);
                if (gridCalendario != null && gridCalendario.getScene() != null) {
                    scelta.initOwner(gridCalendario.getScene().getWindow());
                }
                scelta.setTitle("Eliminazione prenotazione ricorrente");
                scelta.setHeaderText(null);

                Optional<ButtonType> risultato = scelta.showAndWait();
                if (risultato.isPresent() && risultato.get() == btnSingola) {
                    prenotazioneService.eliminaSingola(prenotazioneSelezionata.getId());
                } else if (risultato.isPresent() && risultato.get() == btnSerie) {
                    prenotazioneService.eliminaSerie(prenotazioneSelezionata.getIdSerieRicorrente());
                } else {
                    return;
                }
            } else {
                Alert conferma = new Alert(Alert.AlertType.CONFIRMATION,
                        "Confermi l'eliminazione definitiva della prenotazione selezionata?",
                        ButtonType.YES, ButtonType.NO);
                if (gridCalendario != null && gridCalendario.getScene() != null) {
                    conferma.initOwner(gridCalendario.getScene().getWindow());
                }
                conferma.setTitle("Conferma eliminazione");
                conferma.setHeaderText(null);

                if (conferma.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
                    return;
                }
                prenotazioneService.eliminaSingola(prenotazioneSelezionata.getId());
            }

            prenotazioneService.salva();
            aggiornaGriglia();
            mostraAlert(Alert.AlertType.INFORMATION, "Operazione completata", "Prenotazione eliminata con successo.");
        } catch (Exception e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore eliminazione", e.getMessage());
        }
    }

    /**
     * @brief Ricostruisce completamente la griglia oraria per la modalità selezionata (UC3.9 / UC3.10).
     */
    private void aggiornaGriglia() {
        if (gridCalendario == null) {
            return;
        }

        prenotazioneSelezionata = null;
        aggiornaEtichettaSelezione();

        gridCalendario.getChildren().clear();
        gridCalendario.getColumnConstraints().clear();

        if (isVistaSettimanale()) {
            costruisciGrigliaSettimanale();
        } else {
            costruisciGrigliaGiornaliera();
        }
    }

    /**
     * @brief Costruisce la griglia giornaliera con le aule filtrate sulle colonne e le fasce orarie sulle righe (UC3.9).
     */
    private void costruisciGrigliaGiornaliera() {
        LocalDate data = getDataSelezionata();
        if (lblPeriodoCorrente != null) {
            String giornoSettimana = data.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ITALIAN);
            String giornoCapitalizzato = giornoSettimana.substring(0, 1).toUpperCase(Locale.ITALIAN) + giornoSettimana.substring(1);
            lblPeriodoCorrente.setText(giornoCapitalizzato + " " + data.format(FORMATO_DATA_UI));
        }

        List<Aula> auleVisibili = getAuleFiltrateGiornaliera();
        if (auleVisibili.isEmpty()) {
            mostraMessaggioGrigliaVuota("Nessuna aula registrata o corrispondente ai filtri strutturali selezionati.");
            return;
        }

        Docente docenteFiltro = (cmbFiltroDocente != null) ? cmbFiltroDocente.getValue() : null;
        TipologiaAttivita tipologiaFiltro = (cmbFiltroTipologia != null) ? cmbFiltroTipologia.getValue() : null;
        List<Prenotazione> prenotazioniGiorno = prenotazioneService.filtraPrenotazioni(
                null, docenteFiltro, tipologiaFiltro, data, data
        );

        impostaVincoliColonne(auleVisibili.size());
        gridCalendario.add(creaCellaIntestazione("Fascia Oraria", null), 0, 0);

        for (int col = 0; col < auleVisibili.size(); col++) {
            Aula aula = auleVisibili.get(col);
            String titolo = aula.getCodice() + " - " + aula.getNome();
            String sottotitolo = "Ed. " + aula.getEdificio() + " | Piano " + aula.getPiano() + " (" + aula.getCapienza() + " posti)";
            gridCalendario.add(creaCellaIntestazione(titolo, sottotitolo), col + 1, 0);
        }

        for (int riga = 0; riga < NUMERO_FASCE_ORARIE; riga++) {
            LocalTime slotInizio = CostantiUniBook.ORA_APERTURA.plusMinutes((long) riga * CostantiUniBook.DURATA_SLOT_MINUTI);
            LocalTime slotFine = slotInizio.plusMinutes(CostantiUniBook.DURATA_SLOT_MINUTI);

            gridCalendario.add(creaCellaFasciaOraria(slotInizio, slotFine), 0, riga + 1);

            for (int col = 0; col < auleVisibili.size(); col++) {
                Aula aula = auleVisibili.get(col);
                Prenotazione occupante = trovaPrenotazionePerAulaESlot(prenotazioniGiorno, aula, slotInizio, slotFine);
                aggiungiCellaAllaGriglia(aula, data, col + 1, riga + 1, slotInizio, slotFine, occupante);
            }
        }
    }

    /**
     * @brief Costruisce la griglia settimanale (Lunedì–Venerdì) vincolata a una singola aula selezionata (UC3.10).
     */
    private void costruisciGrigliaSettimanale() {
        LocalDate dataRiferimento = getDataSelezionata();
        LocalDate lunedi = dataRiferimento.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate venerdi = lunedi.plusDays(4);

        if (lblPeriodoCorrente != null) {
            lblPeriodoCorrente.setText("Settimana " + lunedi.format(FORMATO_DATA_UI) + " – " + venerdi.format(FORMATO_DATA_UI));
        }

        Aula aulaSelezionata = (cmbFiltroAula != null) ? cmbFiltroAula.getValue() : null;
        if (aulaSelezionata == null) {
            mostraMessaggioGrigliaVuota("Seleziona una singola aula dal menu a tendina 'Aula' per visualizzare il planning settimanale (Lunedì–Venerdì).");
            return;
        }

        Docente docenteFiltro = (cmbFiltroDocente != null) ? cmbFiltroDocente.getValue() : null;
        TipologiaAttivita tipologiaFiltro = (cmbFiltroTipologia != null) ? cmbFiltroTipologia.getValue() : null;
        List<Prenotazione> prenotazioniSettimana = prenotazioneService.filtraPrenotazioni(
                aulaSelezionata, docenteFiltro, tipologiaFiltro, lunedi, venerdi
        );

        impostaVincoliColonne(5);
        gridCalendario.add(creaCellaIntestazione("Fascia Oraria", aulaSelezionata.getCodice()), 0, 0);

        for (int giornoIdx = 0; giornoIdx < 5; giornoIdx++) {
            LocalDate giorno = lunedi.plusDays(giornoIdx);
            String nomeGiorno = giorno.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ITALIAN);
            String titolo = nomeGiorno.substring(0, 1).toUpperCase(Locale.ITALIAN) + nomeGiorno.substring(1);
            String sottotitolo = giorno.format(FORMATO_DATA_UI);
            gridCalendario.add(creaCellaIntestazione(titolo, sottotitolo), giornoIdx + 1, 0);
        }

        for (int riga = 0; riga < NUMERO_FASCE_ORARIE; riga++) {
            LocalTime slotInizio = CostantiUniBook.ORA_APERTURA.plusMinutes((long) riga * CostantiUniBook.DURATA_SLOT_MINUTI);
            LocalTime slotFine = slotInizio.plusMinutes(CostantiUniBook.DURATA_SLOT_MINUTI);

            gridCalendario.add(creaCellaFasciaOraria(slotInizio, slotFine), 0, riga + 1);

            for (int giornoIdx = 0; giornoIdx < 5; giornoIdx++) {
                LocalDate giorno = lunedi.plusDays(giornoIdx);
                Prenotazione occupante = trovaPrenotazionePerGiornoESlot(prenotazioniSettimana, giorno, slotInizio, slotFine);
                aggiungiCellaAllaGriglia(aulaSelezionata, giorno, giornoIdx + 1, riga + 1, slotInizio, slotFine, occupante);
            }
        }
    }

    /**
     * @brief Inserisce una cella libera oppure un blocco unico multi-slot (tramite rowSpan) per le prenotazioni che coprono più fasce orarie.
     */
    private void aggiungiCellaAllaGriglia(Aula aula, LocalDate data, int colIndex, int rowIndex,
                                          LocalTime slotInizio, LocalTime slotFine, Prenotazione p) {
        if (p == null) {
            VBox cellaVuota = creaCellaSlot(aula, data, slotInizio, slotFine, null, false);
            gridCalendario.add(cellaVuota, colIndex, rowIndex, 1, 1);
            return;
        }

        boolean isBloccoPostEsame = p.getTipologiaAttivita() == TipologiaAttivita.ESAME
                && !slotInizio.isBefore(p.getOraFine());

        if (isBloccoPostEsame) {
            if (!slotInizio.equals(p.getOraFine())) {
                return;
            }
            LocalTime fineBloccoVisibile = p.getOraFineEffettiva().isAfter(CostantiUniBook.ORA_CHIUSURA)
                    ? CostantiUniBook.ORA_CHIUSURA
                    : p.getOraFineEffettiva();
            int rowSpanBlocco = (int) Math.max(1, Duration.between(p.getOraFine(), fineBloccoVisibile).toMinutes()
                    / CostantiUniBook.DURATA_SLOT_MINUTI);

            VBox cellaBlocco = creaCellaSlot(aula, data, slotInizio, slotFine, p, true);
            gridCalendario.add(cellaBlocco, colIndex, rowIndex, 1, rowSpanBlocco);
            return;
        }

        LocalTime inizioVisibile = p.getOraInizio().isBefore(CostantiUniBook.ORA_APERTURA)
                ? CostantiUniBook.ORA_APERTURA
                : p.getOraInizio();
        if (!slotInizio.equals(inizioVisibile)) {
            return;
        }

        LocalTime fineVisibile = p.getOraFine().isAfter(CostantiUniBook.ORA_CHIUSURA)
                ? CostantiUniBook.ORA_CHIUSURA
                : p.getOraFine();
        int rowSpan = (int) Math.max(1, Duration.between(inizioVisibile, fineVisibile).toMinutes()
                / CostantiUniBook.DURATA_SLOT_MINUTI);

        VBox cellaUnica = creaCellaSlot(aula, data, slotInizio, slotFine, p, false);
        gridCalendario.add(cellaUnica, colIndex, rowIndex, 1, rowSpan);
    }

    /**
     * @brief Crea il nodo grafico per una cella oraria (libera, occupata a blocco unico o blocco post-esame) gestendo selezione e doppio clic.
     */
    private VBox creaCellaSlot(Aula aula, LocalDate data, LocalTime slotInizio, LocalTime slotFine,
                               Prenotazione p, boolean isBloccoPostEsame) {
        VBox cella = new VBox(2.0);
        cella.setMinHeight(50.0);
        cella.setMaxHeight(Double.MAX_VALUE);
        cella.setMinWidth(155.0);
        cella.setPadding(new Insets(6.0, 8.0, 6.0, 8.0));
        cella.setAlignment(Pos.CENTER_LEFT);
        GridPane.setFillHeight(cella, true);

        if (p == null) {
            cella.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand;");
            cella.setOnMouseClicked(event -> {
                prenotazioneSelezionata = null;
                aggiornaEtichettaSelezione();
                aggiornaEvidenziazioneSelezione();
                if (event.getClickCount() == 2) {
                    apriDialogPrenotazionePrecompilata(aula, data, slotInizio, slotFine);
                }
            });
            return cella;
        }

        String stileBase = getStileCellaOccupata(p.getTipologiaAttivita(), isBloccoPostEsame);
        cella.setUserData(new CellaInfo(p, stileBase));
        cella.setStyle(stileBase);

        Label lblTitolo = new Label();
        lblTitolo.setWrapText(true);
        lblTitolo.setMaxWidth(Double.MAX_VALUE);

        Label lblDettaglio = new Label();
        lblDettaglio.setWrapText(true);
        lblDettaglio.setMaxWidth(Double.MAX_VALUE);

        String nomeDocente = (p.getDocente() != null)
                ? "Prof. " + p.getDocente().getCognome()
                : p.getEmailDocente();

        if (isBloccoPostEsame) {
            lblTitolo.setText("[BLOCCO POST-ESAME]");
            lblTitolo.setStyle("-fx-text-fill: #92400e; -fx-font-size: 11px; -fx-font-weight: bold;");
            lblDettaglio.setText("Tolleranza " + CostantiUniBook.MINUTI_BLOCCO_POST_ESAME + " min (" + p.getNomeAttivita() + ")");
            lblDettaglio.setStyle("-fx-text-fill: #92400e; -fx-font-size: 10.5px;");
        } else {
            String coloreTesto = getColoreTestoTipologia(p.getTipologiaAttivita());
            lblTitolo.setText("[" + p.getTipologiaAttivita().name() + "] " + p.getNomeAttivita());
            lblTitolo.setStyle("-fx-text-fill: " + coloreTesto + "; -fx-font-size: 11px; -fx-font-weight: bold;");
            lblDettaglio.setText(nomeDocente + " (" + p.getOraInizio().format(FORMATO_ORA) + "–" + p.getOraFine().format(FORMATO_ORA) + ")");
            lblDettaglio.setStyle("-fx-text-fill: " + coloreTesto + "; -fx-font-size: 10.5px;");
        }

        cella.getChildren().addAll(lblTitolo, lblDettaglio);

        Tooltip tooltip = new Tooltip(
                p.getTipologiaAttivita().name() + ": " + p.getNomeAttivita()
                + "\nDocente: " + nomeDocente
                + "\nAula: " + p.getCodiceAula()
                + "\nOrario: " + p.getOraInizio().format(FORMATO_ORA) + " - " + p.getOraFine().format(FORMATO_ORA)
                + (p.isRicorrente() ? "\nSerie ricorrente settimanale" : "\nPrenotazione singola")
        );
        Tooltip.install(cella, tooltip);

        cella.setOnMouseClicked(event -> {
            prenotazioneSelezionata = p;
            aggiornaEtichettaSelezione();
            aggiornaEvidenziazioneSelezione();
            if (event.getClickCount() == 2) {
                apriDialogPrenotazione(p);
            }
        });

        return cella;
    }

    /**
     * @brief Restituisce lo stile CSS inline per una cella occupata in base alla tipologia di attività (IU1, FI4.7).
     */
    private String getStileCellaOccupata(TipologiaAttivita tipologia, boolean bloccoPostEsame) {
        if (bloccoPostEsame) {
            return "-fx-background-color: #fef3c7; -fx-border-color: #d97706; -fx-border-width: 1 1 1 4; -fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand;";
        }
        switch (tipologia) {
            case LEZIONE:
                return "-fx-background-color: #dbeafe; -fx-border-color: #1d4ed8; -fx-border-width: 1 1 1 4; -fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand;";
            case ESAME:
                return "-fx-background-color: #fee2e2; -fx-border-color: #b91c1c; -fx-border-width: 1 1 1 4; -fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand;";
            case SEMINARIO:
                return "-fx-background-color: #d1fae5; -fx-border-color: #047857; -fx-border-width: 1 1 1 4; -fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand;";
            default:
                return "-fx-background-color: #ede9fe; -fx-border-color: #6d28d9; -fx-border-width: 1 1 1 4; -fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand;";
        }
    }

    /**
     * @brief Restituisce il codice colore esadecimale del testo associato a ciascuna tipologia di attività.
     */
    private String getColoreTestoTipologia(TipologiaAttivita tipologia) {
        switch (tipologia) {
            case LEZIONE:
                return "#1e3a8a";
            case ESAME:
                return "#7f1d1d";
            case SEMINARIO:
                return "#064e3b";
            default:
                return "#4c1d95";
        }
    }

    /**
     * @brief Evidenzia visivamente tutte le celle appartenenti alla prenotazione attualmente selezionata.
     */
    private void aggiornaEvidenziazioneSelezione() {
        if (gridCalendario == null) {
            return;
        }
        gridCalendario.getChildren().forEach(node -> {
            if (node.getUserData() instanceof CellaInfo) {
                CellaInfo info = (CellaInfo) node.getUserData();
                if (prenotazioneSelezionata != null && info.prenotazione.equals(prenotazioneSelezionata)) {
                    node.setStyle(info.stileBase + " -fx-border-color: #0f172a; -fx-border-width: 2;");
                } else {
                    node.setStyle(info.stileBase);
                }
            }
        });
    }

    /**
     * @brief Aggiorna il testo informativo nella barra inferiore in base alla prenotazione selezionata.
     */
    private void aggiornaEtichettaSelezione() {
        if (lblSelezioneCorrente == null) {
            return;
        }
        if (prenotazioneSelezionata == null) {
            lblSelezioneCorrente.setText("Clicca su una cella occupata per selezionarla (doppio clic su cella libera per prenotare)");
        } else {
            lblSelezioneCorrente.setText("Selezionata: " + prenotazioneSelezionata.getNomeAttivita()
                    + " — Aula " + prenotazioneSelezionata.getCodiceAula()
                    + " (" + prenotazioneSelezionata.getData().format(FORMATO_DATA_UI)
                    + " " + prenotazioneSelezionata.getOraInizio().format(FORMATO_ORA)
                    + "–" + prenotazioneSelezionata.getOraFine().format(FORMATO_ORA) + ")");
        }
    }

    /**
     * @brief Crea la cella di intestazione colonna della griglia.
     */
    private VBox creaCellaIntestazione(String titolo, String sottotitolo) {
        VBox box = new VBox(2.0);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(7.0, 8.0, 7.0, 8.0));
        box.setStyle("-fx-background-color: #1e3a5f; -fx-background-radius: 4;");

        Label lblTitolo = new Label(titolo);
        lblTitolo.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 12px; -fx-font-weight: bold;");
        box.getChildren().add(lblTitolo);

        if (sottotitolo != null && !sottotitolo.trim().isEmpty()) {
            Label lblSub = new Label(sottotitolo);
            lblSub.setStyle("-fx-text-fill: #bcccdc; -fx-font-size: 10.5px;");
            box.getChildren().add(lblSub);
        }
        return box;
    }

    /**
     * @brief Crea la cella della prima colonna contenente la fascia oraria standard.
     */
    private VBox creaCellaFasciaOraria(LocalTime inizio, LocalTime fine) {
        VBox box = new VBox();
        box.setAlignment(Pos.CENTER);
        box.setMinWidth(105.0);
        box.setPrefWidth(105.0);
        box.setMinHeight(50.0);
        box.setStyle("-fx-background-color: #e6eef5; -fx-border-color: #cbd5e1; -fx-border-radius: 4; -fx-background-radius: 4;");

        Label lbl = new Label(inizio.format(FORMATO_ORA) + " - " + fine.format(FORMATO_ORA));
        lbl.setStyle("-fx-text-fill: #1f2933; -fx-font-size: 11.5px; -fx-font-weight: bold;");
        box.getChildren().add(lbl);
        return box;
    }

    /**
     * @brief Configura i vincoli di larghezza delle colonne della griglia (colonna orari fissa + colonne dati elastiche).
     */
    private void impostaVincoliColonne(int numeroColonneDati) {
        ColumnConstraints colOrari = new ColumnConstraints();
        colOrari.setMinWidth(105.0);
        colOrari.setPrefWidth(105.0);
        colOrari.setHgrow(Priority.NEVER);
        gridCalendario.getColumnConstraints().add(colOrari);

        for (int i = 0; i < numeroColonneDati; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setMinWidth(160.0);
            col.setPrefWidth(195.0);
            col.setHgrow(Priority.ALWAYS);
            gridCalendario.getColumnConstraints().add(col);
        }
    }

    /**
     * @brief Mostra un messaggio informativo centrato nella griglia quando non ci sono colonne da renderizzare.
     */
    private void mostraMessaggioGrigliaVuota(String messaggio) {
        Label lbl = new Label(messaggio);
        lbl.setStyle("-fx-text-fill: #627d98; -fx-font-size: 13px; -fx-padding: 40 20 40 20;");
        lbl.setWrapText(true);
        gridCalendario.add(lbl, 0, 0);
    }

    /**
     * @brief Restituisce l'elenco delle aule da mostrare come colonne nella vista giornaliera in base ai filtri attivi.
     */
    private List<Aula> getAuleFiltrateGiornaliera() {
        String edificioFiltro = (cmbFiltroEdificio != null) ? cmbFiltroEdificio.getValue() : null;
        Integer pianoFiltro = (cmbFiltroPiano != null) ? cmbFiltroPiano.getValue() : null;
        Aula aulaFiltro = (cmbFiltroAula != null) ? cmbFiltroAula.getValue() : null;

        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : aulaService.getTutte()) {
            if (aulaFiltro != null && !aula.equals(aulaFiltro)) {
                continue;
            }
            if (edificioFiltro != null && !edificioFiltro.equalsIgnoreCase(aula.getEdificio())) {
                continue;
            }
            if (pianoFiltro != null && pianoFiltro.intValue() != aula.getPiano()) {
                continue;
            }
            risultato.add(aula);
        }
        return risultato;
    }

    /**
     * @brief Cerca l'eventuale prenotazione (o blocco post-esame) che occupa la specifica aula nella fascia oraria indicata.
     */
    private Prenotazione trovaPrenotazionePerAulaESlot(List<Prenotazione> elenco, Aula aula, LocalTime slotInizio, LocalTime slotFine) {
        for (Prenotazione p : elenco) {
            if (aula.getCodice().equalsIgnoreCase(p.getCodiceAula())
                    && slotInizio.isBefore(p.getOraFineEffettiva())
                    && slotFine.isAfter(p.getOraInizio())) {
                return p;
            }
        }
        return null;
    }

    /**
     * @brief Cerca l'eventuale prenotazione (o blocco post-esame) che occupa il giorno e la fascia oraria indicati.
     */
    private Prenotazione trovaPrenotazionePerGiornoESlot(List<Prenotazione> elenco, LocalDate giorno, LocalTime slotInizio, LocalTime slotFine) {
        for (Prenotazione p : elenco) {
            if (giorno.equals(p.getData())
                    && slotInizio.isBefore(p.getOraFineEffettiva())
                    && slotFine.isAfter(p.getOraInizio())) {
                return p;
            }
        }
        return null;
    }

    /**
     * @brief Popola i menu a tendina dei filtri includendo l'opzione neutra iniziale ("Tutti/Tutte").
     */
    private void popolaComboFiltri() {
        Set<String> edifici = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Set<Integer> piani = new TreeSet<>();
        for (Aula a : aulaService.getTutte()) {
            if (a.getEdificio() != null && !a.getEdificio().trim().isEmpty()) {
                edifici.add(a.getEdificio().trim());
            }
            piani.add(a.getPiano());
        }

        if (cmbFiltroEdificio != null) {
            cmbFiltroEdificio.getItems().clear();
            cmbFiltroEdificio.getItems().add(null);
            cmbFiltroEdificio.getItems().addAll(edifici);
            configuraCelleCombo(cmbFiltroEdificio, "Tutti gli edifici", item -> "Edificio " + item);
        }

        if (cmbFiltroPiano != null) {
            cmbFiltroPiano.getItems().clear();
            cmbFiltroPiano.getItems().add(null);
            cmbFiltroPiano.getItems().addAll(piani);
            configuraCelleCombo(cmbFiltroPiano, "Tutti i piani", item -> "Piano " + item);
        }

        if (cmbFiltroAula != null) {
            cmbFiltroAula.getItems().clear();
            cmbFiltroAula.getItems().add(null);
            cmbFiltroAula.getItems().addAll(aulaService.getTutte());
            configuraCelleCombo(cmbFiltroAula, "Tutte le aule", a -> a.getCodice() + " - " + a.getNome());
        }

        if (cmbFiltroDocente != null) {
            cmbFiltroDocente.getItems().clear();
            cmbFiltroDocente.getItems().add(null);
            cmbFiltroDocente.getItems().addAll(docenteService.getTutti());
            configuraCelleCombo(cmbFiltroDocente, "Tutti i docenti", d -> d.getCognome() + " " + d.getNome());
        }

        if (cmbFiltroTipologia != null) {
            cmbFiltroTipologia.getItems().clear();
            cmbFiltroTipologia.getItems().add(null);
            cmbFiltroTipologia.getItems().addAll(TipologiaAttivita.values());
            configuraCelleCombo(cmbFiltroTipologia, "Tutte", Enum::name);
        }
    }

    /**
     * @brief Configura cellFactory e buttonCell di una ComboBox per visualizzare una label leggibile quando il valore è null.
     */
    private <T> void configuraCelleCombo(ComboBox<T> combo, String labelNull, java.util.function.Function<T, String> mapper) {
        combo.setCellFactory(listView -> new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null) {
                    setText(labelNull);
                } else {
                    setText(mapper.apply(item));
                }
            }
        });
        combo.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(labelNull);
                } else {
                    setText(mapper.apply(item));
                }
            }
        });
    }

    /**
     * @brief Carica e apre in modalità modale il dialog per la creazione o modifica di una prenotazione.
     */
    private void apriDialogPrenotazione(Prenotazione daModificare) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(DIALOG_PRENOTAZIONE_PATH));
            Parent root = loader.load();

            PrenotazioneDialogController controller = loader.getController();
            controller.initDati(aulaService, docenteService, prenotazioneService, daModificare);

            Stage dialog = new Stage();
            configuraOwnerEIcona(dialog);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(daModificare == null ? "Nuova Prenotazione" : "Modifica Prenotazione");
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

            aggiornaGriglia();
        } catch (IOException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore apertura finestra", "Impossibile aprire il modulo prenotazione: " + e.getMessage());
        }
    }

    /**
     * @brief Apre il dialog di nuova prenotazione precompilato con aula, data e slot orario cliccati sulla griglia.
     */
    private void apriDialogPrenotazionePrecompilata(Aula aula, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(DIALOG_PRENOTAZIONE_PATH));
            Parent root = loader.load();

            PrenotazioneDialogController controller = loader.getController();
            Docente docentePreselezionato = (cmbFiltroDocente != null) ? cmbFiltroDocente.getValue() : null;
            controller.initPrecompilato(
                    aulaService,
                    docenteService,
                    prenotazioneService,
                    aula,
                    docentePreselezionato,
                    data,
                    null,
                    oraInizio,
                    oraFine
            );

            Stage dialog = new Stage();
            configuraOwnerEIcona(dialog);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Nuova Prenotazione - Aula " + aula.getCodice());
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

            aggiornaGriglia();
        } catch (IOException e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore apertura finestra", "Impossibile aprire il modulo prenotazione: " + e.getMessage());
        }
    }

    /**
     * @brief Collega lo stage modale alla finestra principale ereditandone l'icona applicativa.
     * @param[in] dialog Finestra modale da configurare.
     */
    private void configuraOwnerEIcona(Stage dialog) {
        if (gridCalendario != null && gridCalendario.getScene() != null) {
            Window owner = gridCalendario.getScene().getWindow();
            dialog.initOwner(owner);
            if (owner instanceof Stage) {
                dialog.getIcons().addAll(((Stage) owner).getIcons());
            }
        }
    }

    /**
     * @brief Restituisce true se è selezionata la vista settimanale, false per la vista giornaliera.
     */
    private boolean isVistaSettimanale() {
        return rbSettimanale != null && rbSettimanale.isSelected();
    }

    /**
     * @brief Restituisce la data selezionata nel DatePicker oppure la data odierna se non impostata.
     */
    private LocalDate getDataSelezionata() {
        return (dpData != null && dpData.getValue() != null) ? dpData.getValue() : LocalDate.now();
    }

    /**
     * @brief Imposta il valore del DatePicker sopprimendo temporaneamente gli eventi di filtro.
     */
    private void impostaDataSenzaEvento(LocalDate nuovaData) {
        if (dpData == null) {
            return;
        }
        aggiornamentoFiltriInCorso = true;
        try {
            dpData.setValue(nuovaData);
        } finally {
            aggiornamentoFiltriInCorso = false;
        }
    }

    /**
     * @brief Visualizza una finestra modale di notifica all'operatore (requisito IU3).
     */
    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        if (gridCalendario != null && gridCalendario.getScene() != null) {
            alert.initOwner(gridCalendario.getScene().getWindow());
        }
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Struttura interna di supporto per memorizzare prenotazione e stile CSS originario di una cella della griglia.
     */
    private static final class CellaInfo {
        private final Prenotazione prenotazione;
        private final String stileBase;

        private CellaInfo(Prenotazione prenotazione, String stileBase) {
            this.prenotazione = prenotazione;
            this.stileBase = stileBase;
        }
    }
}