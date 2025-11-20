package de.hsrm.demo.coded.messages;

import de.hsrm.demo.coded.Message;

public class ErrorMessage implements Message {
    public static final String TYPE = "ERROR";

    private final String reason;

    public ErrorMessage(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String encodePayload() {
        return reason == null || reason.isEmpty()
                ? TYPE
                : TYPE + " " + reason;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    public static ErrorMessage decode(String[] parts) {
        if (parts.length <= 1) {
            return new ErrorMessage("");
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < parts.length; i++) {
            if (i > 1) sb.append(' ');
            sb.append(parts[i]);
        }
        return new ErrorMessage(sb.toString());
    }
}
