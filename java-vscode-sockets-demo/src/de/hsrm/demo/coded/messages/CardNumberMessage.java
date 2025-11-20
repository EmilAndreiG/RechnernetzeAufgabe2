package de.hsrm.demo.coded.messages;

import de.hsrm.demo.coded.Message;

public class CardNumberMessage implements Message {
    public static final String TYPE = "Karte_Nr";

    private final int cardNumber;

    public CardNumberMessage(int cardNumber) {
        this.cardNumber = cardNumber;
    }

    public int getCardNumber() {
        return cardNumber;
    }

    @Override
    public String encodePayload() {
        return TYPE + " " + cardNumber;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    // wird vom Codec benutzt
    public static CardNumberMessage decode(String[] parts) {
        if (parts.length != 2) {
            throw new IllegalArgumentException("Ungueltiges Format fuer " + TYPE);
        }
        int nr = Integer.parseInt(parts[1]);
        return new CardNumberMessage(nr);
    }
}
