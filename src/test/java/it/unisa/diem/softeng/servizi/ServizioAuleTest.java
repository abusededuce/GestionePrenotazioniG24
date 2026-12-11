package it.unisa.diem.softeng.servizi;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.model.Archivio;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ServizioAuleTest {

    private Archivio archivio;
    private ServizioAule servizio;
    private Aula p3;
    private Aula p4;
    private Aula lab;

    @BeforeEach
    public void setUp() throws Exception {
        archivio = new Archivio();
        servizio = new ServizioAule(archivio);
        p4 = new Aula("P4", "Aula P4", "E", 1, 60);
        p3 = new Aula("P3", "Aula P3", "E", 1, 120);
        lab = new Aula("LAB1", "Laboratorio Reti", "F", 0, 30);
        servizio.inserisciAula(p4);
        servizio.inserisciAula(p3);
        servizio.inserisciAula(lab);
    }

    @Test
    public void testGetAuleOrdinatePerCodice() {
        assertEquals(Arrays.asList(lab, p3, p4), servizio.getAule());
    }

    @Test
    public void testCercaPerNome() throws Exception {
        assertEquals(Arrays.asList(p3, p4), servizio.cercaPerNome("AULA"));
        assertEquals(Arrays.asList(lab), servizio.cercaPerNome("  reti "));
        assertTrue(servizio.cercaPerNome("Magna").isEmpty());
    }

    @Test
    public void testCercaPerNomeVuotoONull() {
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerNome(""));
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerNome("   "));
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerNome(null));
    }

    @Test
    public void testCercaPerCodice() throws Exception {
        assertEquals(Arrays.asList(lab), servizio.cercaPerCodice("lab1"));
        // la ricerca per codice non è parziale: "P" non trova P3 e P4
        assertTrue(servizio.cercaPerCodice("P").isEmpty());
    }

    @Test
    public void testCercaPerCodiceVuotoONull() {
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerCodice(" "));
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerCodice(null));
    }

    @Test
    public void testCercaPerCapienzaMinimaValoriLimite() throws Exception {
        // un'aula con capienza uguale al minimo va trovata
        assertEquals(Arrays.asList(p3, p4), servizio.cercaPerCapienzaMinima(60));
        assertEquals(Arrays.asList(p3), servizio.cercaPerCapienzaMinima(61));
        assertEquals(3, servizio.cercaPerCapienzaMinima(1).size());
        assertTrue(servizio.cercaPerCapienzaMinima(121).isEmpty());
    }

    @Test
    public void testCercaPerCapienzaMinimaZeroONegativa() {
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerCapienzaMinima(0));
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerCapienzaMinima(-5));
    }

    @Test
    public void testInserisciAula() throws Exception {
        Aula nuova = new Aula("P5", "Aula P5", "E", 2, 80);
        servizio.inserisciAula(nuova);
        assertSame(nuova, archivio.getAula("P5"));
        Aula doppione = new Aula("p3", "Altra aula", "D", 0, 10);
        assertThrows(DatiNonValidiException.class, () -> servizio.inserisciAula(doppione));
        assertEquals("Aula P3", archivio.getAula("P3").getNome());
    }

    @Test
    public void testModificaAula() throws Exception {
        servizio.modificaAula(new Aula("P3", "Aula P3 rinnovata", "E", 1, 150));
        assertEquals(150, archivio.getAula("P3").getCapienza());
        assertEquals(3, servizio.getAule().size());
        Aula assente = new Aula("Z9", "Aula Z9", "Z", 0, 10);
        assertThrows(DatiNonValidiException.class, () -> servizio.modificaAula(assente));
    }

    @Test
    public void testCancellaAulaConPrenotazioniInCascata() throws Exception {
        Docente rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        archivio.aggiungiDocente(rossi);
        LocalDate domani = LocalDate.now().plusDays(1);
        Prenotazione inP3 = new Prenotazione("P3", rossi.getEmail(), TipoAttivita.LEZIONE, "Analisi", domani,
                LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione inP4 = new Prenotazione("P4", rossi.getEmail(), TipoAttivita.ESAME, "Fisica", domani,
                LocalTime.of(11, 0), LocalTime.of(13, 0));
        archivio.aggiungiPrenotazioni(Arrays.asList(inP3, inP4));

        servizio.cancellaAula("p3");

        assertEquals(Arrays.asList(lab, p4), servizio.getAule());
        assertEquals(Arrays.asList(inP4), archivio.getPrenotazioni());
        assertThrows(DatiNonValidiException.class, () -> servizio.cancellaAula("P3"));
    }

}
