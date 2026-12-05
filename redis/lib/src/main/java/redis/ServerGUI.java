package MyPrototypeVersionOfRedisServer;

import javax.swing.*;
import javax.swing.text.BadLocationException;

import java.awt.*;
import java.io.*;
import java.awt.event.*;

public class ServerGUI extends JFrame{
	static JTextArea terminalArea = new JTextArea(5,30);
	static JTextField terminalTextField = new JTextField();
	static JScrollPane scroll = new JScrollPane(terminalArea);
	
	static int textLine = 1;
	
	public ServerGUI() {}
	public ServerGUI(int width, int height, String title) {
		
		setTitle(title);
		setSize(width, height);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null); // Center on screen
		setTerminalAreaAndItsProperties(title);
		
		add(scroll, BorderLayout.CENTER);
		setVisible(true);
	}
	void setTerminalAreaAndItsProperties(String terminalTitle) {
		terminalArea.setEditable(false);
		terminalArea.setBackground(Color.WHITE);
		terminalArea.setForeground(Color.BLACK);
		terminalArea.setFont(new Font("Arial", Font.PLAIN, 16));

		terminalArea.setFocusable(true);
		
		terminalArea.append("Logs from your program will appear here!" + "\n");
		terminalArea.append("$ ");
	}
	void readText(String readableText) throws IOException {
	    terminalArea.append(readableText);
	}
}
