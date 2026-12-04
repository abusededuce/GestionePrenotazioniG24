package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import java.io.Serializable;

/**
 * @brief Docente responsabile delle prenotazioni (ED2.1).
 *
 * Come Aula, la classe è immutabile: la modifica di nome e cognome (FI2.2)
 * crea un nuovo oggetto con la stessa e-mail.
 *
 * @invariant email, nome e cognome non sono null né vuoti (ED2.1).
 * @invariant email è in minuscolo e termina con DOMINIO_EMAIL (ED2.2, ED2.3).
 */
public class Docente implements Comparable<Docente>, Serializable {

    public static final String DOMINIO_EMAIL = "@unisa.it";

    private static final long serialVersionUID = 1L;

    private final String email;
    private final String nome;
    private final String cognome;

    /**
     * @brief Crea un docente controllando tutti i vincoli sui dati.
     *
     * @param[in] email e-mail istituzionale; spazi iniziali e finali tolti, convertita in minuscolo.
     * @param[in] nome nome del docente.
     * @param[in] cognome cognome del docente.
     *
     * @post getEmail().equals(email.trim().toLowerCase())
     *
     * @throws DatiNonValidiException se un campo è null o vuoto, oppure se l'e-mail
     *         non ha la forma parte-locale@unisa.it con parte locale senza spazi.
     */
    public Docente(String email, String nome, String cognome) throws DatiNonValidiException {
        throw new UnsupportedOperationException();
    }

    /** @brief Restituisce l'e-mail del docente, in minuscolo. */
    public String getEmail() { return email; }

    /** @brief Restituisce il nome del docente. */
    public String getNome() { return nome; }

    /** @brief Restituisce il cognome del docente. */
    public String getCognome() { return cognome; }

    /**
     * @brief Due docenti sono uguali se hanno la stessa e-mail (ED2.2).
     */
    @Override
    public boolean equals(Object other) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Hash coerente con equals(), calcolato sull'e-mail.
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Ordinamento  per cognome, poi nome (senza distinguere maiuscole), poi e-mail (FI2.5).
     */
    @Override
    public int compareTo(Docente other) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Restituisce "Cognome Nome (email)", usato negli elenchi a scelta della GUI.
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException();
    }
}
