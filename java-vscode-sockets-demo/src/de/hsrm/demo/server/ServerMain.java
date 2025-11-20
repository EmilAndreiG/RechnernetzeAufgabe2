package de.hsrm.demo.server;

import de.hsrm.demo.coded.Karte;
import de.hsrm.demo.coded.MessageCodec;
import de.hsrm.demo.coded.Message;
import de.hsrm.demo.coded.messages.*;


import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ServerMain {

    public static final int PORT = 5001;

    public static void main(String[] args) {
        System.out.println("Server startet auf Port " + PORT + " ...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Warte auf Verbindung...");

            try (Socket clientSocket = serverSocket.accept();
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(clientSocket.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(
                         new OutputStreamWriter(clientSocket.getOutputStream(), java.nio.charset.StandardCharsets.UTF_8), true)) {

                System.out.println("Client verbunden: " + clientSocket.getRemoteSocketAddress());

                // Karten-Datenbank
                List<Karte> karten = new ArrayList<>();
                karten.add(new Karte(1111100, 1234, 7000));
                karten.add(new Karte(2222200, 4321, 2000));
                karten.add(new Karte(3333300, 1111, 50));

                System.out.println("\n[INFO] Gültige Karten im System:");
                System.out.println("       1111100 (PIN 1234, Balance 7000)");
                System.out.println("       2222200 (PIN 4321, Balance 2000)");
                System.out.println("       3333300 (PIN 1111, Balance 50)");
                System.out.println("       (Weitere Karten: in der Liste 'karten' hinzufügen.)\n");

                // aktuell eingesteckte Karte
                Karte aktiveKarte = null;
                boolean pinOk = false;

                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("\n[SERVER] Roh empfangen: " + line);
                    Message req = MessageCodec.decode(line);
                    if (req == null) {
                        out.println(MessageCodec.encode(new ErrorMessage("Ungueltige Nachricht")));
                        continue;
                    }

                    if ("EXIT".equalsIgnoreCase(req.getType())) {
                        out.println(MessageCodec.encode(new ByeMessage()));
                        System.out.println("[SERVER] EXIT erhalten – Verbindung wird beendet.");
                        break;
                    }


                    Message resp;

                    switch (req.getType()) {
                        case CardNumberMessage.TYPE: {
                            CardNumberMessage cm = (CardNumberMessage) req;
                            aktiveKarte = null;
                            pinOk = false;
                            int nr = cm.getCardNumber();
                            for (Karte k : karten) {
                                if (k.getKartenNummer() == nr) {
                                    aktiveKarte = k;
                                    break;
                                }
                            }
                            resp = (aktiveKarte != null)
                                    ? new SimpleTextMessage("KARTE_OK")
                                    : new SimpleTextMessage("KARTE_NOK");
                            break;
                        }

                        case PinMessage.TYPE: {
                            PinMessage pm = (PinMessage) req;
                            if (aktiveKarte == null) {
                                pinOk = false;
                                resp = new SimpleTextMessage("KEINE_KARTE");
                            } else if (aktiveKarte.getPin() == pm.getPin()) {
                                pinOk = true;  // NEU: PIN wurde erfolgreich geprüft
                                resp = new SimpleTextMessage("PIN_OK");
                            } else {
                                pinOk = false; // NEU: falsche PIN -> nicht eingeloggt
                                resp = new SimpleTextMessage("PIN_NOK");
                            }
                            break;
                        }

                        case "BALANCE": {
                            if (aktiveKarte == null) {
                                resp = new SimpleTextMessage("KEINE_KARTE");
                            } else if (!pinOk) {
                                // Karte ist drin, aber PIN wurde (noch) nicht korrekt eingegeben
                                resp = new SimpleTextMessage("PIN_NOK");
                            } else {
                                resp = new SimpleNumberMessage("BALANCE_OK", aktiveKarte.getBalance());
                            }
                            break;
                        }
                        case WithdrawalMessage.TYPE: {
                            WithdrawalMessage wm = (WithdrawalMessage) req;
                            if (aktiveKarte == null) {
                                resp = new SimpleTextMessage("KEINE_KARTE");
                            } else if (!pinOk) {
                                // Karte da, PIN nicht (mehr) gültig
                                resp = new SimpleTextMessage("PIN_NOK");
                            } else if (wm.getAmount() <= 0) {
                                resp = new SimpleTextMessage("ABHEBUNG_NOK");
                            } else if (wm.getAmount() <= aktiveKarte.getBalance()) {
                                int neuerStand = (int) (aktiveKarte.getBalance() - wm.getAmount());
                                aktiveKarte.setBalance(neuerStand);
                                resp = new SimpleNumberMessage("ABHEBUNG_OK", wm.getAmount());
                            } else {
                                resp = new SimpleTextMessage("ABHEBUNG_NOK");
                            }
                            break;
                        }


                        default:
                            resp = new ErrorMessage("Unbekannter Befehl: " + req.getType());
                    }

                    String wire = MessageCodec.encode(resp);
                    out.println(wire);
                    System.out.println("[SERVER] Gesendet: " + wire);
                }

                System.out.println("Server beendet Verbindung und fährt runter.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}