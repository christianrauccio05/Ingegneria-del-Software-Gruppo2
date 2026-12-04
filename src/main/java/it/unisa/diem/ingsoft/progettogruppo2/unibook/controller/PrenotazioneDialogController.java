package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;
/**
 *
 * @author andre
 */
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import javafx.fxml.FXML;

public class PrenotazioneDialogController {

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;
    private Prenotazione prenotazioneInModifica;

    public void initDati(AulaService aulaService, DocenteService docenteService,
                         PrenotazioneService prenotazioneService, Prenotazione prenotazioneInModifica) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @FXML
    private void onConferma() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void onAnnulla() { throw new UnsupportedOperationException("Not supported yet."); }
}

