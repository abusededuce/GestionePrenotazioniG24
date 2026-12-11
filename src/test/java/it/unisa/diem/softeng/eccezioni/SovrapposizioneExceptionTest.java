package it.unisa.diem.softeng.eccezioni;

import static org.junit.jupiter.api.Assertions.*;

import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SovrapposizioneExceptionTest {

    private List<Prenotazione> conflitti;

    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        conflitti = new ArrayList<>();
        conflitti.add(new Prenotazione("P1", "mario.rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi I",
                LocalDate.now().plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }

    @Test
    public void testGetConflitti() {
        SovrapposizioneException eccezione = new SovrapposizioneException("aula occupata", conflitti);
        assertEquals("aula occupata", eccezione.getMessage());
        assertEquals(conflitti, eccezione.getConflitti());
        assertTrue(eccezione instanceof GestionePrenotazioniException);
    }

    @Test
    public void testGetConflittiCopiaDifensiva() {
        SovrapposizioneException eccezione = new SovrapposizioneException("aula occupata", conflitti);
        conflitti.clear();
        eccezione.getConflitti().clear();
        assertEquals(1, eccezione.getConflitti().size());
    }
}
