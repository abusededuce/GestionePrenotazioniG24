package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.model.Prenotazione;
import java.util.List;

/**
 * @brief Finestre di dialogo comuni a tutte le sezioni.
 *
 * Messaggi di esito, errori, conferme, la finestra della cascata e le scelte
 * tra più opzioni passano tutti da qui, così ogni sezione si comporta allo
 * stesso modo (minima sorpresa) e il codice delle finestre non è ripetuto nei
 * controller (DRY). I metodi sono statici perché la classe non ha stato.
 */
public final class Dialoghi {

    /** Titolo delle finestre di esito. */
    public static final String TITOLO_ESITO = "Operazione completata";
    /** Titolo delle finestre di errore. */
    public static final String TITOLO_ERRORE = "Errore";
    /** Titolo delle finestre di conferma. */
    public static final String TITOLO_CONFERMA = "Conferma";

    private Dialoghi() {
    }

    /**
     * @brief Mostra il messaggio di esito di un'operazione (IU4.7).
     *
     * @param[in] messaggio testo da mostrare.
     */
    public static void informa(String messaggio) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Mostra un errore, ad esempio i vincoli non rispettati (IU4.6) o il salvataggio non riuscito (ED4.4).
     *
     * @param[in] messaggio testo da mostrare.
     */
    public static void errore(String messaggio) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Chiede una conferma con i dati dell'elemento da cancellare (IU4.3).
     *
     * @param[in] messaggio domanda e dati dell'elemento.
     *
     * @return true se l'Operatore conferma, false se annulla o chiude la finestra.
     */
    public static boolean conferma(String messaggio) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Mostra la finestra della cancellazione in cascata (IU4.4).
     *
     * Elenca in ordine cronologico le prenotazioni non concluse che verranno
     * rimosse, con il loro numero, e i comandi Conferma e Annulla.
     *
     * @param[in] intestazione testo sopra l'elenco (quale aula o docente si cancella).
     * @param[in] prenotazioni prenotazioni non concluse che verranno rimosse.
     *
     * @return true se l'Operatore conferma.
     */
    public static boolean confermaCascata(String intestazione, List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Chiede di scegliere tra più comandi.
     *
     * Serve per la finestra dei conflitti di una serie (IU3.3) e per la
     * cancellazione di un'occorrenza (IU4.5).
     *
     * @param[in] intestazione domanda da porre.
     * @param[in] dettagli testo più lungo sotto la domanda (es. l'elenco dei conflitti); può essere vuoto.
     * @param[in] opzioni etichette dei comandi, nell'ordine in cui compaiono.
     *
     * @return indice dell'opzione scelta, oppure -1 se l'Operatore chiude la finestra.
     */
    public static int scegli(String intestazione, String dettagli, String... opzioni) {
        throw new UnsupportedOperationException();
    }
}
