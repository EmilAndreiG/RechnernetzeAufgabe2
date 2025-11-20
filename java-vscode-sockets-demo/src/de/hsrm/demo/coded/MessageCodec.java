package de.hsrm.demo.coded;

import de.hsrm.demo.coded.messages.*;

public class MessageCodec {

    public static Message decode(String s) {
        if (s == null) {
            System.out.println("[DECODE] Eingabe null");
            return null;
        }
        s = s.trim();
        if (s.isEmpty()) {
            System.out.println("[DECODE] Eingabe leer");
            return null;
        }

        String[] parts = s.split(" +");
        String type = parts[0];

        try {
            switch (type) {
                // ====== CLIENT-REQUESTS ======
                case CardNumberMessage.TYPE:           // "Karte_Nr <nr>"
                    return CardNumberMessage.decode(parts);

                case PinMessage.TYPE:                  // "PIN <pin>"
                    return PinMessage.decode(parts);

                case WithdrawalMessage.TYPE:           // "ABHEBUNG <betrag>"
                    return WithdrawalMessage.decode(parts);

                case "BALANCE":                        // "BALANCE"
                    return new SimpleTextMessage("BALANCE");

                case "EXIT":                           // "EXIT"
                    return new SimpleTextMessage("EXIT");

                // ====== SERVER-RESPONSES (ohne Zahl) ======
                case "KARTE_OK":
                case "KARTE_NOK":
                case "PIN_OK":
                case "PIN_NOK":
                case "KEINE_KARTE":
                case "ABHEBUNG_NOK":
                    return new SimpleTextMessage(type);

                // ====== SERVER-RESPONSES (mit Zahl) ======
                case "BALANCE_OK": {                   // "BALANCE_OK 7000.0"
                    if (parts.length != 2) {
                        throw new IllegalArgumentException("BALANCE_OK erwartet genau 1 Zahl");
                    }
                    double val = Double.parseDouble(parts[1]);
                    return new SimpleNumberMessage("BALANCE_OK", val);
                }

                case "ABHEBUNG_OK": {                  // "ABHEBUNG_OK 200.0"
                    if (parts.length != 2) {
                        throw new IllegalArgumentException("ABHEBUNG_OK erwartet genau 1 Zahl");
                    }
                    double val = Double.parseDouble(parts[1]);
                    return new SimpleNumberMessage("ABHEBUNG_OK", val);
                }

                // ====== BYE / ERROR ======
                case ByeMessage.TYPE:                  // "BYE"
                    return ByeMessage.decode(parts);

                case ErrorMessage.TYPE:                // "ERROR ..."
                    return ErrorMessage.decode(parts);

                default:
                    System.out.println("[DECODE] Unbekannter Typ: " + type);
                    return null;
            }
        } catch (Exception e) {
            System.out.println("[DECODE] Fehler beim Dekodieren von '" + s + "': " + e.getMessage());
            return null;
        }
    }

    // Message -> Text (encode)
    public static String encode(Message msg) {
        if (msg == null) {
            System.out.println("[ENCODE] msg == null");
            return null;
        }
        String res = msg.encodePayload();
        System.out.println("[ENCODE] -> " + res + " (Laenge: " + msg.getLength() + ")");
        return res;
    }
}
