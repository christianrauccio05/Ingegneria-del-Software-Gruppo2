/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file AulaCsvRepository.java
 * @brief Implementazione della persistenza CSV per le entità Aula.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import java.nio.file.Path;

 /**
 *
 * @author marco
 */
public class AulaCsvRepository extends CsvRepository<Aula> {

    public AulaCsvRepository(Path filePath) {
        super(filePath);
    }

    @Override
    protected String getHeaderCsv() { throw new UnsupportedOperationException("Not supported yet."); }

    @Override
    protected String toCsvRow(Aula elemento) { throw new UnsupportedOperationException("Not supported yet."); }

    @Override
    protected Aula fromCsvRow(String riga) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

