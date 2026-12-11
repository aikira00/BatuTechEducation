/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver.command;

import edu.avo.tcpiolibrary.MySender;
import java.util.Collection;

/**
 *
 * @author palma
 */
public class LeftCommand implements Command{
    


    @Override
    public void execute(ConnectionData data, String parameters) {
        data.getSenders().remove(data.getMyName());        
        Collection<MySender> values=data.getSenders().values();
        for(MySender s:values){
            s.send("LEFT:"+data.getMyName());
        }
    }
    
}
