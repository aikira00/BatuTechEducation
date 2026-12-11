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
public class NewNickCommand implements Command {

    @Override
    public void execute(ConnectionData data, String parameters) {
        Collection<MySender> values = data.getSenders().values();
        if (parameters != null) {
            if (data.getSenders().containsKey(parameters)) {
                Command command = CommandFactory.createCommand(data, "");
                command.execute(data, "3");
            } else {
                for (MySender s : values) {
                    s.send("NEW_NICK:" + data.getMyName() + ":" + parameters);
                }
                data.getSenders().remove(data.getMyName());
                data.setMyName(parameters);
                data.getSenders().put(data.getMyName(), data.getSender());
            }
        } else {
            Command command = CommandFactory.createCommand(data, "");
            command.execute(data, "2");
        }
    }

}
