package it.unisa.diem.softeng.eccezioni;

/**
 * @brief Segnala dati che non rispettano i vincoli o un'operazione non ammessa.
 *
 * Copre i campi non validi, le chiavi duplicate o non
 * registrate e le operazioni su prenotazioni concluse; il messaggio elenca
 * tutti i vincoli non rispettati, uno per riga.
 */
public class DatiNonValidiException extends GestionePrenotazioniException {

    /**
     * @brief Crea l'eccezione senza messaggio.
     */
    public DatiNonValidiException() {
        super();
    }

    /**
     * @brief Crea l'eccezione con l'elenco dei vincoli non rispettati.
     *
     * @param[in] msg vincoli non rispettati, uno per riga.
     */
    public DatiNonValidiException(String msg) {
        super(msg);
    }
}
