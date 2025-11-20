package de.hsrm.demo.coded.messages;

import de.hsrm.demo.coded.Message;

/**
 * Nachricht ohne Zahl, z.B. "KARTE_OK", "PIN_NOK", "KEINE_KARTE".
 */
public class SimpleTextMessage implements Message {

    private final String type;

    public SimpleTextMessage(String type) {
        this.type = type;
    }

    @Override
    public String encodePayload() {
        return type;
    }

    @Override
    public String getType() {
        return type;
    }
}
