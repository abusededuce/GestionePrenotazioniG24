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

    private static final String ERRORE_CODICE = "Il codice è obbligatorio.";
    private static final String ERRORE_NOME = "Il nome è obbligatorio.";
    private static final String ERRORE_EDIFICIO = "L'edificio è obbligatorio.";
    private static final String ERRORE_CAPIENZA = "La capienza deve essere un numero intero maggiore di zero.";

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
        StringBuilder errori = new StringBuilder();
        if (isVuoto(codice)) {
            errori.append(ERRORE_CODICE).append('\n');
        }
        if (isVuoto(nome)) {
            errori.append(ERRORE_NOME).append('\n');
        }
        if (isVuoto(edificio)) {
            errori.append(ERRORE_EDIFICIO).append('\n');
        }
        if (capienza <= 0) {
            errori.append(ERRORE_CAPIENZA).append('\n');
        }
        if (errori.length() > 0) {
            throw new DatiNonValidiException(errori.toString().trim());
        }
        this.codice = codice.trim().toUpperCase();
        this.nome = nome.trim();
        this.edificio = edificio.trim();
        this.piano = piano;
        this.capienza = capienza;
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
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Aula aula = (Aula) other;
        return codice.equals(aula.codice);
    }

    /**
     * @brief Hash coerente con equals(),  calcolato sul codice.
     */
    @Override
    public int hashCode() {
        return codice.hashCode();
    }

    /**
     * @brief Ordinamento naturale codice (FI1.5).
     */
    @Override
    public int compareTo(Aula other) {
        return codice.compareTo(other.codice);
    }

    /**
     * @brief Restituisce "codice - nome", usato negli elenchi a scelta della GUI.
     */
    @Override
    public String toString() {
        return codice + " - " + nome;
    }

    private static boolean isVuoto(String testo) {
        return testo == null || testo.trim().isEmpty();
    }
}
