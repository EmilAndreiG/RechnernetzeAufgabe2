package de.hsrm.demo.server;

import de.hsrm.demo.coded.Karte;
import de.hsrm.demo.coded.MessageCodec;
import de.hsrm.demo.coded.Msg;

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

                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("\n[SERVER] Roh empfangen: " + line);
                    Msg req = MessageCodec.decode(line);
                    if (req == null) {
                        out.println(MessageCodec.encode(new Msg("ERROR")));
                        continue;
                    }

                    if ("EXIT".equalsIgnoreCase(req.befehl)) {
                        out.println(MessageCodec.encode(new Msg("BYE")));
                        System.out.println("[SERVER] EXIT erhalten – Verbindung wird beendet.");
                        break;
                    }

                    Msg resp;

                    switch (req.befehl) {
                        case "Karte_Nr": {
                            aktiveKarte = null;
                            if (req.nummer != null) {
                                int nr = req.nummer.intValue();
                                for (Karte k : karten) {
                                    if (k.getKartenNummer() == nr) {
                                        aktiveKarte = k;
                                        break;
                                    }
                                }
                            }
                            resp = (aktiveKarte != null) ? new Msg("KARTE_OK") : new Msg("KARTE_NOK");
                            break;
                        }

                        case "PIN": {
                            if (aktiveKarte == null) {
                                resp = new Msg("KEINE_KARTE");
                            } else if (req.nummer != null && aktiveKarte.getPin() == req.nummer.intValue()) {
                                resp = new Msg("PIN_OK");
                            } else {
                                resp = new Msg("PIN_NOK");
                            }
                            break;
                        }

                        case "BALANCE": {
                            if (aktiveKarte == null) {
                                resp = new Msg("KEINE_KARTE");
                            } else {
                                resp = new Msg("BALANCE_OK", aktiveKarte.getBalance());
                            }
                            break;
                        }

                        case "ABHEBUNG": {
                            if (aktiveKarte == null) {
                                resp = new Msg("KEINE_KARTE");
                            } else if (req.nummer == null || req.nummer <= 0) {
                                resp = new Msg("ABHEBUNG_NOK");
                            } else if (req.nummer.intValue() <= aktiveKarte.getBalance()) {
                                int neuerStand = aktiveKarte.getBalance() - req.nummer.intValue();
                                aktiveKarte.setBalance(neuerStand);
                                resp = new Msg("ABHEBUNG_OK", req.nummer);
                                System.out.println("[SERVER] Neuer Kontostand der Karte " + aktiveKarte.getKartenNummer() + ": " + neuerStand);
                            } else {
                                resp = new Msg("ABHEBUNG_NOK");
                            }
                            break;
                        }

                        default:
                            resp = new Msg("ERROR");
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