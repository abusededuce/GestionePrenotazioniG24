package it.unisa.diem.softeng.eccezioni;

import it.unisa.diem.softeng.model.Prenotazione;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Segnala che una prenotazione si sovrappone ad altre della stessa aula o dello stesso docente (FI3.4, FI3.5).
 *
 * Porta con sé le prenotazioni esistenti in conflitto, così la grafica può
 * mostrarle con il loro motivo (UC3.2, flusso 6a).
 *
 * @invariant getConflitti() non è null né vuota.
 */
public class SovrapposizioneException extends GestionePrenotazioniException {

    private final List<Prenotazione> conflitti;

    /**
     * @brief Crea l'eccezione con le prenotazioni in conflitto.
     *
     * @param[in] msg descrizione del problema.
     * @param[in] conflitti prenotazioni esistenti che si sovrappongono.
     *
     * @pre conflitti != null && !conflitti.isEmpty()
     */
    public SovrapposizioneException(String msg, List<Prenotazione> conflitti) {
        super(msg);
        this.conflitti = new ArrayList<>(conflitti);
    }

    /**
     * @brief Restituisce le prenotazioni esistenti in conflitto.
     *
     * @return copia della lista dei conflitti.
     */
    public List<Prenotazione> getConflitti() { return new ArrayList<>(conflitti); }
}
