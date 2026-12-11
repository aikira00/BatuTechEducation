/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package edu.avo.peerdiscoveryserver.command;

import edu.avo.tcpiolibrary.MySender;
import java.util.Set;

/**
 *
 * @author palma
 */
public class ConnectCommand implements Command{
    
    @Override
    public void execute(ConnectionData data, String parameters){        
        
        data.getSenders().put(data.getMyName(),data.getSender());
        for(MySender s: data.getSenders().values()){
            s.send("JOIN:"+data.getMyName());
        }
        String message="USERS_LIST";
        Set<String> users=data.getSenders().keySet();
        for(String user:users){
            message+=":"+user;
        }
        data.getSender().send(message);
    }   
}
