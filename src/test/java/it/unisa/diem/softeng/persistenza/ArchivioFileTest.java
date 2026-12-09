package it.unisa.diem.softeng.persistenza;

import it.unisa.diem.softeng.eccezioni.ArchivioException;
import it.unisa.diem.softeng.model.Archivio;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

public class ArchivioFileTest {

    private static final LocalDate DATA = LocalDate.of(2027, 3, 15);

    @TempDir
    public File cartella;

    private File file;
    private ArchivioFile persistenza;

    @BeforeEach
    public void setUp() {
        file = new File(cartella, "archivio.dat");
        persistenza = new ArchivioFile(file);
    }

    private Archivio creaArchivioCompleto() throws Exception {
        Archivio archivio = new Archivio();
        archivio.aggiungiAula(new Aula("P3", "Aula P3", "E", 1, 120));
        archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        Prenotazione singola = new Prenotazione("P3", "m.rossi@unisa.it", TipoAttivita.ESAME, "Analisi", DATA,
                LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione occorrenza = new Prenotazione("P3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "IS",
                DATA.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0), "serie-1", DATA.plusWeeks(3));
        archivio.aggiungiPrenotazioni(Arrays.asList(singola, occorrenza));
        return archivio;
    }

    @Test
    public void testGetFile() {
        assertEquals(file, persistenza.getFile());
    }

    @Test
    public void testCaricaFileInesistente() throws ArchivioException {
        Archivio archivio = persistenza.carica();
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
        // ED4.2: il file si crea solo al primo salvataggio
        assertFalse(file.exists());
    }

    @Test
    public void testSalvaECarica() throws Exception {
        Archivio originale = creaArchivioCompleto();
        persistenza.salva(originale);

        Archivio letto = persistenza.carica();

        assertEquals(originale.getAule(), letto.getAule());
        assertEquals("Aula P3", letto.getAula("P3").getNome());
        assertEquals(originale.getDocenti(), letto.getDocenti());
        assertEquals(originale.getPrenotazioni(), letto.getPrenotazioni());
        Prenotazione occorrenza = letto.getPrenotazioni().get(1);
        assertEquals("serie-1", occorrenza.getIdSerie());
        assertEquals(DATA.plusWeeks(3), occorrenza.getDataTermine());
    }

    @Test
    public void testSalvaSostituisceIlContenuto() throws Exception {
        persistenza.salva(creaArchivioCompleto());
        persistenza.salva(new Archivio());
        assertTrue(persistenza.carica().getAule().isEmpty());
    }

    @Test
    public void testCaricaFileNonValido() throws Exception {
        byte[] contenuto = "non è un archivio".getBytes(StandardCharsets.UTF_8);
        Files.write(file.toPath(), contenuto);
        assertThrows(ArchivioException.class, () -> persistenza.carica());
        // ED4.5: il file non viene toccato
        assertArrayEquals(contenuto, Files.readAllBytes(file.toPath()));

        // file leggibile ma con un oggetto che non è un Archivio
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject("una stringa");
        }
        assertThrows(ArchivioException.class, () -> persistenza.carica());
    }

    @Test
    public void testSalvaSuPercorsoNonScrivibile() {
        // una cartella al posto del file: la scrittura non può riuscire
        ArchivioFile suCartella = new ArchivioFile(cartella);
        assertThrows(ArchivioException.class, () -> suCartella.salva(new Archivio()));
    }

    @Test
    public void testIntegrazioneSalvataggioAutomatico() throws Exception {
        Archivio archivio = persistenza.carica();
        archivio.setPersistenza(persistenza);

        archivio.aggiungiAula(new Aula("P3", "Aula P3", "E", 1, 120));
        archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));

        Archivio riletto = new ArchivioFile(file).carica();
        assertNotNull(riletto.getAula("P3"));
        assertNotNull(riletto.getDocente("m.rossi@unisa.it"));
    }

    @Test
    public void testIntegrazioneSalvataggioFallitoNonModificaIlFile() throws Exception {
        persistenza.salva(creaArchivioCompleto());
        byte[] primaDelGuasto = Files.readAllBytes(file.toPath());
        Archivio archivio = persistenza.carica();
        archivio.setPersistenza(new ArchivioFile(cartella));

        assertThrows(ArchivioException.class, () -> archivio.rimuoviAula("P3"));

        assertNotNull(archivio.getAula("P3"));
        assertArrayEquals(primaDelGuasto, Files.readAllBytes(file.toPath()));
    }
}
