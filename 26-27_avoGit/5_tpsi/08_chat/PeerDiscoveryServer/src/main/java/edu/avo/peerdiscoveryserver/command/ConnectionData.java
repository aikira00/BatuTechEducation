/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver.command;
import edu.avo.tcpiolibrary.MySender;
import java.util.Map;

/**
 *
 * @author palma
 */
public class ConnectionData {
    
    private  String myName; 
    private final MySender sender; 
    private final Map<String,MySender> senders;

    public ConnectionData(String myName, MySender sender, Map<String, MySender> senders) {
        this.myName = myName;
        this.sender = sender;
        this.senders = senders;
    }

    public String getMyName() {
        return myName;
    }

    public MySender getSender() {
        return sender;
    }

    public Map<String, MySender> getSenders() {
        return senders;
    }

    public void setMyName(String myName) {
        this.myName = myName;
    }
    
    
}
