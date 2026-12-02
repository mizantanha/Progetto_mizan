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
        System.out.println("server (Tappa 4) in ascolto..\n");
        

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
                        out.println("ERR SYNTAX");
                        out.println();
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
                            out.println("ERR UNKNOWNCMD");
                            out.println();
                        } else if (!nomeRichiesto.isEmpty() && !nomeRichiesto.contains(" ") && !nomeRichiesto.contains("/") && !nomeRichiesto.contains("\\") && !nomeRichiesto.contains("..")) {
                            File fileTrovato = null;
                            String tipoMime = "";

                            if (nomeRichiesto.contains(".")) {
                                if (nomeRichiesto.endsWith(".txt") && nomeRichiesto.length() > 4) {
                                    tipoMime = "text/plain";
                                } else if (nomeRichiesto.endsWith(".md") && nomeRichiesto.length() > 3) {
                                    tipoMime = "text/markdown";
                                } else if (nomeRichiesto.endsWith(".csv") && nomeRichiesto.length() > 4) {
                                    tipoMime = "text/csv";
                                } else if (nomeRichiesto.endsWith(".html") && nomeRichiesto.length() > 5) {
                                    tipoMime = "text/html";
                                }

                                if (tipoMime.isEmpty()) {
                                    out.println("ERR SYNTAX");
                                    out.println();
                                } else {
                                    File f = new File("documenti", nomeRichiesto);
                                    if (f.exists() && f.isFile()) {
                                        fileTrovato = f;
                                    } else {
                                        out.println("ERR NOTFOUND");
                                        out.println();
                                    }
                                }
                            } else {
                                File fTxt = new File("documenti", nomeRichiesto + ".txt");
                                File fMd = new File("documenti", nomeRichiesto + ".md");
                                File fCsv = new File("documenti", nomeRichiesto + ".csv");
                                File fHtml = new File("documenti", nomeRichiesto + ".html");

                                if (fTxt.exists() && fTxt.isFile()) {
                                    fileTrovato = fTxt;
                                    tipoMime = "text/plain";
                                } else if (fMd.exists() && fMd.isFile()) {
                                    fileTrovato = fMd;
                                    tipoMime = "text/markdown";
                                } else if (fCsv.exists() && fCsv.isFile()) {
                                    fileTrovato = fCsv;
                                    tipoMime = "text/csv";
                                } else if (fHtml.exists() && fHtml.isFile()) {
                                    fileTrovato = fHtml;
                                    tipoMime = "text/html";
                                } else {
                                    out.println("ERR NOTFOUND");
                                    out.println();
                                }
                            }

                            if (fileTrovato != null) {
                                try {
                                    // Legge l'intero file in memoria prima di inviare lo stato
                                    byte[] dati = Files.readAllBytes(fileTrovato.toPath());
                                    String contenuto = new String(dati, StandardCharsets.UTF_8);

                                    out.println("OK FILE");
                                    out.println("Content-Type: " + tipoMime);
                                    out.println("Content-Length: " + dati.length);
                                    out.println();
                                    out.print(contenuto);
                                    out.flush(); // Obbligatorio dopo print()!
                                } catch (IOException e) {
                                    out.println("ERR READ");
                                    out.println();
                                }
                            }
                        } else {
                            out.println("ERR SYNTAX");
                            out.println();
                        }
                    }
                }

                s.close();
            } catch (IOException e) {
                System.out.println("Errore su una connessione: " + e.getMessage());
            }
        }
    }
}



