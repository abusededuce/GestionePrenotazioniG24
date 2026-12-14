package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneTest {

    private static final LocalDate DATA = LocalDate.of(2027, 3, 15);
    private static final LocalTime NOVE = LocalTime.of(9, 0);
    private static final LocalTime UNDICI = LocalTime.of(11, 0);

    private Prenotazione prenotazione;

    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        prenotazione = new Prenotazione("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Ingegneria del Software",
                DATA, NOVE, UNDICI);
    }

    private Prenotazione crea(String aula, String docente, LocalDate data, int oraInizio, int oraFine)
            throws DatiNonValidiException {
        return new Prenotazione(aula, docente, TipoAttivita.ESAME, "Analisi", data, LocalTime.of(oraInizio, 0),
                LocalTime.of(oraFine, 0));
    }

    @Test
    public void testCostruttoreSingola() {
        assertEquals("P3", prenotazione.getCodiceAula());
        assertEquals("m.rossi@unisa.it", prenotazione.getEmailDocente());
        assertEquals(TipoAttivita.LEZIONE, prenotazione.getTipo());
        assertEquals("Ingegneria del Software", prenotazione.getDenominazione());
        assertEquals(DATA, prenotazione.getData());
        assertEquals(NOVE, prenotazione.getOraInizio());
        assertEquals(UNDICI, prenotazione.getOraFine());
        assertFalse(prenotazione.isRicorrente());
        assertNull(prenotazione.getIdSerie());
        assertNull(prenotazione.getDataTermine());
    }

    @Test
    public void testCostruttoreNormalizzaChiavi() throws DatiNonValidiException {
        Prenotazione p = new Prenotazione(" p3 ", "M.Rossi@UNISA.it", TipoAttivita.ALTRO, " Riunione ", DATA, NOVE,
                UNDICI);
        assertEquals("P3", p.getCodiceAula());
        assertEquals("m.rossi@unisa.it", p.getEmailDocente());
        assertEquals("Riunione", p.getDenominazione());
    }

    @Test
    public void testCostruttoreRicorrente() throws DatiNonValidiException {
        LocalDate termine = DATA.plusWeeks(4);
        Prenotazione occorrenza = new Prenotazione("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "IS", DATA,
                NOVE, UNDICI, "serie-1", termine);
        assertTrue(occorrenza.isRicorrente());
        assertEquals("serie-1", occorrenza.getIdSerie());
        assertEquals(termine, occorrenza.getDataTermine());
        // un'occorrenza deve avere sia l'identificativo di serie sia la data di termine
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione("P3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "IS", DATA, NOVE, UNDICI, null, termine));
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione("P3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "IS", DATA, NOVE, UNDICI, "serie-1", null));
    }

    @Test
    public void testCostruttoreFineUgualeAInizio() throws DatiNonValidiException {
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione("P3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "IS", DATA, NOVE, NOVE));
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione("P3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "IS", DATA, UNDICI, NOVE));
        // un minuto dopo l'inizio va già bene
        Prenotazione unMinuto = new Prenotazione("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "IS", DATA, NOVE,
                NOVE.plusMinutes(1));
        assertEquals(NOVE.plusMinutes(1), unMinuto.getOraFine());
    }

    @Test
    public void testCostruttoreOrarioAperturaEstremiInclusi() throws DatiNonValidiException {
        // ED3.9: la giornata intera 8-19 è ammessa
        Prenotazione giornata = crea("P3", "m.rossi@unisa.it", DATA, 8, 19);
        assertEquals(Prenotazione.ORA_APERTURA, giornata.getOraInizio());
        assertEquals(Prenotazione.ORA_CHIUSURA, giornata.getOraFine());
    }

    @Test
    public void testCostruttoreFuoriOrarioApertura() {
        // un minuto prima dell'apertura
        DatiNonValidiException ex = assertThrows(DatiNonValidiException.class, () -> new Prenotazione("P3",
                "m.rossi@unisa.it", TipoAttivita.LEZIONE, "IS", DATA, LocalTime.of(7, 59), NOVE));
        assertEquals(Prenotazione.ERRORE_ORARIO_APERTURA, ex.getMessage());
        // un minuto dopo la chiusura
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione("P3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "IS", DATA, UNDICI, LocalTime.of(19, 1)));
        // tutta di notte
        assertThrows(DatiNonValidiException.class, () -> crea("P3", "m.rossi@unisa.it", DATA, 20, 22));
        assertThrows(DatiNonValidiException.class, () -> crea("P3", "m.rossi@unisa.it", DATA, 5, 7));
    }

    @Test
    public void testCostruttoreCampiMancanti() {
        DatiNonValidiException ex = assertThrows(DatiNonValidiException.class,
                () -> new Prenotazione(null, "", null, " ", null, null, null));
        assertEquals(7, ex.getMessage().split("\n").length);
    }

    @Test
    public void testGetInizioEGetFine() {
        assertEquals(LocalDateTime.of(DATA, NOVE), prenotazione.getInizio());
        assertEquals(LocalDateTime.of(DATA, UNDICI), prenotazione.getFine());
    }

    @Test
    public void testIsConclusaCasiLimite() {
        LocalDateTime fine = prenotazione.getFine();
        assertTrue(prenotazione.isConclusa(fine));
        assertTrue(prenotazione.isConclusa(fine.plusMinutes(1)));
        assertFalse(prenotazione.isConclusa(fine.minusMinutes(1)));
    }

    @Test
    public void testSiSovrapponeConsecutiveOAltraData() {
        // ED3.8: 9-11 e 11-13 non si sovrappongono, nemmeno 7-9
        assertFalse(prenotazione.siSovrappone(DATA, UNDICI, LocalTime.of(13, 0)));
        assertFalse(prenotazione.siSovrappone(DATA, LocalTime.of(7, 0), NOVE));
        assertFalse(prenotazione.siSovrappone(DATA.plusDays(1), NOVE, UNDICI));
    }

    @Test
    public void testSiSovrapponeParzialeEContenuta() {
        assertTrue(prenotazione.siSovrappone(DATA, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertTrue(prenotazione.siSovrappone(DATA, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        assertTrue(prenotazione.siSovrappone(DATA, LocalTime.of(9, 30), LocalTime.of(10, 30)));
        assertTrue(prenotazione.siSovrappone(DATA, LocalTime.of(8, 0), LocalTime.of(12, 0)));
        assertTrue(prenotazione.siSovrappone(DATA, NOVE, UNDICI));
    }

    @Test
    public void testIsInConflittoConStessaAulaOStessoDocente() throws DatiNonValidiException {
        assertTrue(prenotazione.isInConflittoCon(crea("P3", "l.bianchi@unisa.it", DATA, 10, 12)));
        assertTrue(prenotazione.isInConflittoCon(crea("P4", "m.rossi@unisa.it", DATA, 10, 12)));
    }

    @Test
    public void testIsInConflittoConNessunConflitto() throws DatiNonValidiException {
        assertFalse(prenotazione.isInConflittoCon(crea("P4", "l.bianchi@unisa.it", DATA, 10, 12)));
        // stessa aula e stesso docente, ma consecutiva
        assertFalse(prenotazione.isInConflittoCon(crea("P3", "m.rossi@unisa.it", DATA, 11, 13)));
    }

    @Test
    public void testEqualsAulaDataOraInizio() throws DatiNonValidiException {
        Prenotazione stessa = crea("P3", "l.bianchi@unisa.it", DATA, 9, 10);
        assertEquals(prenotazione, stessa);
        assertEquals(prenotazione.hashCode(), stessa.hashCode());
        assertNotEquals(prenotazione, crea("P3", "m.rossi@unisa.it", DATA, 10, 11));
        assertNotEquals(prenotazione, crea("P4", "m.rossi@unisa.it", DATA, 9, 11));
    }

    @Test
    public void testCompareToDataOraECodiceAula() throws DatiNonValidiException {
        Prenotazione dopo = crea("A1", "a@unisa.it", DATA, 14, 16);
        Prenotazione stessaOraAulaA = crea("A1", "b@unisa.it", DATA, 9, 10);
        Prenotazione giornoPrima = crea("Z9", "c@unisa.it", DATA.minusDays(1), 18, 19);
        List<Prenotazione> lista = new ArrayList<>();
        lista.add(dopo);
        lista.add(prenotazione);
        lista.add(stessaOraAulaA);
        lista.add(giornoPrima);
        Collections.sort(lista);
        assertEquals(giornoPrima, lista.get(0));
        assertEquals(stessaOraAulaA, lista.get(1));
        assertEquals(prenotazione, lista.get(2));
        assertEquals(dopo, lista.get(3));
    }

    @Test
    public void testToString() {
        assertEquals("15/03/2027 09:00-11:00, aula P3, m.rossi@unisa.it, Lezione: Ingegneria del Software",
                prenotazione.toString());
    }
}
