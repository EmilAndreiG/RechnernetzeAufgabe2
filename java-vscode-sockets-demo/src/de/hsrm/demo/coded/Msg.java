package de.hsrm.demo.coded;

public class Msg {
    public String befehl;
    public Double nummer; // kann null sein

    // Befehle MIT Zahl
    public Msg(String befehl, double nummer) {
        this.befehl = befehl;
        this.nummer = nummer;
    }

    // Befehle OHNE Zahl
    public Msg(String befehl) {
        this.befehl = befehl;
        this.nummer = null;
    }

    @Override
    public String toString() {
        return "Msg{befehl='" + befehl + "', nummer=" + nummer + "}";
    }
}

// "Karte_Nr 111110" -> Msg Objekt -> KarteNR 10011 