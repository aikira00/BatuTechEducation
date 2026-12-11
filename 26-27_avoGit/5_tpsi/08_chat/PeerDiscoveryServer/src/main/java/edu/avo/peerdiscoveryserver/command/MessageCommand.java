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
public class MessageCommand implements Command {

    @Override
    public void execute(ConnectionData data, String parameter) {
        Collection<MySender> values = data.getSenders().values();
        if (parameter != null) {
            for (MySender s : values) {
                s.send("MESSAGE:" + data.getMyName() + ":" + parameter);
            }
        }else{
            Command command=CommandFactory.createCommand(data,"");
            command.execute(data, "2");
        }
    }

}
