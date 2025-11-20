package de.hsrm.demo.client;

import de.hsrm.demo.coded.MessageCodec;
import de.hsrm.demo.coded.Msg;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientMain {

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

            System.out.println("[CLIENT] Verbunden mit Server " + socket.getRemoteSocketAddress());

            String[] tests = {
                    "Karte_Nr 1111100",
                    "PIN 1234",
                    "BALANCE",
                    "ABHEBUNG 200",
                    "EXIT"
            };

            for (String t : tests) {
                System.out.println("\n[CLIENT] Rohbefehl: " + t);
                Msg msg = MessageCodec.decode(t);
                String wire = MessageCodec.encode(msg);

                System.out.println("[CLIENT] Sende encodet: " + wire);
                out.println(wire);

                String reply = in.readLine();
                if (reply == null) {
                    System.out.println("[CLIENT] Server hat Verbindung beendet.");
                    break;
                }

                System.out.println("[CLIENT] Roh empfangen: " + reply);
                Msg replyMsg = MessageCodec.decode(reply);

                if (replyMsg != null) {
                    String numStr = (replyMsg.nummer == null) ? "" :
                            (" " + (replyMsg.nummer % 1 == 0
                            ? String.valueOf(replyMsg.nummer.longValue())
                            : String.valueOf(replyMsg.nummer)));
                    System.out.println("[CLIENT] Dekodiert: " + replyMsg.befehl + numStr);
                } else {
                    System.out.println("[CLIENT] Ungültige Antwort empfangen.");
                }

                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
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