package it.unisa.diem.softeng.servizi;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.eccezioni.SovrapposizioneException;
import it.unisa.diem.softeng.model.Archivio;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Test di integrazione: servizio + Archivio vero (senza persistenza) + dominio.
 * Il servizio confronta con l'ora attuale, quindi le date sono relative a oggi.
 * Le prenotazioni concluse si inseriscono direttamente nell'archivio, che non
 * controlla il passato (ED3.5 è una regola del servizio).
 */
public class ServizioPrenotazioniTest {

    private static final LocalDate DOMANI = LocalDate.now().plusDays(1);
    private static final LocalDate IERI = LocalDate.now().minusDays(1);

    private Archivio archivio;
    private ServizioPrenotazioni servizio;
    private Aula p3;
    private Aula p4;
    private Docente rossi;
    private Docente bianchi;

    @BeforeEach
    public void setUp() throws Exception {
        archivio = new Archivio();
        servizio = new ServizioPrenotazioni(archivio);
        p3 = new Aula("P3", "Aula P3", "E", 1, 120);
        p4 = new Aula("P4", "Aula P4", "E", 1, 60);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
        archivio.aggiungiAula(p3);
        archivio.aggiungiAula(p4);
        archivio.aggiungiDocente(rossi);
        archivio.aggiungiDocente(bianchi);
    }

    private Prenotazione crea(Aula aula, Docente docente, LocalDate data, int oraInizio, int oraFine)
            throws DatiNonValidiException {
        return new Prenotazione(aula.getCodice(), docente.getEmail(), TipoAttivita.LEZIONE, "Corso", data,
                LocalTime.of(oraInizio, 0), LocalTime.of(oraFine, 0));
    }

    // serie di tre occorrenze settimanali (domani, +7, +14) già registrata
    private List<Prenotazione> registraSerieDiTre() throws Exception {
        List<Prenotazione> occorrenze = servizio.creaOccorrenze(crea(p3, rossi, DOMANI, 9, 11),
                DOMANI.plusDays(14));
        servizio.inserisciOccorrenze(occorrenze);
        return occorrenze;
    }

    @Test
    public void testGetPrenotazioniSenzaFiltriOrdinate() throws Exception {
        Prenotazione tardi = crea(p3, rossi, DOMANI, 14, 16);
        Prenotazione presto = crea(p4, bianchi, DOMANI, 9, 11);
        Prenotazione conclusa = crea(p3, bianchi, IERI, 8, 9);
        archivio.aggiungiPrenotazioni(Arrays.asList(tardi, conclusa, presto));

        // comprese le prenotazioni concluse
        assertEquals(Arrays.asList(conclusa, presto, tardi), servizio.getPrenotazioni(null, null));
    }

    @Test
    public void testGetPrenotazioniFiltri() throws Exception {
        Prenotazione p3Rossi = crea(p3, rossi, DOMANI, 9, 11);
        Prenotazione p3Bianchi = crea(p3, bianchi, DOMANI, 11, 13);
        Prenotazione p4Rossi = crea(p4, rossi, DOMANI, 14, 16);
        archivio.aggiungiPrenotazioni(Arrays.asList(p3Rossi, p3Bianchi, p4Rossi));

        assertEquals(Arrays.asList(p3Rossi, p3Bianchi), servizio.getPrenotazioni("p3", null));
        assertEquals(Arrays.asList(p3Rossi, p4Rossi), servizio.getPrenotazioni(null, "M.Rossi@unisa.it"));
        assertEquals(Arrays.asList(p3Rossi), servizio.getPrenotazioni("P3", "m.rossi@unisa.it"));
        assertTrue(servizio.getPrenotazioni("P4", "l.bianchi@unisa.it").isEmpty());
    }

    @Test
    public void testGetNonConcluseEscludeConcluse() throws Exception {
        Prenotazione conclusa = crea(p3, rossi, IERI, 9, 11);
        Prenotazione futura = crea(p3, rossi, DOMANI, 9, 11);
        archivio.aggiungiPrenotazioni(Arrays.asList(conclusa, futura));

        assertEquals(Arrays.asList(futura), servizio.getNonConcluse("P3", null));
        assertEquals(Arrays.asList(futura), servizio.getNonConcluse(null, rossi.getEmail()));
    }

    @Test
    public void testCercaAuleDisponibiliConsecutive() throws Exception {
        archivio.aggiungiPrenotazioni(Collections.singletonList(crea(p3, rossi, DOMANI, 9, 11)));
        // fasce consecutive (ED3.8): 11-13 non si sovrappone a 9-11, e nemmeno 8-9
        assertEquals(Arrays.asList(p3, p4),
                servizio.cercaAuleDisponibili(DOMANI, LocalTime.of(11, 0), LocalTime.of(13, 0)));
        assertEquals(Arrays.asList(p3, p4),
                servizio.cercaAuleDisponibili(DOMANI, LocalTime.of(8, 0), LocalTime.of(9, 0)));
        // stessa fascia in un altro giorno
        assertEquals(Arrays.asList(p3, p4),
                servizio.cercaAuleDisponibili(DOMANI.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }

    @Test
    public void testCercaAuleDisponibiliSovrapposte() throws Exception {
        archivio.aggiungiPrenotazioni(Collections.singletonList(crea(p3, rossi, DOMANI, 9, 11)));
        assertEquals(Arrays.asList(p4),
                servizio.cercaAuleDisponibili(DOMANI, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertEquals(Arrays.asList(p4),
                servizio.cercaAuleDisponibili(DOMANI, LocalTime.of(9, 30), LocalTime.of(10, 30)));
    }

    @Test
    public void testCercaAuleDisponibiliFuoriOrarioApertura() throws DatiNonValidiException {
        // ED3.9: la giornata intera 8-19 si può cercare, un minuto in più no
        LocalTime otto = LocalTime.of(8, 0);
        LocalTime diciannove = LocalTime.of(19, 0);
        assertFalse(servizio.cercaAuleDisponibili(DOMANI.plusDays(1), otto, diciannove).isEmpty());
        assertThrows(DatiNonValidiException.class,
                () -> servizio.cercaAuleDisponibili(DOMANI, otto.minusMinutes(1), diciannove));
        assertThrows(DatiNonValidiException.class,
                () -> servizio.cercaAuleDisponibili(DOMANI, otto, diciannove.plusMinutes(1)));
    }

    @Test
    public void testCercaAuleDisponibiliFasciaNonValida() {
        LocalTime nove = LocalTime.of(9, 0);
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaAuleDisponibili(DOMANI, nove, nove));
        assertThrows(DatiNonValidiException.class,
                () -> servizio.cercaAuleDisponibili(DOMANI, nove, LocalTime.of(8, 0)));
        assertThrows(DatiNonValidiException.class,
                () -> servizio.cercaAuleDisponibili(null, nove, LocalTime.of(10, 0)));
        assertThrows(DatiNonValidiException.class, () -> servizio.cercaAuleDisponibili(DOMANI, null, nove));
    }

    @Test
    public void testInserisciPrenotazione() throws Exception {
        Prenotazione nuova = crea(p3, rossi, DOMANI, 9, 11);
        servizio.inserisciPrenotazione(nuova);
        assertEquals(Arrays.asList(nuova), archivio.getPrenotazioni());
        // consecutiva con stessa aula e stesso docente: ammessa
        servizio.inserisciPrenotazione(crea(p3, rossi, DOMANI, 11, 13));
        assertEquals(2, archivio.getPrenotazioni().size());
    }

    @Test
    public void testInserisciPrenotazioneNelPassato() throws Exception {
        Prenotazione passata = crea(p3, rossi, IERI, 9, 11);
        assertThrows(DatiNonValidiException.class, () -> servizio.inserisciPrenotazione(passata));
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testInserisciPrenotazioneConflittoAula() throws Exception {
        Prenotazione esistente = crea(p3, rossi, DOMANI, 9, 11);
        servizio.inserisciPrenotazione(esistente);
        Prenotazione nuova = crea(p3, bianchi, DOMANI, 10, 12);

        SovrapposizioneException ex = assertThrows(SovrapposizioneException.class,
                () -> servizio.inserisciPrenotazione(nuova));
        assertEquals(Arrays.asList(esistente), ex.getConflitti());
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void testInserisciPrenotazioneConflittoDocente() throws Exception {
        Prenotazione esistente = crea(p3, rossi, DOMANI, 9, 11);
        servizio.inserisciPrenotazione(esistente);
        Prenotazione nuova = crea(p4, rossi, DOMANI, 10, 12);

        SovrapposizioneException ex = assertThrows(SovrapposizioneException.class,
                () -> servizio.inserisciPrenotazione(nuova));
        assertEquals(Arrays.asList(esistente), ex.getConflitti());
    }

    @Test
    public void testCreaOccorrenzeTermineASeiGiorni() throws Exception {
        Prenotazione prima = crea(p3, rossi, DOMANI, 9, 11);
        assertThrows(DatiNonValidiException.class, () -> servizio.creaOccorrenze(prima, DOMANI.plusDays(6)));
        assertThrows(DatiNonValidiException.class, () -> servizio.creaOccorrenze(prima, null));
    }

    @Test
    public void testCreaOccorrenzeTermineASetteGiorni() throws Exception {
        List<Prenotazione> occorrenze = servizio.creaOccorrenze(crea(p3, rossi, DOMANI, 9, 11),
                DOMANI.plusDays(7));
        assertEquals(2, occorrenze.size());
        assertEquals(DOMANI, occorrenze.get(0).getData());
        assertEquals(DOMANI.plusDays(7), occorrenze.get(1).getData());
    }

    @Test
    public void testCreaOccorrenzeUltimaSullaDataTermine() throws Exception {
        LocalDate termine = DOMANI.plusDays(21);
        List<Prenotazione> occorrenze = servizio.creaOccorrenze(crea(p3, rossi, DOMANI, 9, 11), termine);
        assertEquals(4, occorrenze.size());
        assertEquals(termine, occorrenze.get(3).getData());

        // termine a +20 giorni: l'occorrenza a +21 cadrebbe dopo il termine, l'ultima è a +14
        occorrenze = servizio.creaOccorrenze(crea(p3, rossi, DOMANI, 9, 11), DOMANI.plusDays(20));
        assertEquals(3, occorrenze.size());
        assertEquals(DOMANI.plusDays(14), occorrenze.get(2).getData());
    }

    @Test
    public void testCreaOccorrenzeStessaSerieERicorrenti() throws Exception {
        LocalDate termine = DOMANI.plusDays(14);
        List<Prenotazione> occorrenze = servizio.creaOccorrenze(crea(p3, rossi, DOMANI, 9, 11), termine);
        String idSerie = occorrenze.get(0).getIdSerie();
        assertNotNull(idSerie);
        for (Prenotazione occorrenza : occorrenze) {
            assertTrue(occorrenza.isRicorrente());
            assertEquals(idSerie, occorrenza.getIdSerie());
            assertEquals(termine, occorrenza.getDataTermine());
            assertEquals(LocalTime.of(9, 0), occorrenza.getOraInizio());
            assertEquals("P3", occorrenza.getCodiceAula());
        }
        // le occorrenze sono solo generate, non registrate
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testCreaOccorrenzeNelPassato() throws Exception {
        Prenotazione prima = crea(p3, rossi, IERI, 9, 11);
        assertThrows(DatiNonValidiException.class, () -> servizio.creaOccorrenze(prima, IERI.plusDays(14)));
    }

    @Test
    public void testSerieConConflittiSalvaSoloLibere() throws Exception {
        Prenotazione occupante = crea(p3, bianchi, DOMANI.plusDays(7), 10, 12);
        servizio.inserisciPrenotazione(occupante);
        List<Prenotazione> occorrenze = servizio.creaOccorrenze(crea(p3, rossi, DOMANI, 9, 11),
                DOMANI.plusDays(14));

        // come fa ControllerInserimento: separa le occorrenze libere da quelle in conflitto
        List<Prenotazione> libere = new ArrayList<>();
        for (Prenotazione occorrenza : occorrenze) {
            if (servizio.trovaConflitti(occorrenza).isEmpty()) {
                libere.add(occorrenza);
            }
        }
        assertEquals(Arrays.asList(occupante), servizio.trovaConflitti(occorrenze.get(1)));
        assertEquals(2, libere.size());

        servizio.inserisciOccorrenze(libere);
        assertEquals(3, archivio.getPrenotazioni().size());
        assertEquals(2, servizio.getPrenotazioni(null, rossi.getEmail()).size());
    }

    @Test
    public void testInserisciOccorrenzeConConflittoNessunaRegistrata() throws Exception {
        servizio.inserisciPrenotazione(crea(p4, rossi, DOMANI.plusDays(14), 10, 12));
        List<Prenotazione> occorrenze = servizio.creaOccorrenze(crea(p3, rossi, DOMANI, 9, 11),
                DOMANI.plusDays(14));

        assertThrows(SovrapposizioneException.class, () -> servizio.inserisciOccorrenze(occorrenze));
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void testInserisciOccorrenzeListaVuota() {
        assertThrows(DatiNonValidiException.class,
                () -> servizio.inserisciOccorrenze(new ArrayList<Prenotazione>()));
        assertThrows(DatiNonValidiException.class, () -> servizio.inserisciOccorrenze(null));
    }

    @Test
    public void testCancellaPrenotazione() throws Exception {
        Prenotazione daCancellare = crea(p3, rossi, DOMANI, 9, 11);
        Prenotazione daTenere = crea(p4, bianchi, DOMANI, 9, 11);
        servizio.inserisciPrenotazione(daCancellare);
        servizio.inserisciPrenotazione(daTenere);

        servizio.cancellaPrenotazione(daCancellare);
        assertEquals(Arrays.asList(daTenere), archivio.getPrenotazioni());
    }

    @Test
    public void testCancellaPrenotazioneConclusa() throws Exception {
        Prenotazione conclusa = crea(p3, rossi, IERI, 9, 11);
        archivio.aggiungiPrenotazioni(Collections.singletonList(conclusa));
        assertThrows(DatiNonValidiException.class, () -> servizio.cancellaPrenotazione(conclusa));
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void testCancellaPrenotazioneNonRegistrata() throws Exception {
        Prenotazione assente = crea(p3, rossi, DOMANI, 9, 11);
        assertThrows(DatiNonValidiException.class, () -> servizio.cancellaPrenotazione(assente));
    }

    @Test
    public void testCancellaOccorrenzeSuccessiveDallUltimaEDallaPrima() throws Exception {
        List<Prenotazione> serie = registraSerieDiTre();
        assertEquals(1, servizio.cancellaOccorrenzeSuccessive(serie.get(2)));
        assertEquals(Arrays.asList(serie.get(0), serie.get(1)), archivio.getPrenotazioni());
        assertEquals(2, servizio.cancellaOccorrenzeSuccessive(serie.get(0)));
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testCancellaOccorrenzeSuccessiveDaCentrale() throws Exception {
        List<Prenotazione> serie = registraSerieDiTre();
        List<Prenotazione> altraSerie = servizio.creaOccorrenze(crea(p4, bianchi, DOMANI, 9, 11),
                DOMANI.plusDays(7));
        servizio.inserisciOccorrenze(altraSerie);

        assertEquals(2, servizio.cancellaOccorrenzeSuccessive(serie.get(1)));

        // restano la prima occorrenza e l'altra serie, intatta
        List<Prenotazione> attese = new ArrayList<>(altraSerie);
        attese.add(serie.get(0));
        Collections.sort(attese);
        assertEquals(attese, archivio.getPrenotazioni());
    }

    @Test
    public void testCancellaOccorrenzeSuccessiveSuSingolaONonRegistrata() throws Exception {
        Prenotazione singola = crea(p3, rossi, DOMANI, 9, 11);
        servizio.inserisciPrenotazione(singola);
        assertThrows(DatiNonValidiException.class, () -> servizio.cancellaOccorrenzeSuccessive(singola));
        assertEquals(1, archivio.getPrenotazioni().size());

        List<Prenotazione> nonRegistrate = servizio.creaOccorrenze(crea(p4, bianchi, DOMANI, 9, 11),
                DOMANI.plusDays(7));
        assertThrows(DatiNonValidiException.class,
                () -> servizio.cancellaOccorrenzeSuccessive(nonRegistrate.get(0)));
    }

}
