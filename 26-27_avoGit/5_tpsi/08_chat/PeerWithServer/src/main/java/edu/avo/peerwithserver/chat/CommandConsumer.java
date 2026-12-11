/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package edu.avo.peerwithserver.chat;

/**
 *
 * @author palma
 */
public interface CommandConsumer {

    public void doError(String code);

    public void doJoinUser(String user);

    public void doLeftUser(String user);

    public void doMessage(String user, String message);

    public void doPrivateMessage(String source, String message);
    
    public void doYourPrivateMessage(String destination, String message);

    public void doAddList(String [] users);

    public void doNewNick(String oldNick, String newNick);

}
