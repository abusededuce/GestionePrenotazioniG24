package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import java.io.Serializable;

/**
 * @brief Aula del dipartimento che può essere prenotata (ED1.1).
 *
 * La classe è immutabile: modificare un'aula (FI1.2) vuol dire creare un nuovo
 * oggetto con lo stesso codice e sostituirlo nell'archivio. Le prenotazioni si
 * riferiscono all'aula con il codice, quindi restano valide.
 *
 * @invariant codice, nome  ed edificio non sono null né vuoti (ED1.1).
 * @invariant codice è memorizzato in maiuscolo (ED1.2).
 * @invariant capienza > 0 (ED1.3).
 */
public class Aula implements Comparable<Aula>, Serializable {

    private static final long serialVersionUID = 1L;

    private final String codice;
    private final String nome;
    private final String edificio;
    private final int piano;
    private final int capienza;

    /**
     * @brief Crea un'aula controllando tutti i vincoli sui dati.
     *
     * Il controllo non si ferma al primo errore: il messaggio dell'eccezione
     * elenca tutti i campi non validi (IU4.6).
     *
     * @param[in] codice codice identificativo; spazi iniziali e finali tolti, convertito in maiuscolo.
     * @param[in] nome nome dell'aula.
     * @param[in] edificio edificio in cui si trova l'aula.
     * @param[in] piano piano (0 piano terra, negativo per gli interrati, ED1.4).
     * @param[in] capienza numero di posti.
     *
     * @post getCodice().equals(codice.trim().toUpperCase())
     *
     * @throws DatiNonValidiException se codice, nome o edificio sono null o vuoti,
     *         oppure se capienza <= 0.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza)
            throws DatiNonValidiException {
        throw new UnsupportedOperationException();
    }

    /** @brief Restituisce il codice dell'aula, in maiuscolo. */
    public String getCodice() { return codice; }

    /** @brief Restituisce il nome dell'aula. */
    public String getNome() { return nome; }

    /** @brief Restituisce l'edificio dell'aula. */
    public String getEdificio() { return edificio; }

    /** @brief Restituisce il piano dell'aula. */
    public int getPiano() { return piano; }

    /** @brief Restituisce la capienza dell'aula. */
    public int getCapienza() { return capienza; }

    /**
     * @brief Due aule sono uguali se hanno lo stesso codice (ED1.2).
     */
    @Override
    public boolean equals(Object other) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Hash coerente con equals(),  calcolato sul codice.
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Ordinamento naturale codice (FI1.5).
     */
    @Override
    public int compareTo(Aula other) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Restituisce "codice - nome", usato negli elenchi a scelta della GUI.
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException();
    }
}
