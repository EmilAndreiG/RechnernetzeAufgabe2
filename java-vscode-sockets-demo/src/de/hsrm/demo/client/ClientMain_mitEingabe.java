package de.hsrm.demo.client;

import de.hsrm.demo.coded.Message;
import de.hsrm.demo.coded.MessageCodec;
import de.hsrm.demo.coded.messages.*;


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
                Message msg = MessageCodec.decode(eingabe);
                if (msg == null) {
                    System.out.println("[CLIENT] ⚠️ Ungültige Eingabe. Bitte halte dich an das Format!");
                    continue;
                }

                // Msg -> Text und senden
                String wire = MessageCodec.encode(msg);
                if (wire == null) {
                    System.out.println("[CLIENT] ⚠️ Nachricht konnte nicht encodiert werden.");
                    continue;
                }
                System.out.println("[CLIENT] Sende: " + wire + " (Typ: " + msg.getType() + ")");
                out.println(wire);

                // Antwort lesen
                String reply = in.readLine();
                if (reply == null) {
                    System.out.println("[CLIENT] Server hat die Verbindung beendet.");
                    break;
                }
                System.out.println("[CLIENT] Roh empfangen: " + reply);

                // Antwort dekodieren
                Message replyMsg = MessageCodec.decode(reply);
                if (replyMsg != null) {
                    System.out.print("[CLIENT] Dekodiert: Typ=" + replyMsg.getType());

                    if (replyMsg instanceof SimpleNumberMessage) {
                        SimpleNumberMessage nm = (SimpleNumberMessage) replyMsg;
                        System.out.println(", Wert=" + nm.getValue());
                    } else if (replyMsg instanceof ErrorMessage) {
                        System.out.println(", Fehler=" + ((ErrorMessage) replyMsg).getReason());
                    } else {
                        System.out.println(", Laenge=" + replyMsg.getLength());
                    }

                    // Beispiel-Reaktionen:
                    switch (replyMsg.getType()) {
                        case "KARTE_OK":
                            System.out.println("[CLIENT] Karte akzeptiert.");
                            break;
                        case "KARTE_NOK":
                            System.out.println("[CLIENT] Karte unbekannt oder fehlerhaft.");
                            break;
                        case "PIN_OK":
                            System.out.println("[CLIENT] PIN korrekt, Zugriff erlaubt.");
                            break;
                        case "PIN_NOK":
                            System.out.println("[CLIENT] Falsche PIN.");
                            break;
                        case "KEINE_KARTE":
                            System.out.println("[CLIENT] Bitte zuerst eine Karte einführen.");
                            break;
                        case "BALANCE_OK":
                            // wurde oben als SimpleNumberMessage abgefangen
                            break;
                        case "ABHEBUNG_OK":
                            System.out.println("[CLIENT] Abhebung erfolgreich.");
                            break;
                        case "ABHEBUNG_NOK":
                            System.out.println("[CLIENT] Abhebung nicht möglich (zu wenig Guthaben oder ungültiger Betrag).");
                            break;
                        case "BYE":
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