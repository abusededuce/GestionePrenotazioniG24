package it.unisa.diem.softeng.eccezioni;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class GestionePrenotazioniExceptionTest {

    @Test
    public void testCostruttoreConMessaggio() {
        GestionePrenotazioniException eccezione = new GestionePrenotazioniException("messaggio di prova");
        assertEquals("messaggio di prova", eccezione.getMessage());
    }

    @Test
    public void testCostruttoreSenzaMessaggio() {
        assertNull(new GestionePrenotazioniException().getMessage());
    }

    @Test
    public void testEControllata() {
        assertTrue(Exception.class.isAssignableFrom(GestionePrenotazioniException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(GestionePrenotazioniException.class));
    }
}
