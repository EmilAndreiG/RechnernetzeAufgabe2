package de.hsrm.demo.coded.messages;

import de.hsrm.demo.coded.Message;

public class ByeMessage implements Message {
    public static final String TYPE = "BYE";

    @Override
    public String encodePayload() {
        return TYPE;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    public static ByeMessage decode(String[] parts) {
        if (parts.length != 1) {
            throw new IllegalArgumentException("Ungueltiges Format fuer " + TYPE);
        }
        return new ByeMessage();
    }
}
