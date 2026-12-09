package it.unisa.diem.softeng.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TipoAttivitaTest {

    @Test
    public void testValoriAmmessi() {
        // ED3.3: lista chiusa di quattro tipi
        assertEquals(4, TipoAttivita.values().length);
        assertEquals(TipoAttivita.LEZIONE, TipoAttivita.valueOf("LEZIONE"));
    }

    @Test
    public void testGetEtichettaEToString() {
        assertEquals("Lezione", TipoAttivita.LEZIONE.getEtichetta());
        assertEquals("Esame", TipoAttivita.ESAME.getEtichetta());
        assertEquals("Seminario", TipoAttivita.SEMINARIO.getEtichetta());
        assertEquals("Altro", TipoAttivita.ALTRO.getEtichetta());
        for (TipoAttivita tipo : TipoAttivita.values()) {
            assertEquals(tipo.getEtichetta(), tipo.toString());
        }
    }

}
