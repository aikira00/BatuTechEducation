/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver;

import java.util.Map;
import java.util.Set;

/**
 *
 * @author palma
 */
public class App implements CommandConsumer {
    
    private final SenderProtocolManager sender;
    private final Map<String, SenderProtocolManager> map;
    private String thisPeer;
    
    public App(SenderProtocolManager sender, Map<String, SenderProtocolManager> map, String thisPeer) {
        this.sender = sender;
        this.map = map;        
        this.thisPeer = thisPeer;
        for (SenderProtocolManager spm : map.values()) {
            spm.sendJoin(thisPeer);
        }
        map.put(thisPeer, sender);
        sender.sendList(map.keySet());
        Set<String> s=map.keySet();
        sender.sendJoin(thisPeer);
                
    }
    
    @Override
    public void doJoinPeer(String user) {
        sender.sendJoin(user);
    }
    
    @Override
    public void doLeftPeer() {
        map.remove(thisPeer);
        for (SenderProtocolManager spm : map.values()) {
            spm.sendLeft(thisPeer);
        }
        sender.sendLeft(thisPeer);
    }
    
    @Override
    public void doMessage(String message) {
        for (SenderProtocolManager spm : map.values()) {
            spm.sendMessage(message, thisPeer);
        }
    }
    
    @Override
    public void doPrivateMessage(String destination, String message) {
        SenderProtocolManager destinationSender = map.get(destination);
        if (destinationSender != null) {
            destinationSender.sendPrivateMessage(message, thisPeer);
            sender.sendYourPrivateMessage(message, destination);
        } else {
            sender.sendError(4);
        }
    }
    
    @Override
    public void doError(int error) {
        sender.sendError(error);
    }
    
    @Override
    public void doNewNick(String newNick) {
        if (map.get(newNick) == null) {
            SenderProtocolManager s = map.remove(thisPeer);
            String temp = thisPeer;
            thisPeer = newNick;
            map.put(thisPeer, s);
            for (SenderProtocolManager spm : map.values()) {
                spm.sendNewNick(temp, newNick);
            }            
        } else {
            sender.sendError(3);
        }
    }
    
    @Override
    public void doQuit() {
        sender.sendClose();
    }
    
}
