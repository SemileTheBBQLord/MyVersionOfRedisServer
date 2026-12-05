package MyPrototypeVersionOfRedisServer;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.io.*;
import java.util.Timer;
import java.util.TimerTask;
import java.util.*;
public class MainServer extends Thread {
  static Vector<Socket> listOfConnectedClients = new Vector<>();
  static HashMap<String, String> map = new HashMap<>();
  static int size = 0;
  static ServerGUI serverInterface = new ServerGUI();
  private int firstIndex = 0;
  	public static void main(String[] args){
  		serverInterface = new ServerGUI(800,600,"Redis");
  		System.out.println("Logs from your program will appear here!");

  			ServerSocket serverSocket = null;
  			int port = 6379;
  			boolean isRunning = true;
        
  			try {
  				serverSocket = new ServerSocket(port);
  				// ensures that we don't run into 'Address already in use' errors
  				serverSocket.setReuseAddress(true);
  				// Wait for connection from client.
  					while (isRunning) {
  						Socket clientSocket = serverSocket.accept();
  						addSocket(clientSocket);
  						MainServer redisServer = new MainServer();
  						redisServer.start();
  					}         
  			} 
  				catch (IOException e) {
  					System.out.println("IOException: " + e.getMessage());
  					System.exit(-1);
  				}	 
  	}	
  	public synchronized static void addSocket(Socket cs) {
  		listOfConnectedClients.addElement(cs);
	    size++;
  	}
  	public void run() {
  		Socket s = getSocket();
      		try {
      			InputStream in = s.getInputStream();
      			BufferedInputStream instant = new BufferedInputStream(in);
      			DataInputStream  readser = new DataInputStream(instant);
      				while (true) {
      					String clientInput = " ";
      						while (!clientInput.equals("Exit")) {
      							clientInput = readser.readUTF();
      							readCommand(clientInput);
      						}
      						System.out.println("Socket Connection Closed");
      						s.close();
      						in.close();
      				}
      		}
      		catch (SocketException socketDisconnect) {
      			System.out.println(s + " disconnected.");
      		}
      		catch (IOException inputAndOutputError) {
      			System.out.println(inputAndOutputError);
      		}
    }  	
  	public synchronized static Socket getSocket() {
  		Socket cs = listOfConnectedClients.lastElement();
  		return cs;
  	}
  	public void readCommand(String input) {
  		String [] restOfInput = input.split(" ");
  		String firstinput = restOfInput[firstIndex].toUpperCase();
  		
  			switch (firstinput) {
  				case "PING":
  					PingCommand(restOfInput);
  					break;
  				case "ECHO":
  					EchoCommand(restOfInput);
  					break;
  				case "SET":
  					SetCommand(restOfInput);
  					break;
  				case "GET":
  					GetCommand(restOfInput);
  					break;
  				default:
  					System.out.print("Unknown Command");
  					break;
  		}
  	}
  	private void PingCommand(String[] restOfInput) {
		for (int position = 0; position < restOfInput.length; position++) {
			String[] fullList = restOfInput[position].split("\\\\n");
				for (int j = 0; j < fullList.length;j++) {
					if (fullList[j].contains("PING")) {
						System.out.println("+PONG");
						try {
							serverInterface.readText("+PONG\n");
						} catch (IOException e) {
							System.out.println("Issues in getting PONG.");
						}
					}
				}	
		}
		try {
			serverInterface.readText("$ ");	
		}
		catch (IOException e) {
			System.out.println("Issues in getting PONG.");
		}
	}
    private void GetCommand(String[] inputForGetting) {
    	for (String p : map.keySet()) {
			if (p.contentEquals(inputForGetting[1])) {
					String value = map.get(p);
					System.out.println(value);
						try {
							serverInterface.readText(value + "\n");
							serverInterface.readText("$ ");
						}
						catch (IOException e) {
							System.out.println("Issues in getting KeySet.");
						}
			}
		}
	}
	private void SetCommand(String[] inputForSetting) {
		
		if ((inputForSetting.length - 1) >= 2) {
			String value = inputForSetting[2];
			map.put(inputForSetting[1], value);
			System.out.println("OK");
				try {
					serverInterface.readText("OK\n");
					serverInterface.readText("$ ");
				}
				catch (IOException e) {
				System.out.println("Issues in expiring key.");
				}
				if ((inputForSetting.length - 1) >= 4 && (inputForSetting[3].toUpperCase()).contentEquals("PX")) {
					int milliseconds = Integer.parseInt(inputForSetting[4]);
				
					Timer expiration = new Timer();
					TimerTask expiry = new TimerTask() {
						@Override
						public void run() {
							map.remove(inputForSetting[1], value);
							System.out.println(inputForSetting[1] + " Key Expired.");
							try {
								serverInterface.readText(inputForSetting[1] + " Key Expired.\n");
								serverInterface.readText("$ ");
							}
							catch (IOException e) {
								System.out.println("Issues in expiring key.");
							}
						}
					};
					expiration.schedule(expiry, milliseconds);
				}
		}
		else {
			System.out.println("too short");
		}
	}
	private void EchoCommand(String[] fullInput) {
		for (int position = 1; position < fullInput.length; position++) {
			System.out.print(fullInput[position] + " ");	
			try {
				serverInterface.readText(fullInput[position] + " ");
			}
			catch (IOException e) {
				System.out.println("Issues in expiring key.");
			}
		}
		try {
			serverInterface.readText("\n$ ");
		}
		catch (IOException e) {
		}
		System.out.print("\n");	
	}
	
	
   
  
}