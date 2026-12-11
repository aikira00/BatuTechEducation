/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver.command;

/**
 *
 * @author palma
 */
public class ErrorCommand implements Command{



    @Override
    public void execute(ConnectionData data, String parameters) {
        data.getSender().send("ERROR:"+parameters);
    }
    
}
