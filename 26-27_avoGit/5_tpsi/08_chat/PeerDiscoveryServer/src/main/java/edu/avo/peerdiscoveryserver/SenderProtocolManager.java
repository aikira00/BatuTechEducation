/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver;

import edu.avo.tcpiolibrary.MySender;
import java.util.Set;

/**
 *
 * @author palma
 */
public class SenderProtocolManager {

    private MySender sender;

    
    public SenderProtocolManager(MySender sender) {
        this.sender = sender;        
    }

    public void sendList(Set<String> keys) {
        String message = "USERS_LIST:";
        for (String key : keys) {
            message += key+":";
        }
        message = message.substring(0, message.length() - 1);
        sender.send(message);
    }

    public void sendLeft(String user) {
        sender.send("LEFT:" + user);
    }

    public void sendJoin(String user) {
        sender.send("JOIN:" + user);
    }

    void sendMessage(String message, String user) {
        sender.send("MESSAGE:"+user+":"+message);
    }

    void sendPrivateMessage(String message,String from){
         sender.send("PRIVATE_MESSAGE:"+from+":"+message);
    }
    void sendError(int error) {
        sender.send("ERROR:"+error);
    }

    void sendNewNick(String oldNick, String newNick) {
        sender.send("NEW_NICK:"+oldNick+":"+newNick);
    }

    public void sendClose() {
        sender.send("LEFT");
    }

    void sendYourPrivateMessage(String message, String destination) {
        sender.send("YOUR_PRIVATE_MESSAGE:"+message+" : "+destination);
    }
}
