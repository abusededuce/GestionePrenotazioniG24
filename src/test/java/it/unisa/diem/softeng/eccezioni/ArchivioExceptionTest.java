package it.unisa.diem.softeng.eccezioni;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ArchivioExceptionTest {

    @Test
    public void testCostruttoreConMessaggio() {
        ArchivioException eccezione = new ArchivioException("messaggio di prova");
        assertEquals("messaggio di prova", eccezione.getMessage());
    }

    @Test
    public void testCostruttoreSenzaMessaggio() {
        assertNull(new ArchivioException().getMessage());
    }

    @Test
    public void testSottoclasseDellaRadice() {
        assertTrue(new ArchivioException() instanceof GestionePrenotazioniException);
    }
}
