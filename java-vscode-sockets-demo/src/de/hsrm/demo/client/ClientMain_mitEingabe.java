package de.hsrm.demo.client;

import de.hsrm.demo.coded.MessageCodec;
import de.hsrm.demo.coded.Msg;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClientMain_mitEingabe {

    public static void main(String[] args) {
        String host = "localhost";
        int port = 5001;

        System.out.println("[CLIENT] Starte Geldautomat-Client ...");
        System.out.println("Verbinde zu " + host + ":" + port + " ...");

        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(
                     new java.io.OutputStreamWriter(socket.getOutputStream(), java.nio.charset.StandardCharsets.UTF_8), true);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {

            Scanner scanner = new Scanner(System.in);

            System.out.println("[CLIENT] Verbunden mit Server " + socket.getRemoteSocketAddress());

            System.out.println("\n=== Willkommen beim Geldautomaten-Client ===");
            System.out.println("So funktionieren die Eingaben:");
            System.out.println("• Karte einführen:       Karte_Nr <Kartennummer>  (z. B. Karte_Nr 1111100)");
            System.out.println("• PIN eingeben:          PIN <vierstellige Zahl>  (z. B. PIN 1234)");
            System.out.println("• Kontostand abfragen:   BALANCE");
            System.out.println("• Geld abheben:          ABHEBUNG <Betrag>        (z. B. ABHEBUNG 200)");
            System.out.println("• Beenden:               EXIT");
           

                System.out.println("\n[INFO] Es sind aktuell nur diese 3 Karten im System registriert:");
                System.out.println("       Karte 1111100 → PIN 1234 → Kontostand 7000");
                System.out.println("       Karte 2222200 → PIN 4321 → Kontostand 2000");
                System.out.println("       Karte 3333300 → PIN 1111 → Kontostand 50");
                System.out.println("       (Weitere Karten müssten im Code manuell in der Liste 'karten' hinzugefügt werden.)\n");



            while (true) {
                System.out.print("Eingabe > ");
                String eingabe = scanner.nextLine();
                if (eingabe == null) break;
                eingabe = eingabe.trim();
                if (eingabe.isEmpty()) continue;

                // Text -> Msg
                Msg msg = MessageCodec.decode(eingabe);
                if (msg == null) {
                    System.out.println("[CLIENT] ⚠️ Ungültige Eingabe. Bitte halte dich an das Format!");
                    continue;
                }

                // Msg -> Text und senden
                String wire = MessageCodec.encode(msg);
                System.out.println("[CLIENT] Sende: " + wire);
                out.println(wire);

                // Antwort lesen
                String reply = in.readLine();
                if (reply == null) {
                    System.out.println("[CLIENT] Server hat die Verbindung beendet.");
                    break;
                }
                System.out.println("[CLIENT] Roh empfangen: " + reply);

                // Antwort dekodieren
                Msg replyMsg = MessageCodec.decode(reply);
                if (replyMsg != null) {
                    String numStr = (replyMsg.nummer == null) ? "" :
                            (" " + (replyMsg.nummer % 1 == 0
                                    ? String.valueOf(replyMsg.nummer.longValue())
                                    : String.valueOf(replyMsg.nummer)));
                    System.out.println("[CLIENT] Dekodiert: " + replyMsg.befehl + numStr);

                    if ("BYE".equalsIgnoreCase(replyMsg.befehl)) {
                        System.out.println("[CLIENT] Sitzung beendet. Auf Wiedersehen!");
                        break;
                    }
                } else {
                    System.out.println("[CLIENT] Antwort konnte nicht dekodiert werden.");
                }
            }

        } catch (java.net.ConnectException ce) {
            System.out.println("[CLIENT] Es konnte keine Verbindung zum Server aufgebaut werden.");
            System.out.println("[CLIENT] Ursache: Kein Server auf " + host + ":" + port + " erreichbar.");
            System.out.println("[CLIENT] Der Geldautomat ist vorübergehend außer Betrieb.");
        } catch (IOException e) {
            System.out.println("[CLIENT] Allgemeiner Verbindungsfehler: " + e.getMessage());
            System.out.println("[CLIENT] Der Geldautomat wird beendet.");
        }
    }
}