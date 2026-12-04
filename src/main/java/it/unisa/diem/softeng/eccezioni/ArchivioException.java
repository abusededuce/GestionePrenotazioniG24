package it.unisa.diem.softeng.eccezioni;

/**
 * @brief Segnala che il file dell'archivio non si può leggere o scrivere.
 *
 * Si usa sia per il salvataggio non riuscito (ED4.4) sia per il file
 * danneggiato all'avvio (ED4.5).
 */
public class ArchivioException extends GestionePrenotazioniException {

    /**
     * @brief Crea l'eccezione senza messaggio.
     */
    public ArchivioException() {
        super();
    }

    /**
     * @brief Crea l'eccezione con la descrizione del problema sul file.
     *
     * @param[in] msg descrizione del problema.
     */
    public ArchivioException(String msg) {
        super(msg);
    }
}
