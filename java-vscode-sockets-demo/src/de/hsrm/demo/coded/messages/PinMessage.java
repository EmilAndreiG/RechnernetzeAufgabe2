package de.hsrm.demo.coded.messages;

import de.hsrm.demo.coded.Message;

public class PinMessage implements Message {
    public static final String TYPE = "PIN";

    private final int pin;

    public PinMessage(int pin) {
        this.pin = pin;
    }

    public int getPin() {
        return pin;
    }

    @Override
    public String encodePayload() {
        return TYPE + " " + pin;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    public static PinMessage decode(String[] parts) {
        if (parts.length != 2) {
            throw new IllegalArgumentException("Ungueltiges Format fuer " + TYPE);
        }
        int p = Integer.parseInt(parts[1]);
        return new PinMessage(p);
    }
}
