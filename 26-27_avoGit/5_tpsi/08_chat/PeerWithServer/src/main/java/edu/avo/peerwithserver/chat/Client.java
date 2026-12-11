/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerwithserver.chat;

import edu.avo.tcpiolibrary.MyReader;
import edu.avo.tcpiolibrary.MySender;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 *
 * @author palma
 */
public class Client {

    private BufferedReader in;
    private String toClose;
    private SenderProtocolManager sender;
    private String identifier;

    public Client(String address, int port, String toClose) {
        this.toClose = toClose;
        try {
            Socket socket = new Socket(address, port);
            PrintWriter out = new PrintWriter(socket.getOutputStream());
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            sender = new SenderProtocolManager(new MySender(out));
            identifier = socket.getLocalPort() + "@" + socket.getLocalAddress().getHostAddress();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    public void setProtocolHandler(ProtocolHandler handler) {
        handler.setSender(sender);
        ReaderProtocolManager rpm = new ReaderProtocolManager(handler);
        MyReader reader = new MyReader(in, rpm, toClose);
        reader.start();
    }

    public String getIdentifier() {
        return identifier;
    }
}
