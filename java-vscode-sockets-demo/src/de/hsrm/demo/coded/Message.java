package de.hsrm.demo.coded;

/**
 * Gemeinsame Basis für alle Nachrichtenarten.
 */
public interface Message {
    /**
     * reine Nutzlast (ohne [ENC]-Rahmen), z.B. "Karte_Nr 1111100"
     */
    String encodePayload();

    /**
     * Nachrichtentyp, z.B. "Karte_Nr", "PIN", "BALANCE_OK" ...
     */
    String getType();

    /**
     * Länge der Nutzlast – ist damit pro Nachrichtenformat individuell.
     */
    default int getLength() {
        return encodePayload().length();
    }
}
