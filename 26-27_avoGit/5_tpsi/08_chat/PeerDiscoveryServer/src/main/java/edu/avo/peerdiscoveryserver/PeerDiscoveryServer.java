/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package edu.avo.peerdiscoveryserver;

import edu.avo.tcpiolibrary.MySender;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author palma
 */
public class PeerDiscoveryServer {

    public static void main(String[] args) throws IOException {
        ServerSocket socket = new ServerSocket(60000);
        edu.avo.peerdiscoveryserver.Server server;
        //edu.avo.peerdiscoveryserver.command.Server server;
        //edu.avo.peerdiscoveryserver.miniwebserver.Server server;
        //Map<String,MySender> senderMap = Collections.synchronizedMap(new HashMap<>());      
        Map<String,SenderProtocolManager> senderMap = Collections.synchronizedMap(new HashMap<>());
        while (true) {
            //server = new edu.avo.peerdiscoveryserver.Server(socket.accept(), senderMap,"LEFT");
            ////server = new edu.avo.peerdiscoveryserver.newstructure.statefull.Server(socket.accept(), senderMap,"LEFT");
            server = new edu.avo.peerdiscoveryserver.Server(socket.accept(), senderMap,"LEFT");
            //server = new edu.avo.peerdiscoveryserver.miniwebserver.Server(socket.accept(), senderMap,"LEFT");
        }
    }
}
