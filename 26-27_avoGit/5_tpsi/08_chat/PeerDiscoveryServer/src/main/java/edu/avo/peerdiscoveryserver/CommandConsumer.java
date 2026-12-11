/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver;

/**
 *
 * @author palma
 */
public interface CommandConsumer {

    void doJoinPeer(String user);

    void doLeftPeer();

    public void doMessage(String message);
    
    public void doPrivateMessage(String destination, String message);

    public void doError(int errorNumber);

    public void doNewNick(String string);
    
    public void doQuit();
}
