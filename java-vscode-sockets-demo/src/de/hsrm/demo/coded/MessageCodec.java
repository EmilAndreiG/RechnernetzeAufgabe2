package de.hsrm.demo.coded;

public class MessageCodec {

    // Text -> Msg (decode)
    public static Msg decode(String s) {
        if (s == null || s.isEmpty()) {
            System.out.println("[DECODE] Eingabe leer oder null");
            return null;
        }

        String[] parts = s.split(" ");

        if (parts.length == 1) {
            Msg msg = new Msg(parts[0]);
            System.out.println("[DECODE] -> " + msg);
            return msg;
        } else if (parts.length == 2) {
            try {
                double number = Double.parseDouble(parts[1]);
                Msg msg = new Msg(parts[0], number);
                System.out.println("[DECODE] -> " + msg);
                return msg;
            } catch (NumberFormatException e) {
                System.out.println("[DECODE] Ungültige Zahl: " + parts[1]);
                return null;
            }
        } else {
            System.out.println("[DECODE] Zu viele Teile: " + s);
            return null;
        }
    }

    // Msg -> Text (encode)
    public static String encode(Msg msg) {
        if (msg == null || msg.befehl == null) {
            System.out.println("[ENCODE] Ungültige Msg (null)");
            return null;
        }
        if (msg.nummer == null) {
            String res = msg.befehl;
            System.out.println("[ENCODE] -> " + res);
            return res;
        }

        String numStr = Double.toString(msg.nummer);
        if (numStr.endsWith(".0")) {
            numStr = numStr.substring(0, numStr.length() - 2);
        }

        String res = msg.befehl + " " + numStr;
        System.out.println("[ENCODE] -> " + res);
        return res;
    }
}