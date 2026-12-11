/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver.miniwebserver;

import edu.avo.tcpiolibrary.MyReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

/**
 *
 * @author palma
 */
public class Server {

    public Server(Socket socket) {

        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            CommandConsumer app = new App(socket.getOutputStream());
            ReaderProtocolManager rpm = new ReaderProtocolManager(app);
            MyReader reader = new MyReader(in, rpm, "");
            reader.start();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

    }

}
