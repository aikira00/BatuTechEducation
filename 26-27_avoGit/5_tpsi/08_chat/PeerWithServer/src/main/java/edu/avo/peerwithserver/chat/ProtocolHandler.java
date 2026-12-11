/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package edu.avo.peerwithserver.chat;

/**
 *
 * @author palma
 */
public interface ProtocolHandler extends CommandConsumer{
    
    void setSender(SenderProtocolManager sender);
    
    void sendMessage(String message);

    void sendPrivateMessage(String destination, String message);
    
    void sendNewNick(String newNick);

    void sendQuit();
}
