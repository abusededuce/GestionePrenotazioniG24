package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AulaTest {

    private Aula aula;

    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
    }

    @Test
    public void testCostruttoreDatiValidi() {
        assertEquals("P3", aula.getCodice());
        assertEquals("Aula P3", aula.getNome());
        assertEquals("Edificio E", aula.getEdificio());
        assertEquals(1, aula.getPiano());
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void testCostruttoreCodicePulitoEInMaiuscolo() throws DatiNonValidiException {
        Aula conSpazi = new Aula("  p3a ", " Aula ", " E ", 0, 10);
        assertEquals("P3A", conSpazi.getCodice());
        assertEquals("Aula", conSpazi.getNome());
        assertEquals("E", conSpazi.getEdificio());
    }

    @Test
    public void testCostruttoreCapienzaLimite() throws DatiNonValidiException {
        assertEquals(1, new Aula("A1", "Aula", "E", 0, 1).getCapienza());
        assertThrows(DatiNonValidiException.class, () -> new Aula("A1", "Aula", "E", 0, 0));
        assertThrows(DatiNonValidiException.class, () -> new Aula("A1", "Aula", "E", 0, -5));
    }

    @Test
    public void testCostruttorePianoZeroENegativo() throws DatiNonValidiException {
        assertEquals(0, new Aula("A1", "Aula", "E", 0, 10).getPiano());
        assertEquals(-2, new Aula("A2", "Aula", "E", -2, 10).getPiano());
    }

    @Test
    public void testCostruttoreCampiVuotiONull() {
        assertThrows(DatiNonValidiException.class, () -> new Aula(null, "Aula", "E", 0, 10));
        assertThrows(DatiNonValidiException.class, () -> new Aula("   ", "Aula", "E", 0, 10));
        assertThrows(DatiNonValidiException.class, () -> new Aula("A1", "Aula", null, 0, 10));
        DatiNonValidiException ex = assertThrows(DatiNonValidiException.class,
                () -> new Aula("", "", "", 0, 0));
        // tutti gli errori insieme, un vincolo per riga (IU4.6)
        assertEquals(4, ex.getMessage().split("\n").length);
    }

    @Test
    public void testEqualsEHashCode() throws DatiNonValidiException {
        Aula stessoCodice = new Aula("p3", "Altro nome", "Altro edificio", 2, 30);
        assertEquals(aula, stessoCodice);
        assertEquals(aula.hashCode(), stessoCodice.hashCode());
        assertNotEquals(aula, new Aula("P4", "Aula P3", "Edificio E", 1, 120));
        assertNotEquals(aula, null);
    }

    @Test
    public void testCompareToOrdinaPerCodice() throws DatiNonValidiException {
        List<Aula> aule = new ArrayList<>();
        aule.add(new Aula("P4", "Aula", "E", 0, 10));
        aule.add(aula);
        aule.add(new Aula("A1", "Aula", "E", 0, 10));
        Collections.sort(aule);
        assertEquals("A1", aule.get(0).getCodice());
        assertEquals("P3", aule.get(1).getCodice());
        assertEquals("P4", aule.get(2).getCodice());
    }

    @Test
    public void testToString() {
        assertEquals("P3 - Aula P3", aula.toString());
    }
}
