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

public class Server_archivio {
    public static void main(String[] args) throws IOException {
      
        ServerSocket ss = new ServerSocket(3000);
        System.out.println("server (Tappa 3) in ascolto..\n");
        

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
                            String mimeType = "";

                            if (nomeRichiesto.contains(".")) {
                                if (nomeRichiesto.endsWith(".txt") && nomeRichiesto.length() > 4) {
                                    mimeType = "text/plain";
                                } else if (nomeRichiesto.endsWith(".md") && nomeRichiesto.length() > 3) {
                                    mimeType = "text/markdown";
                                } else if (nomeRichiesto.endsWith(".csv") && nomeRichiesto.length() > 4) {
                                    mimeType = "text/csv";
                                } else if (nomeRichiesto.endsWith(".html") && nomeRichiesto.length() > 5) {
                                    mimeType = "text/html";
                                }

                                if (mimeType.isEmpty()) {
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
                                // Ricerca automatica per estensione in ordine di priorità
                                File fTxt = new File("documenti", nomeRichiesto + ".txt");
                                File fMd = new File("documenti", nomeRichiesto + ".md");
                                File fCsv = new File("documenti", nomeRichiesto + ".csv");
                                File fHtml = new File("documenti", nomeRichiesto + ".html");

                                if (fTxt.exists() && fTxt.isFile()) {
                                    fileTrovato = fTxt;
                                    mimeType = "text/plain";
                                } else if (fMd.exists() && fMd.isFile()) {
                                    fileTrovato = fMd;
                                    mimeType = "text/markdown";
                                } else if (fCsv.exists() && fCsv.isFile()) {
                                    fileTrovato = fCsv;
                                    mimeType = "text/csv";
                                } else if (fHtml.exists() && fHtml.isFile()) {
                                    fileTrovato = fHtml;
                                    mimeType = "text/html";
                                } else {
                                    out.println("ERR NOTFOUND");
                                    out.println();
                                }
                            }

                            if (fileTrovato != null) {
                                try {
                                    BufferedReader leggiFile = new BufferedReader(new InputStreamReader(new FileInputStream(fileTrovato), StandardCharsets.UTF_8));
                                    out.println("OK FILE");
                                    out.println("Content-Type: " + mimeType + "; charset=utf-8");
                                    out.println("Content-Disposition: inline; filename=\"" + fileTrovato.getName() + "\"");
                                    out.println();

                                    String riga;
                                    while ((riga = leggiFile.readLine()) != null) {
                                        out.println(riga);
                                    }

                                    leggiFile.close();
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



