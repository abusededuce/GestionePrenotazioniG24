package it.unisa.diem.softeng.eccezioni;

/**
 * @brief Radice delle eccezioni dell'applicazione.
 *
 * Le eccezioni sono controllate: ogni metodo dichiara quelle specifiche che può
 * lanciare, e la grafica può catturare questa classe quando le basta mostrare
 * il messaggio.
 */
public class GestionePrenotazioniException extends Exception {

    /**
     * @brief Crea l'eccezione senza messaggio.
     */
    public GestionePrenotazioniException() {
        super();
    }

    /**
     * @brief Crea l'eccezione con un messaggio per l'Operatore.
     *
     * @param[in] msg descrizione del problema.
     */
    public GestionePrenotazioniException(String msg) {
        super(msg);
    }
}
