/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.gui;

import edu.avo.peerwithserver.chat.Client;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author palma
 */
public class Main {

    public static void main(String[] args) {
        Client client = new Client("127.0.0.1", 60000, "LEFT");
        Map<String,String> errors=new HashMap<>();
        errors.put("1", "Inviato comando sconosciuto");
        errors.put("2", "Inviato comando con numero di parametri errato");
        errors.put("3", "Il nick scelto è già presente");
        errors.put("4", "Utente inesistente");
        errors.put("5", "Ricevuto comando sconosciuto");
        errors.put("6", "Ricevuto comando con numero di parametri errato");
        errors.put("7", "Ricevuto messaggio d'errore non decifrabile");
        View view = new View(client.getIdentifier(),errors);
        client.setProtocolHandler(view);
    }
}
