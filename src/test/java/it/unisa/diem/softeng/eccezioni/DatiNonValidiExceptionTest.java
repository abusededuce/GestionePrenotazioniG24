package it.unisa.diem.softeng.eccezioni;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class DatiNonValidiExceptionTest {

    @Test
    public void testCostruttoreConMessaggio() {
        DatiNonValidiException eccezione = new DatiNonValidiException("messaggio di prova");
        assertEquals("messaggio di prova", eccezione.getMessage());
    }

    @Test
    public void testCostruttoreSenzaMessaggio() {
        assertNull(new DatiNonValidiException().getMessage());
    }

    @Test
    public void testSottoclasseDellaRadice() {
        assertTrue(new DatiNonValidiException() instanceof GestionePrenotazioniException);
    }
}
