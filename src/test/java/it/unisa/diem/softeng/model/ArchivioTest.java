package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.ArchivioException;
import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.eccezioni.SovrapposizioneException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ArchivioTest {

    private static final LocalDate DATA = LocalDate.of(2027, 3, 15);

    private Archivio archivio;
    private Aula p3;
    private Aula p4;
    private Docente rossi;
    private Docente bianchi;

    private static class PersistenzaGuasta implements Persistenza {
        @Override
        public Archivio carica() throws ArchivioException {
            throw new ArchivioException("lettura non riuscita");
        }

        @Override
        public void salva(Archivio archivio) throws ArchivioException {
            throw new ArchivioException("scrittura non riuscita");
        }
    }

    private static class PersistenzaContatore implements Persistenza {
        private int salvataggi;

        @Override
        public Archivio carica() {
            return new Archivio();
        }

        @Override
        public void salva(Archivio archivio) {
            salvataggi++;
        }
    }

    @BeforeEach
    public void setUp() throws Exception {
        archivio = new Archivio();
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

    private void aggiungi(Prenotazione... prenotazioni) throws Exception {
        archivio.aggiungiPrenotazioni(Arrays.asList(prenotazioni));
    }

    @Test
    public void testArchivioNuovoVuotoESenzaPersistenza() throws Exception {
        Archivio vuoto = new Archivio();
        assertTrue(vuoto.getAule().isEmpty());
        assertTrue(vuoto.getDocenti().isEmpty());
        assertTrue(vuoto.getPrenotazioni().isEmpty());
        // senza persistenza le modifiche restano solo in memoria
        vuoto.aggiungiAula(new Aula("A1", "Aula", "E", 0, 10));
        assertNotNull(vuoto.getAula("A1"));
    }

    @Test
    public void testGetAuleOrdinateEListaNuova() throws Exception {
        archivio.aggiungiAula(new Aula("A1", "Aula A1", "F", 0, 30));
        List<Aula> aule = archivio.getAule();
        assertEquals("A1", aule.get(0).getCodice());
        assertEquals("P4", aule.get(2).getCodice());
        aule.clear();
        assertEquals(3, archivio.getAule().size());
    }

    @Test
    public void testGetAulaEDuplicatiSenzaDistinguereMaiuscole() throws DatiNonValidiException {
        assertSame(p3, archivio.getAula("p3"));
        assertSame(p3, archivio.getAula(" P3 "));
        assertNull(archivio.getAula("X1"));
        assertNull(archivio.getAula(null));
        Aula duplicata = new Aula("p3", "Altra", "F", 0, 10);
        assertThrows(DatiNonValidiException.class, () -> archivio.aggiungiAula(duplicata));
        assertEquals("Aula P3", archivio.getAula("P3").getNome());
    }

    @Test
    public void testModificaAula() throws Exception {
        Aula nuoviDati = new Aula("P3", "Aula Magna", "F", 0, 300);
        archivio.modificaAula(nuoviDati);
        assertSame(nuoviDati, archivio.getAula("P3"));
        assertEquals(2, archivio.getAule().size());
        Aula assente = new Aula("X1", "Aula", "E", 0, 10);
        assertThrows(DatiNonValidiException.class, () -> archivio.modificaAula(assente));
    }

    @Test
    public void testRimuoviAulaInCascataAncheConcluse() throws Exception {
        Prenotazione passata = crea(p3, rossi, LocalDate.of(2020, 1, 10), 9, 11);
        Prenotazione futura = crea(p3, bianchi, DATA, 9, 11);
        Prenotazione altraAula = crea(p4, rossi, DATA, 9, 11);
        aggiungi(passata, futura, altraAula);

        archivio.rimuoviAula("p3");

        assertNull(archivio.getAula("P3"));
        assertEquals(Collections.singletonList(altraAula), archivio.getPrenotazioni());
        assertThrows(DatiNonValidiException.class, () -> archivio.rimuoviAula("P3"));
    }

    @Test
    public void testGetDocentiOrdinatiEGetDocente() {
        assertEquals(Arrays.asList(bianchi, rossi), archivio.getDocenti());
        assertSame(rossi, archivio.getDocente("M.Rossi@UNISA.IT"));
        assertNull(archivio.getDocente("x@unisa.it"));
        assertNull(archivio.getDocente(null));
    }

    @Test
    public void testAggiungiDocenteDuplicato() throws DatiNonValidiException {
        Docente duplicato = new Docente("M.ROSSI@unisa.it", "Marco", "Russo");
        assertThrows(DatiNonValidiException.class, () -> archivio.aggiungiDocente(duplicato));
    }

    @Test
    public void testModificaDocente() throws Exception {
        Docente nuoviDati = new Docente("m.rossi@unisa.it", "Marco", "Rossini");
        archivio.modificaDocente(nuoviDati);
        assertEquals("Rossini", archivio.getDocente("m.rossi@unisa.it").getCognome());
        Docente assente = new Docente("x@unisa.it", "A", "B");
        assertThrows(DatiNonValidiException.class, () -> archivio.modificaDocente(assente));
    }

    @Test
    public void testRimuoviDocenteInCascata() throws Exception {
        Prenotazione diRossi = crea(p3, rossi, DATA, 9, 11);
        Prenotazione diBianchi = crea(p4, bianchi, DATA, 9, 11);
        aggiungi(diRossi, diBianchi);

        archivio.rimuoviDocente("m.rossi@unisa.it");

        assertNull(archivio.getDocente("m.rossi@unisa.it"));
        assertEquals(Collections.singletonList(diBianchi), archivio.getPrenotazioni());
        assertThrows(DatiNonValidiException.class, () -> archivio.rimuoviDocente("m.rossi@unisa.it"));
    }

    @Test
    public void testAggiungiPrenotazioniOrdinate() throws Exception {
        Prenotazione pomeriggio = crea(p3, rossi, DATA, 15, 17);
        Prenotazione mattina = crea(p4, bianchi, DATA, 9, 11);
        aggiungi(pomeriggio, mattina);
        assertEquals(Arrays.asList(mattina, pomeriggio), archivio.getPrenotazioni());
        // getPrenotazioni restituisce una copia
        archivio.getPrenotazioni().clear();
        assertEquals(2, archivio.getPrenotazioni().size());
    }

    @Test
    public void testAggiungiPrenotazioniAulaODocenteNonRegistrati() throws Exception {
        Prenotazione aulaAssente = new Prenotazione("X1", "m.rossi@unisa.it", TipoAttivita.ESAME, "Analisi", DATA,
                LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione docenteAssente = new Prenotazione("P3", "x@unisa.it", TipoAttivita.ESAME, "Analisi", DATA,
                LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertThrows(DatiNonValidiException.class, () -> aggiungi(aulaAssente));
        assertThrows(DatiNonValidiException.class, () -> aggiungi(docenteAssente));
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testAggiungiPrenotazioniInConflittoConRegistrata() throws Exception {
        Prenotazione esistente = crea(p3, rossi, DATA, 9, 11);
        aggiungi(esistente);
        Prenotazione stessaAula = crea(p3, bianchi, DATA, 10, 12);

        SovrapposizioneException ex = assertThrows(SovrapposizioneException.class, () -> aggiungi(stessaAula));

        assertEquals(Collections.singletonList(esistente), ex.getConflitti());
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void testAggiungiPrenotazioniConflittoInternoNessunaRegistrata() throws Exception {
        Prenotazione prima = crea(p3, rossi, DATA, 9, 11);
        Prenotazione libera = crea(p4, bianchi, DATA.plusDays(1), 9, 11);
        Prenotazione stessoDocente = crea(p4, rossi, DATA, 10, 12);

        assertThrows(SovrapposizioneException.class, () -> aggiungi(prima, libera, stessoDocente));

        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testAggiungiPrenotazioniConsecutive() throws Exception {
        aggiungi(crea(p3, rossi, DATA, 9, 11), crea(p3, rossi, DATA, 11, 13));
        assertEquals(2, archivio.getPrenotazioni().size());
    }

    @Test
    public void testTrovaConflitti() throws Exception {
        Prenotazione aulaOccupata = crea(p3, rossi, DATA, 9, 11);
        Prenotazione docenteImpegnato = crea(p4, bianchi, DATA, 11, 13);
        Prenotazione altroGiorno = crea(p3, bianchi, DATA.plusDays(1), 10, 12);
        aggiungi(aulaOccupata, docenteImpegnato, altroGiorno);

        List<Prenotazione> conflitti = archivio.trovaConflitti(crea(p3, bianchi, DATA, 10, 12));

        assertEquals(Arrays.asList(aulaOccupata, docenteImpegnato), conflitti);
        assertTrue(archivio.trovaConflitti(crea(p4, rossi, DATA, 14, 16)).isEmpty());
    }

    @Test
    public void testRimuoviPrenotazioni() throws Exception {
        Prenotazione prima = crea(p3, rossi, DATA, 9, 11);
        Prenotazione seconda = crea(p3, rossi, DATA, 11, 13);
        aggiungi(prima, seconda);

        archivio.rimuoviPrenotazioni(Collections.singletonList(prima));
        assertEquals(Collections.singletonList(seconda), archivio.getPrenotazioni());

        List<Prenotazione> daRimuovere = Arrays.asList(seconda, crea(p4, rossi, DATA, 14, 16));
        assertThrows(DatiNonValidiException.class, () -> archivio.rimuoviPrenotazioni(daRimuovere));
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void testSalvaDopoOgniModifica() throws Exception {
        PersistenzaContatore contatore = new PersistenzaContatore();
        archivio.setPersistenza(contatore);
        // vincolo non rispettato: nessun salvataggio
        assertThrows(DatiNonValidiException.class, () -> archivio.aggiungiAula(p3));
        assertEquals(0, contatore.salvataggi);
        archivio.aggiungiAula(new Aula("A1", "Aula", "E", 0, 10));
        archivio.modificaDocente(new Docente("m.rossi@unisa.it", "Marco", "Rossi"));
        // una serie di due occorrenze si salva una volta sola
        aggiungi(crea(p3, rossi, DATA, 9, 11), crea(p3, rossi, DATA.plusDays(7), 9, 11));
        archivio.rimuoviAula("P3");
        assertEquals(4, contatore.salvataggi);
    }

    @Test
    public void testRipristinoDopoSalvataggioFallito() throws Exception {
        Prenotazione esistente = crea(p3, rossi, DATA, 9, 11);
        aggiungi(esistente);
        List<Aula> auleIniziali = archivio.getAule();
        List<Docente> docentiIniziali = archivio.getDocenti();
        List<Prenotazione> prenotazioniIniziali = archivio.getPrenotazioni();
        archivio.setPersistenza(new PersistenzaGuasta());

        assertThrows(ArchivioException.class, () -> archivio.aggiungiAula(new Aula("A1", "Aula", "E", 0, 10)));
        assertThrows(ArchivioException.class, () -> archivio.modificaAula(new Aula("P3", "Nuova", "F", 0, 10)));
        assertThrows(ArchivioException.class, () -> archivio.rimuoviAula("P3"));
        assertThrows(ArchivioException.class, () -> archivio.rimuoviDocente("m.rossi@unisa.it"));
        assertThrows(ArchivioException.class, () -> aggiungi(crea(p4, bianchi, DATA, 9, 11)));
        assertThrows(ArchivioException.class,
                () -> archivio.rimuoviPrenotazioni(Collections.singletonList(esistente)));

        // ED4.4: dopo ogni tentativo l'archivio è come prima
        assertEquals(auleIniziali, archivio.getAule());
        assertEquals("Aula P3", archivio.getAula("P3").getNome());
        assertEquals(docentiIniziali, archivio.getDocenti());
        assertEquals(prenotazioniIniziali, archivio.getPrenotazioni());
    }

}
