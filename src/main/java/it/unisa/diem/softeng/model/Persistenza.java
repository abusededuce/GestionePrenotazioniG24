package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.ArchivioException;

/**
 * @brief Salvataggio e caricamento dell'archivio su un supporto permanente.
 *
 * L’interfaccia è collocata all’interno del package del modello in quanto è l’Archivio a
 * richiederne l’implementazione. Il modello si basa su questa astrazione e non sulla classe responsabile
 * della generazione del file, in linea con il principio di Inversione delle Dipendenze.
 * Ciò consente di utilizzare un’implementazione alternativa nei test senza dover modificare il resto del codice.
 */
public interface Persistenza {

    /**
     * @brief Legge l'archivio salvato.
     *
     * @return l'archivio letto; un archivio vuoto se non c'è ancora nulla di salvato (ED4.2).
     *
     * @throws ArchivioException se i dati salvati esistono ma non si possono leggere (ED4.5).
     */
    Archivio carica() throws ArchivioException;

    /**
     * @brief Salva l'intero archivio, sostituendo il salvataggio precedente.
     *
     * @param[in] archivio archivio da salvare.
     *
     * @throws ArchivioException se il salvataggio non riesce (ED4.4).
     */
    void salva(Archivio archivio) throws ArchivioException;
}
