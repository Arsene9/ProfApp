package com.example.autopilotbicycle;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import android.os.Message;
import android.os.Handler;

public class MyServer {
	Thread m_objThread;
	ServerSocket m_server;
	String m_strMessage;
	static DataDisplay m_dataDisplay;
	Object m_connected;

	public MyServer()
	{
		
	}
	public void setEventListener(DataDisplay dataDisplay)
	{
		m_dataDisplay=dataDisplay;
	}
	public void startListening()
	{
		 m_objThread=new Thread(new Runnable() {
			 public void run()
		       {
		         
					 try {
						 
						 m_server=new ServerSocket(4444);
					     Socket connectedSocket =m_server.accept();
						 Message clientmessage=Message.obtain();					 
					     ObjectInputStream ois =new ObjectInputStream(connectedSocket.getInputStream());
					     String strMessage=(String)ois.readObject();
					     clientmessage.obj=strMessage;
					     mHandler.sendMessage(clientmessage);
					     ObjectOutputStream oos =new ObjectOutputStream(connectedSocket.getOutputStream());
					     oos.writeObject("Hai...");
					     ois.close();
					     oos.close();
					      m_server.close();
					      } 
					 catch (Exception e) 
					 {
						 Message msg3= Message.obtain();
						 msg3.obj=e.getMessage();
						 mHandler.sendMessage(msg3); 
					}
		         }
				});
			 
			 m_objThread.start();

	}
	static Handler mHandler = new Handler() {
		@Override
		public void handleMessage(Message status) {
			m_dataDisplay.Display(status.obj.toString());
		}
	};
}
