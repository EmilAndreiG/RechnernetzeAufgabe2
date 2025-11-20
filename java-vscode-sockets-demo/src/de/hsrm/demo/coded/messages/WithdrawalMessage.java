package de.hsrm.demo.coded.messages;

import de.hsrm.demo.coded.Message;

public class WithdrawalMessage implements Message {
    public static final String TYPE = "ABHEBUNG";

    private final double amount;

    public WithdrawalMessage(double amount) {
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String encodePayload() {
        return TYPE + " " + amount;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    public static WithdrawalMessage decode(String[] parts) {
        if (parts.length != 2) {
            throw new IllegalArgumentException("Ungueltiges Format fuer " + TYPE);
        }
        double a = Double.parseDouble(parts[1]);
        return new WithdrawalMessage(a);
    }
}
