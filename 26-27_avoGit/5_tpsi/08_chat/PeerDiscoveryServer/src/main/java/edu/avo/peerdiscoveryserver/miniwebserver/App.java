/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver.miniwebserver;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author palma
 */
public class App implements CommandConsumer {

    private InputStream file;
    private final OutputStream out;

    public App(OutputStream out) {
        this.out = out;
    }

    @Override
    public void doGET(String resource) {
        String contentType = "Content-Type: text/html";
        String localResource;
        if (resource.equals("/")) {
            localResource = "/pages/index.html";
        } else {
            if (resource.endsWith(".html")) {
                localResource = "/pages" + resource;
            } else {
                if (resource.endsWith(".ico")) {
                    contentType = "Content-Type: image/ico";
                    localResource = "/images" + resource;
                } else {
                    contentType = "Content-Type: image/png";
                    localResource = resource;
                }

            }
        }
        file = getClass().getResourceAsStream(localResource);

        try {
            byte[] body = file.readAllBytes();

            file.close();
            String header = "HTTP/1.1 200 OK\r\nContent-Length: " + body.length + "\r\n"
                    + contentType
                    + "\r\nConnection: close\r\n\r\n";
            out.write(header.getBytes(StandardCharsets.US_ASCII));
            out.write(body);
            out.flush();
            out.close();
        } catch (IOException ex) {
            Logger.getLogger(App.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public void doPOST(Map<String, String> headers, String body) {

    }

    @Override
    public void doPUT(Map<String, String> headers, String body) {

    }

    @Override
    public void doDELETE(String resource, Map<String, String> headers, String message) {

    }

    @Override
    public void doError(int errorNumber) {

    }

}
