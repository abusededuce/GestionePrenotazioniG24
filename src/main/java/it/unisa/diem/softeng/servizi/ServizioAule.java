package it.unisa.diem.softeng.servizi;

import it.unisa.diem.softeng.eccezioni.ArchivioException;
import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.model.Archivio;
import it.unisa.diem.softeng.model.Aula;
import java.util.List;

/**
 * @brief Operazioni dell'area Aule (FI1.1–FI1.8).
 *
 * Fa da tramite tra la grafica e l'Archivio - le ricerche filtrano la lista
 * delle aule, le modifiche passano all'Archivio, che controlla i vincoli e
 * salva. Le prenotazioni non concluse da mostrare prima di una cancellazione
 * si chiedono a ServizioPrenotazioni.
 */
public class ServizioAule {

    private final Archivio archivio;

    /**
     * @brief Crea il servizio sull' archivio indicato.
     *
     * @param[in] archivio archivio condiviso con gli altri servizi.
     *
     * @pre archivio != null
     */
    public ServizioAule(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Restituisce tutte le aule ordinate per codice (FI1.5).
     */
    public List<Aula> getAule() {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cerca le aule il cui nome contiene il testo, senza distinguere maiuscole e minuscole (FI1.6).
     *
     * @param[in] testo parte del nome da cercare.
     *
     * @return aule trovate ordinate per codice; lista vuota se nessuna corrisponde.
     *
     * @throws DatiNonValidiException se testo è null o vuoto.
     */
    public List<Aula> cercaPerNome(String testo) throws DatiNonValidiException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cerca l'aula con il codice esatto senza distinzione tra minuscole e maiuscole
     *
     * @param[in] codice codice da cercare.
     *
     * @return lista con l'aula trovata, oppure vuota.
     *
     * @throws DatiNonValidiException se codice è null o vuoto.
     */
    public List<Aula> cercaPerCodice(String codice) throws DatiNonValidiException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cerca le aule con capienza maggiore o uguale al valore (FI1.8)
     *
     * @param[in] capienzaMinima numero minimo di posti.
     *
     * @return aule trovate ordinate per codice.
     *
     * @throws DatiNonValidiException se capienzaMinima <= 0.
     */
    public List<Aula> cercaPerCapienzaMinima(int capienzaMinima) throws DatiNonValidiException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Registra una nuova aula (FI1.1).
     *
     * @param[in] aula aula da registrare, già validata dal suo costruttore.
     *
     * @throws DatiNonValidiException se il codice è già usato.
     * @throws ArchivioException se il salvataggio non riesce.
     */
    public void inserisciAula(Aula aula) throws DatiNonValidiException, ArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief sostituisce i dati di un'aula esistente; il codice resta lo stesso (FI1.2).
     *
     * @param[in] aula nuovi dati dell'aula, con il codice di quella da modificare.
     *
     * @throws DatiNonValidiException se l'aula non è registrata.
     * @throws ArchivioException se il salvataggio non riesce.
     */
    public void modificaAula(Aula aula) throws DatiNonValidiException, ArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Cancella un'aula con tutte le sue prenotazioni (FI1.3, FI1.4).
     *
     * La conferma la chiede la grafica prima di chiamare questo metodo.
     *
     * @param[in] codice codice dell'aula.
     *
     * @throws DatiNonValidiException se l'aula non è registrata.
     * @throws ArchivioException se il salvataggio non riesce.
     */
    public void cancellaAula(String codice) throws DatiNonValidiException, ArchivioException {
        throw new UnsupportedOperationException();
    }
}
