/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver;

import edu.avo.tcpiolibrary.MyReader;
import edu.avo.tcpiolibrary.MySender;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Map;

/**
 *
 * @author palma
 */
public class Server {

    public Server(Socket socket, Map<String, SenderProtocolManager> map,String toClose) {

        try {
            PrintWriter out = new PrintWriter(socket.getOutputStream());
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            SenderProtocolManager spm = new SenderProtocolManager(new MySender(out));
            CommandConsumer app = new App(spm, map,socket.getPort() +"@"+socket.getInetAddress().getHostAddress());
            ReaderProtocolManager rpm = new ReaderProtocolManager(app);
            MyReader reader = new MyReader(in, rpm,toClose);           
            map.put(socket.getPort()+"@"+socket.getInetAddress().getHostAddress(), spm);           
            reader.start();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

    }

}
