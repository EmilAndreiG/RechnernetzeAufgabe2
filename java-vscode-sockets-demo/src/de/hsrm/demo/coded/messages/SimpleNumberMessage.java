package de.hsrm.demo.coded.messages;

import de.hsrm.demo.coded.Message;

/**
 * Nachricht mit einem Zahlenwert, z.B. "BALANCE_OK 7000.0" oder "ABHEBUNG_OK 200.0".
 */
public class SimpleNumberMessage implements Message {

    private final String type;
    private final double value;

    public SimpleNumberMessage(String type, double value) {
        this.type = type;
        this.value = value;
    }

    @Override
    public String encodePayload() {
        return type + " " + value;
    }

    @Override
    public String getType() {
        return type;
    }

    public double getValue() {
        return value;
    }
}
