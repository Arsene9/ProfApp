package com.example.autopilotbicycle;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;


public class MasterApp extends Activity {
	
//	public String sK1 = "K1";
//	public String sK2 = "K2";
//	public String sK3 = "K3";
//	public String sK4 = "K4";
//	
//	public String sVel = "Vel";
//	
//	public String sT = "T";
	public static String state = "";
	
	public static String InputData = "InputData";
	public static String[] InData = new String[6];
	
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.masterapp);
        
        final EditText K1 = (EditText)findViewById(R.id.K1EditText);
        final EditText K2 = (EditText)findViewById(R.id.K2EditText);
        final EditText K3 = (EditText)findViewById(R.id.K3EditText);
        final EditText K4 = (EditText)findViewById(R.id.K4EditText);
        
        final EditText Velocity = (EditText)findViewById(R.id.VelocityEditText);
        
        final EditText SampleT = (EditText)findViewById(R.id.SampleValueEditText);
        
        Button startbtn = (Button)findViewById(R.id.StartButton);
        Button stopbtn = (Button)findViewById(R.id.StopButton);
        Button abortbtn = (Button)findViewById(R.id.AbortButton);
        
      ///Launches the plotapp once a button is clicked
        //When Start button is clicked
        startbtn.setOnClickListener(new OnClickListener(){
			@Override
			public void onClick(View arg0) {
				Intent intent = new Intent(getApplicationContext(), PlotApp.class);
				InData[0] = K1.getText().toString();//Double.parseDouble(K1.getText().toString());
				InData[1] = K2.getText().toString();//Double.parseDouble(K2.getText().toString());
				InData[2] = K3.getText().toString();//Double.parseDouble(K3.getText().toString());
				InData[3] = K4.getText().toString();//Double.parseDouble(K4.getText().toString());
				InData[4] = Velocity.getText().toString();//Double.parseDouble(Velocity.getText().toString());//To be converted to the appropriate 12bits value that
																			  //gives the desired voltage before sending to Ardiuno yun
				InData[5] = SampleT.getText().toString();//Double.parseDouble(SampleT.getText().toString());
//				intent.putExtra( sK1, Float.parseFloat(K1.getText().toString()) );
//				intent.putExtra( sK2, Float.parseFloat(K2.getText().toString()) );
//				intent.putExtra( sK3, Float.parseFloat(K3.getText().toString()) );
//				intent.putExtra( sK4, Float.parseFloat(K4.getText().toString()) );
//				
//				intent.putExtra( sVel, Float.parseFloat(Velocity.getText().toString()) );
//				
//				intent.putExtra( sT, Float.parseFloat(SampleT.getText().toString()) );
				state = "start";
				//intent.putExtra(InputData, InData);
				startActivity(intent);
			}
        });
        
//        //When Stop button is clicked
//        stopbtn.setOnClickListener(new OnClickListener(){
//			@Override
//			public void onClick(View arg0) {
//				Intent intent = new Intent(getApplicationContext(), PlotApp.class);
//              state = "stop";
//				startActivity(intent);
//			}
//        });
//        
//        //When Abort button is clicked
//        abortbtn.setOnClickListener(new OnClickListener(){
//			@Override
//			public void onClick(View arg0) {
//				Intent intent = new Intent(getApplicationContext(), PlotApp.class);
//      		state = "abort";
//				startActivity(intent);
//			}
//        });
    }//end onCreat
    
    
    
}//end MasterApp
