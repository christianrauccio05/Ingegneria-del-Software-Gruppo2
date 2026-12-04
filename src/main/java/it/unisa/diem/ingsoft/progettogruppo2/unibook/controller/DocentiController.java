package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;
/**
 *
 * @author andre
 */
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import javafx.fxml.FXML;

public class DocentiController {

    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    public void initServices(DocenteService docenteService, PrenotazioneService prenotazioneService) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @FXML
    private void onAggiungiDocente() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void onModificaDocente() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void onEliminaDocente() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void onFiltraDocenti() { throw new UnsupportedOperationException("Not supported yet."); }
}
