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

// test di integrazione: servizio + Archivio vero (senza persistenza) + classi del dominio
public class ServizioDocentiTest {

    private Archivio archivio;
    private ServizioDocenti servizio;
    private Docente rossiMario;
    private Docente rossiAnna;
    private Docente bianchi;

    @BeforeEach
    public void setUp() throws Exception {
        archivio = new Archivio();
        servizio = new ServizioDocenti(archivio);
        rossiMario = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        rossiAnna = new Docente("a.rossi@unisa.it", "Anna", "Rossi");
        bianchi = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
        servizio.inserisciDocente(rossiMario);
        servizio.inserisciDocente(bianchi);
        servizio.inserisciDocente(rossiAnna);
    }

    @Test
    public void testGetDocentiOrdinatiPerCognomeENome() {
        assertEquals(Arrays.asList(bianchi, rossiAnna, rossiMario), servizio.getDocenti());
    }

    @Test
    public void testCercaPerCognome() throws Exception {
        assertEquals(Arrays.asList(rossiAnna, rossiMario), servizio.cercaPerCognome("ROS"));
        assertEquals(Arrays.asList(bianchi), servizio.cercaPerCognome(" anch "));
        assertTrue(servizio.cercaPerCognome("Verdi").isEmpty());
        // si cerca solo nel cognome, non nel nome
        assertTrue(servizio.cercaPerCognome("Mario").isEmpty());
    }

    @Test
    public void testCercaPerCognomeVuotoONull() {
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerCognome(""));
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerCognome(null));
    }

    @Test
    public void testCercaPerEmail() throws Exception {
        assertEquals(Arrays.asList(bianchi), servizio.cercaPerEmail("L.Bianchi@UNISA.it"));
        assertTrue(servizio.cercaPerEmail("rossi@unisa.it").isEmpty());
    }

    @Test
    public void testCercaPerEmailVuotaONull() {
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerEmail("  "));
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaPerEmail(null));
    }

    @Test
    public void testInserisciDocente() throws Exception {
        Docente verdi = new Docente("g.verdi@unisa.it", "Giuseppe", "Verdi");
        servizio.inserisciDocente(verdi);
        assertSame(verdi, archivio.getDocente("g.verdi@unisa.it"));
        Docente doppione = new Docente("M.ROSSI@unisa.it", "Marco", "Rossetti");
        assertThrows(DatiNonValidiException.class, () -> servizio.inserisciDocente(doppione));
        assertEquals("Mario", archivio.getDocente("m.rossi@unisa.it").getNome());
    }

    @Test
    public void testModificaDocente() throws Exception {
        servizio.modificaDocente(new Docente("l.bianchi@unisa.it", "Laura", "Bianchi Neri"));
        assertEquals("Bianchi Neri", archivio.getDocente("l.bianchi@unisa.it").getCognome());
        assertEquals(3, servizio.getDocenti().size());
        Docente assente = new Docente("x.y@unisa.it", "X", "Y");
        assertThrows(DatiNonValidiException.class, () -> servizio.modificaDocente(assente));
    }

    @Test
    public void testCancellaDocente() throws Exception {
        servizio.cancellaDocente("A.Rossi@unisa.it");
        assertNull(archivio.getDocente("a.rossi@unisa.it"));
        assertEquals(Arrays.asList(bianchi, rossiMario), servizio.getDocenti());
    }

    @Test
    public void testCancellaDocenteConPrenotazioniInCascata() throws Exception {
        Aula p3 = new Aula("P3", "Aula P3", "E", 1, 120);
        archivio.aggiungiAula(p3);
        LocalDate domani = LocalDate.now().plusDays(1);
        Prenotazione diRossi = new Prenotazione("P3", rossiMario.getEmail(), TipoAttivita.LEZIONE, "Analisi",
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione diBianchi = new Prenotazione("P3", bianchi.getEmail(), TipoAttivita.SEMINARIO, "Reti",
                domani, LocalTime.of(11, 0), LocalTime.of(13, 0));
        archivio.aggiungiPrenotazioni(Arrays.asList(diRossi, diBianchi));

        servizio.cancellaDocente(rossiMario.getEmail());

        assertEquals(Arrays.asList(diBianchi), archivio.getPrenotazioni());
        assertThrows(DatiNonValidiException.class, () -> servizio.cancellaDocente(rossiMario.getEmail()));
    }

}
