package com.example;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class Server_archivio {
    
        private static final String VERSIONE_PROTOCOLLO = "ARCH/1.0";

    public static void main(String[] args) throws IOException {
      
        ServerSocket ss = new ServerSocket(3000);
        System.out.println("server (Tappa 5) in ascolto..\n");
        

     while (true) {
            try {
                   Socket s = ss.accept();
                System.out.println("Client connesso!");
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);

                String richiesta = in.readLine();
                if (richiesta != null) {
                    System.out.println("Richiesta: " + richiesta);
                    String pulita = richiesta.trim();

                    if (pulita.isEmpty()) {
                        inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "Richiesta vuota.");
                    } else {
                        String[] parti = pulita.split("\\s+");

                        // 1. Parti diverse da tre -> 400 Bad Request
                        if (parti.length != 3) {
                            inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "La richiesta deve avere tre parti: COMANDO /risorsa ARCH/1.0.");
                        } else {
                            String comando = parti[0];
                            String risorsa = parti[1];
                            String versione = parti[2];

                            // 2. Risorsa che non inizia con / -> 400 Bad Request
                            if (!risorsa.startsWith("/")) {
                                inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "La risorsa deve iniziare con '/'.");
                            }
                            // 3. Versione che non inizia con ARCH/ -> 400 Bad Request
                            else if (!versione.startsWith("ARCH/")) {
                                inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "Versione del protocollo malformata.");
                            }
                            // 4. Versione ARCH/ diversa da ARCH/1.0 -> 505 Version Not Supported
                            else if (!versione.equals(VERSIONE_PROTOCOLLO)) {
                                inviaRisposta(out, 505, "Version Not Supported", "text/plain; charset=utf-8", "Versione " + versione + " non supportata. Usare " + VERSIONE_PROTOCOLLO + ".");
                            }
                            // 5. Comando diverso da LEGGI -> 501 Not Implemented
                            else if (!comando.equals("LEGGI")) {
                                inviaRisposta(out, 501, "Not Implemented", "text/plain; charset=utf-8", "Comando \"" + comando + "\" non supportato.");
                            }
                            // 6. Controllo del nome della tappa 2 applicato alla risorsa senza la / iniziale
                            else {
                                String nomeRichiesto = risorsa.substring(1);

                                if (!nomeRichiesto.isEmpty() && !nomeRichiesto.contains(" ") && !nomeRichiesto.contains("/") && !nomeRichiesto.contains("\\") && !nomeRichiesto.contains("..")) {
                                    File fileTrovato = null;
                                    String tipoMime = "";

                                    if (nomeRichiesto.contains(".")) {
                                        if (nomeRichiesto.endsWith(".txt") && nomeRichiesto.length() > 4) {
                                            tipoMime = "text/plain; charset=utf-8";
                                        } else if (nomeRichiesto.endsWith(".md") && nomeRichiesto.length() > 3) {
                                            tipoMime = "text/markdown; charset=utf-8";
                                        } else if (nomeRichiesto.endsWith(".csv") && nomeRichiesto.length() > 4) {
                                            tipoMime = "text/csv; charset=utf-8";
                                        } else if (nomeRichiesto.endsWith(".html") && nomeRichiesto.length() > 5) {
                                            tipoMime = "text/html; charset=utf-8";
                                        }

                                        if (tipoMime.isEmpty()) {
                                            inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "Nome file o estensione non validi.");
                                        } else {
                                            File f = new File("documenti", nomeRichiesto);
                                            if (f.exists() && f.isFile()) {
                                                fileTrovato = f;
                                            } else {
                                                inviaRisposta(out, 404, "Not Found", "text/plain; charset=utf-8", "Il file \"" + nomeRichiesto + "\" non esiste.");
                                            }
                                        }
                                    } else {
                                        File fTxt = new File("documenti", nomeRichiesto + ".txt");
                                        File fMd = new File("documenti", nomeRichiesto + ".md");
                                        File fCsv = new File("documenti", nomeRichiesto + ".csv");
                                        File fHtml = new File("documenti", nomeRichiesto + ".html");

                                        if (fTxt.exists() && fTxt.isFile()) {
                                            fileTrovato = fTxt;
                                            tipoMime = "text/plain; charset=utf-8";
                                        } else if (fMd.exists() && fMd.isFile()) {
                                            fileTrovato = fMd;
                                            tipoMime = "text/markdown; charset=utf-8";
                                        } else if (fCsv.exists() && fCsv.isFile()) {
                                            fileTrovato = fCsv;
                                            tipoMime = "text/csv; charset=utf-8";
                                        } else if (fHtml.exists() && fHtml.isFile()) {
                                            fileTrovato = fHtml;
                                            tipoMime = "text/html; charset=utf-8";
                                        } else {
                                            inviaRisposta(out, 404, "Not Found", "text/plain; charset=utf-8", "Il file \"" + nomeRichiesto + "\" non esiste.");
                                        }
                                    }

                                    if (fileTrovato != null) {
                                        try {
                                            byte[] dati = Files.readAllBytes(fileTrovato.toPath());
                                            String contenuto = new String(dati, StandardCharsets.UTF_8);
                                            inviaRisposta(out, 200, "OK", tipoMime, contenuto);
                                        } catch (IOException e) {
                                            inviaRisposta(out, 500, "Internal Server Error", "text/plain; charset=utf-8", "Errore durante la lettura del file.");
                                        }
                                    }
                                } else {
                                    inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "Nome della risorsa non valido.");
                                }
                            }
                        }
                    }
                }

                s.close();
            } catch (IOException e) {
                System.out.println("Errore su una connessione: " + e.getMessage());
            }
        }
    }

    private static void inviaRisposta(PrintWriter out, int codice, String frase, String tipoMime, String contenuto) {
        byte[] bytes = contenuto.getBytes(StandardCharsets.UTF_8);
        out.println(VERSIONE_PROTOCOLLO + " " + codice + " " + frase);
        out.println("Content-Type: " + tipoMime);
        out.println("Content-Length: " + bytes.length);
        out.println();
        out.print(contenuto);
        out.flush();
    }
}



