/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver.command;


/**
 *
 * @author palma
 */
public class PrivateMessageCommand implements Command{

    @Override
    public void execute(ConnectionData data, String parameters) {
        if(parameters!=null){
            String []v=parameters.split(":");
            if(v.length==2){
            if (data.getSenders().get(v[1])==null){
                Command command = CommandFactory.createCommand(data, "");
                command.execute(data, "4");
            }else{
            data.getSenders().get(parameters.split(":")[1]).send("PRIVATE_MESSAGE:"+v[1]+":"+v[0]);
            data.getSender().send("YOUR_PRIVATE_MESSAGE:"+parameters);
            }
            }else{
                Command command = CommandFactory.createCommand(data, "");
                command.execute(data, "2");
            }
        }else{
            Command command = CommandFactory.createCommand(data, "");
            command.execute(data, "2");
        }
        
    }
    
}
