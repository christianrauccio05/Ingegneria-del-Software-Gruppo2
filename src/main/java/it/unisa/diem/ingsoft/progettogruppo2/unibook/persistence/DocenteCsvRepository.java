/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file DocenteCsvRepository.java
 * @brief Implementazione della persistenza CSV per le entità Docente.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import java.nio.file.Path;

 /**
 *
 * @author marco
 */
public class DocenteCsvRepository extends CsvRepository<Docente> {

    public DocenteCsvRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String getHeaderCsv() { throw new UnsupportedOperationException("Not supported yet."); }

    @Override
    protected String toCsvRow(Docente elemento) { throw new UnsupportedOperationException("Not supported yet."); }

    @Override
    protected Docente fromCsvRow(String riga) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
