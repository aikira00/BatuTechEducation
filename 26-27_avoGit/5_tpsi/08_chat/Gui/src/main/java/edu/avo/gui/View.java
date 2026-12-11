/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.gui;

import edu.avo.peerwithserver.chat.ProtocolHandler;
import edu.avo.peerwithserver.chat.SenderProtocolManager;
import java.awt.BorderLayout;
import java.awt.HeadlessException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Collections;
import java.util.Map;
import javax.swing.DefaultListModel;
import javax.swing.DefaultListSelectionModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

/**
 *
 * @author palma
 */
public class View extends JFrame implements ProtocolHandler {

    private SenderProtocolManager sender;
    private final DefaultListModel<String> messagesModel;
    private DefaultListModel<String> usersModel;
    JList<String> messagesList;
    JList<String> usersList;
    private String userLeft;
    private Map<String,String> errors;
    private int previous;
    
    public View(String title, Map<String,String> errors) {
        super(title);
        this.errors=errors;
        userLeft = "";
        messagesModel = new DefaultListModel<>();
        usersModel = new DefaultListModel<>();
        JTextField text = new JTextField(50);
        messagesList = new JList<>(messagesModel);
        usersList = new JList<>(usersModel);
        previous=-1;
        usersList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e); 
                if(usersList.getSelectedIndex()==previous){
                    usersList.clearSelection();
                    previous=-1;
                }else{
                    previous=usersList.getSelectedIndex();
                }
            }
        });
        messagesList.setSelectionModel(new DefaultListSelectionModel(){
            @Override
            public void addSelectionInterval(int index0, int index1) {
               
            }

            @Override
            public void setSelectionInterval(int index0, int index1) {
               
            }
        });
        text.addActionListener((ActionEvent e) -> {
            verifyAndSend(text, usersList);
        });
        add(new JScrollPane(messagesList));
        add(new JScrollPane(usersList), BorderLayout.EAST);
        JButton send = new JButton("" + '\u21B5');
        send.addActionListener((ActionEvent e) -> {
            verifyAndSend(text, usersList);
        });
        JButton newNick = new JButton("Nuovo nick");
        newNick.addActionListener((ActionEvent e) -> {
            String newNick1 = JOptionPane.showInputDialog(View.this, "Inserisci il nuovo nick", "Modifica nick", JOptionPane.QUESTION_MESSAGE);
            if (newNick1 != null && !newNick1.trim().isEmpty()) {
                View.this.setTitle(newNick1);
                sender.sendNewNick(newNick1);
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int scelta = JOptionPane.showConfirmDialog(
                        View.this,
                        "Sei sicuro di voler uscire?",
                        "Conferma uscita",
                        JOptionPane.YES_NO_OPTION
                );
                if (scelta == JOptionPane.YES_OPTION) {
                    dispose();
                    sendQuit();
                }
            }
        });
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        JPanel south = new JPanel();
        south.add(newNick);
        south.add(text);
        south.add(send);
        add(south, BorderLayout.SOUTH);
        setSize(800, 400);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void doError(String code) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, errors.get(code),"Error",JOptionPane.ERROR_MESSAGE);
        });
    }

    @Override
    public void doJoinUser(String user) {
        SwingUtilities.invokeLater(() -> {
            if (!user.equals(getTitle())) {
                usersModel.addElement(user);
                scroll(usersList);
            }
            messagesModel.addElement("Join to chat: " + user);
            scroll(messagesList);
        });
    }

    @Override
    public void doLeftUser(String user) {
        SwingUtilities.invokeLater(() -> {
            usersModel.removeElement(user);
            if (!user.equals(userLeft)) {
                userLeft = user;
                messagesModel.addElement("Left from chat: " + user);
                scroll(messagesList);
            }
        });
    }

    @Override
    public void doMessage(String user, String message) {
        SwingUtilities.invokeLater(() -> {
            messagesModel.addElement(user + " : " + message);
            scroll(messagesList);
        });
    }

    @Override
    public void doPrivateMessage(String source, String message) {
        SwingUtilities.invokeLater(() -> {
            messagesModel.addElement("Private from " + source + " : " + message);
            scroll(messagesList);
        });
    }

    @Override
    public void doAddList(String[] users) {
        SwingUtilities.invokeLater(() -> {
            for (String user : users) {
                usersModel.addElement(user);
            }
            scroll(usersList);
        });

    }

    @Override
    public void doNewNick(String oldNick, String newNick) {
        SwingUtilities.invokeLater(() -> {
            usersModel.removeElement(oldNick);
            usersModel.addElement(newNick);
            scroll(usersList);
            messagesModel.addElement(oldNick + " now is " + newNick);
            scroll(messagesList);
        });
    }

    @Override
    public void doYourPrivateMessage(String message, String destination) {
        SwingUtilities.invokeLater(() -> {
            messagesModel.addElement("You sent " + message + " to " + destination);
            scroll(messagesList);
        });
    }

    @Override
    public void sendMessage(String message) {
        sender.sendMessage(message);
    }

    @Override
    public void sendPrivateMessage(String destination, String message) {
        sender.sendPrivateMessage(destination, message);
    }

    @Override
    public void sendQuit() {
        sender.sendClose();
    }

    @Override
    public void setSender(SenderProtocolManager sender) {
        this.sender = sender;
    }

    @Override
    public void sendNewNick(String newNick) {
        sender.sendMessage("NEW_NICK:" + newNick);
    }

    private void verifyAndSend(JTextField text, JList<String> usersList) throws HeadlessException {
        String s = text.getText().trim();
        if (!s.isEmpty()) {
            if (s.contains(":")) {
                JOptionPane.showMessageDialog(View.this, "I messaggi non\npossono contenere i :", "Attention", JOptionPane.ERROR_MESSAGE);
            } else {
                if (usersList.getSelectedValue() != null) {
                    sendPrivateMessage(usersList.getSelectedValue(), text.getText());
                    usersList.clearSelection();
                    previous=-1;
                } else {
                    sendMessage(text.getText());
                }
            }
            text.setText("");
        } else {
            JOptionPane.showMessageDialog(View.this, "Messaggio vuoto", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void scroll(JList<String> list) {
        int n = list.getModel().getSize() - 1;
        if (n > -1) {
            list.ensureIndexIsVisible(n);
        }
    }

}
