package it.unisa.diem.softeng.model;

/**
 * @brief Tipi di attività ammessi per una prenotazione (ED3.3).
 */
public enum TipoAttivita {

    
    LEZIONE("Lezione"),
    
    ESAME("Esame"),
    
    SEMINARIO("Seminario"),
    
    ALTRO("Altro");

    private final String etichetta;

    /** @brief Associa al tipo il nome mostrato all'Operatore. */
    TipoAttivita(String etichetta) {
        this.etichetta = etichetta;
    }

    /**
     * @brief Restituisce il nome del tipo come lo vede l'Operatore.
     */
    public String getEtichetta() { return etichetta; }

    /**
     * @brief Restituisce l'etichetta, usata negli elenchi a scelta della GUI.
     */
    @Override
    public String toString() { return etichetta; }
}
