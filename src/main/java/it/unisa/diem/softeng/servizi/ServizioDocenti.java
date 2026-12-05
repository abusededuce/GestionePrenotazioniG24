package it.unisa.diem.softeng.servizi;

import it.unisa.diem.softeng.eccezioni.ArchivioException;
import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.model.Archivio;
import it.unisa.diem.softeng.model.Docente;
import java.util.List;

/**
 * @brief Operazioni dell'area Docenti (FI2.1–FI2.7).
 *
 * Ha la stessa struttura di ServizioAule: ricerche sulla lista dei docenti e
 * modifiche delegate all'Archivio, che controlla i vincoli e salva.
 */
public class ServizioDocenti {

    private final Archivio archivio;

    /**
     * @brief Crea il servizio sull'archivio indicato.
     *
     * @param[in] archivio archivio condiviso con gli altri servizi.
     *
     * @pre archivio != null
     */
    public ServizioDocenti(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Restituisce tutti i docenti ordinati per cognome, nome ed e-mail (FI2.5).
     */
    public List<Docente> getDocenti() {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cerca i docenti il cui cognome contiene il testo, senza distinguere maiuscole e minuscole (FI2.6).
     *
     * @param[in] testo parte del cognome da cercare.
     *
     * @return docenti trovati, ordinati come in FI2.5; lista vuota se nessuno corrisponde.
     *
     * @throws DatiNonValidiException se testo è null o vuoto.
     */
    public List<Docente> cercaPerCognome(String testo) throws DatiNonValidiException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cerca il docente con l'e-mail esatta, senza distinguere maiuscole e minuscole (FI2.7).
     *
     * @param[in] email e-mail da cercare.
     *
     * @return lista con il docente trovato, oppure vuota.
     *
     * @throws DatiNonValidiException se email è null o vuota.
     */
    public List<Docente> cercaPerEmail(String email) throws DatiNonValidiException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Registra un nuovo docente (FI2.1).
     *
     * @param[in] docente docente da registrare, già validato dal suo costruttore.
     *
     * @throws DatiNonValidiException se l'e-mail è già usata.
     * @throws ArchivioException se il salvataggio non riesce.
     */
    public void inserisciDocente(Docente docente) throws DatiNonValidiException, ArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Sostituisce nome e cognome di un docente esistente; l'e-mail resta la stessa (FI2.2).
     *
     * @param[in] docente nuovi dati del docente, con l'e-mail di quello da modificare.
     *
     * @throws DatiNonValidiException se il docente non è registrato.
     * @throws ArchivioException se il salvataggio non riesce.
     */
    public void modificaDocente(Docente docente) throws DatiNonValidiException, ArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cancella un docente con tutte le sue prenotazioni (FI2.3, FI2.4).
     *
     * La conferma la chiede la grafica prima di chiamare questo metodo.
     *
     * @param[in] email e-mail del docente.
     *
     * @throws DatiNonValidiException se il docente non è registrato.
     * @throws ArchivioException se il salvataggio non riesce.
     */
    public void cancellaDocente(String email) throws DatiNonValidiException, ArchivioException {
        throw new UnsupportedOperationException();
    }
}
