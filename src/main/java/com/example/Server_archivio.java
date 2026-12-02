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
                        int primoSpazio = pulita.indexOf(" ");
                        String nomeRichiesto = "";
                        String comando;
                        if (primoSpazio == -1) {
                            comando = pulita;
                        } else {
                            comando = pulita.substring(0, primoSpazio);
                            nomeRichiesto = pulita.substring(primoSpazio).trim();
                        }

                        if (!comando.equals("LEGGI")) {
                            inviaRisposta(out, 501, "Not Implemented", "text/plain; charset=utf-8", "Comando \"" + comando + "\" non supportato.");
                        } else if (!nomeRichiesto.isEmpty() && !nomeRichiesto.contains(" ") && !nomeRichiesto.contains("/") && !nomeRichiesto.contains("\\") && !nomeRichiesto.contains("..")) {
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
                            inviaRisposta(out, 400, "Bad Request", "text/plain; charset=utf-8", "Sintassi della richiesta non valida.");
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
        out.println(codice + " " + frase);
        out.println("Content-Type: " + tipoMime);
        out.println("Content-Length: " + bytes.length);
        out.println();
        out.print(contenuto);
        out.flush();
    }
}



