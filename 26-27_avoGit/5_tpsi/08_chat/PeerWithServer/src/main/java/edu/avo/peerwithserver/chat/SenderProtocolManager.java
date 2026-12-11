/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerwithserver.chat;

import edu.avo.tcpiolibrary.MySender;

/**
 *
 * @author palma
 */
public class SenderProtocolManager {

    private final MySender sender;

    public SenderProtocolManager(MySender sender) {
        this.sender = sender;
    }

    public void sendClose() {
        sender.send("LEFT");
        sender.close();
    }

    public void sendMessage(String message) {
        sender.send("MESSAGE:" + message);
    }

    public void sendPrivateMessage(String destination, String message) {
        sender.send("PRIVATE_MESSAGE:" + destination + ":" + message);
    }

    public void sendNewNick(String newNick) {
        sender.send("NEW_NICK:" + newNick);
    }

}
