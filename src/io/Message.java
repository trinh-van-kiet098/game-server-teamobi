package io;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class Message {
//    public Session conn;
    public int command;
    private ByteArrayOutputStream os = null;
    public DataOutputStream dos = null;
    private ByteArrayInputStream is = null;
    public DataInputStream dis = null;
    
    private byte[] bytes = null;


    public Message(int command) {
        //this.type = type;
        this.command = command;
        os = new ByteArrayOutputStream();
        dos = new DataOutputStream(os);
//		}
    }
    public Message(int command, byte[] data) {
        //this.type = type;
        this.command = command;
        is = new ByteArrayInputStream(data);
        dis = new DataInputStream(is);
    }
    
    public byte[] toByteArray() {
    	int datalen = 0;
    	byte[] data = null;
    	if (bytes==null)
    	{
    		try {
    			if (dos!=null)
    			{
					dos.flush();
					data = os.toByteArray();
					datalen = data.length;
					dos.close();
    			}
				ByteArrayOutputStream bos1 = new ByteArrayOutputStream(3+datalen);
//    			ByteArrayOutputStream bos1 = new ByteArrayOutputStream(datalen);
				DataOutputStream dos1 = new DataOutputStream(bos1);
				//dos1.writeByte(type);
				if(datalen>Short.MAX_VALUE)
					dos1.writeByte(CMD_SERVER.CMD_FULL_SIZE);
				dos1.writeByte(command);
				if(datalen>Short.MAX_VALUE){
					dos1.writeInt(datalen);
				}else
					dos1.writeShort(datalen);
				if (datalen>0) dos1.write(data);
				bytes = bos1.toByteArray();
				dos1.close();
				cleanup();
			} catch (IOException e) {
				e.printStackTrace();
				System.out.println("LOI KHI TAO BYTE");
			}
    	}
    	return bytes;
    }

//    public DataInputStream getDataInputStream() {
//        return dis;
//    }
//    
//    public DataOutputStream dos() {
//    	if (os==null)
//    	{
//    		os = new ByteArrayOutputStream();
//            dos = new DataOutputStream(os);
//    	}
//    	return dos;
//    }
    
    public void cleanup()
    {
		try {
			if (dis!=null) dis.close();
			if (dos!=null) dos.close(); 
//			bytes = null;
		} catch (IOException e) {}
    }
    public void cleanALlData(){
    	try {
    		dis.close();
		} catch (Exception e) {
		}
		try {
    		dos.close();
		} catch (Exception e) {
		}
    }
}
