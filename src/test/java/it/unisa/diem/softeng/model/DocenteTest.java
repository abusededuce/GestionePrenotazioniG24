package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DocenteTest {

    private Docente docente;

    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
    }

    @Test
    public void testCostruttoreDatiValidi() {
        assertEquals("m.rossi@unisa.it", docente.getEmail());
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    @Test
    public void testCostruttoreEmailInMinuscoloSenzaSpazi() throws DatiNonValidiException {
        Docente maiuscole = new Docente("  M.Rossi@UNISA.IT ", " Mario ", " Rossi ");
        assertEquals("m.rossi@unisa.it", maiuscole.getEmail());
        assertEquals("Mario", maiuscole.getNome());
        assertEquals("Rossi", maiuscole.getCognome());
    }

    @Test
    public void testCostruttoreEmailNonValida() {
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.rossi@studenti.unisa.it", "Mario", "Rossi"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.rossi@gmail.com", "Mario", "Rossi"));
        // parte locale vuota, con spazi o con una seconda @ (ED2.3)
        assertThrows(DatiNonValidiException.class, () -> new Docente("@unisa.it", "Mario", "Rossi"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m rossi@unisa.it", "Mario", "Rossi"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m@rossi@unisa.it", "Mario", "Rossi"));
    }

    @Test
    public void testCostruttoreCampiVuoti() {
        assertThrows(DatiNonValidiException.class, () -> new Docente(null, "Mario", "Rossi"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.rossi@unisa.it", " ", "Rossi"));
        DatiNonValidiException ex = assertThrows(DatiNonValidiException.class,
                () -> new Docente("mario@gmail.com", "", ""));
        assertEquals(3, ex.getMessage().split("\n").length);
    }

    @Test
    public void testEqualsStessaEmail() throws DatiNonValidiException {
        Docente stessaEmail = new Docente("M.ROSSI@unisa.it", "Marco", "Russo");
        assertEquals(docente, stessaEmail);
        assertEquals(docente.hashCode(), stessaEmail.hashCode());
        assertNotEquals(docente, new Docente("l.rossi@unisa.it", "Mario", "Rossi"));
    }

    @Test
    public void testCompareToCognomeNomeEmail() throws DatiNonValidiException {
        Docente bianchi = new Docente("a.bianchi@unisa.it", "Anna", "Bianchi");
        Docente rossiLuca = new Docente("l.rossi@unisa.it", "Luca", "rossi");
        Docente rossiMario2 = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        List<Docente> docenti = new ArrayList<>();
        docenti.add(rossiMario2);
        docenti.add(docente);
        docenti.add(rossiLuca);
        docenti.add(bianchi);
        Collections.sort(docenti);
        assertEquals(bianchi, docenti.get(0));
        // stesso cognome (anche con maiuscole diverse): decide il nome, poi l'e-mail
        assertEquals(rossiLuca, docenti.get(1));
        assertEquals(docente, docenti.get(2));
        assertEquals(rossiMario2, docenti.get(3));
    }

    @Test
    public void testToString() {
        assertEquals("Rossi Mario (m.rossi@unisa.it)", docente.toString());
    }
}
