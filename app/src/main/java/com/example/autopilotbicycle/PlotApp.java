package com.example.autopilotbicycle;

/**
 * Dynamic XYPlot
 * Based off the example of Dynamic Plot in the AndroidPlot web site (http://androidplot.com/docs/a-dynamic-xy-plot/)
 * and the Dynamically plotted sensor data example codes (http://androidplot.com/docs/dynamically-plotting-sensor-data/)
 */
import android.app.Activity;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Log;

import com.androidplot.util.PixelUtils;
import com.androidplot.xy.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.text.DecimalFormat;
import java.util.concurrent.atomic.AtomicBoolean;


public class PlotApp extends Activity {

	private final static String TAG = ">==< ArduinoYun >==<";    //Label for the log 
	private final static String ARDUINO_IP_ADDRESS = "10.0.132.208";   //IP Address of the Arduino yun
	private final static int PORT = 4444;   //Port through which socket communication occurs
	
	public float[] InData = new float[6];	//Contains the various data entered by the user [K1 K2 K3 K4 Vel T]
//	public float[] K = new float[4];u
//	public float Vel;
//	public float T;
	
 
    private static final int Size = 200; //Defines the number of points to be plotted
    private XYPlot RollPlot = null;
    private XYPlot SteerPlot = null;
    private SimpleXYSeries Roll = null;
    private SimpleXYSeries Steer = null;
    
    @Override
    public void onCreate(Bundle savedInstanceState) {
 
        // android boilerplate stuff
        super.onCreate(savedInstanceState);
        setContentView(R.layout.plotapp);//dynamicxyplot);
        
        //Populate the InputData array with entry from user on Activity 1
        InData = getIntent().getFloatArrayExtra(MasterApp.InputData);
 
        // get handles to our View defined in layout.xml:
        //Roll and Steer plots setup
        RollPlot = (XYPlot) findViewById(R.id.dynamicXYPlot1);
        Roll = new SimpleXYSeries("Roll");
        Roll.useImplicitXVals();
        
        
        SteerPlot = (XYPlot) findViewById(R.id.dynamicXYPlot2);
        Steer = new SimpleXYSeries("Steer");
        Steer.useImplicitXVals();
        
        //y-axis setup
        RollPlot.setRangeStepMode(XYStepMode.INCREMENT_BY_VAL);
        SteerPlot.setRangeStepMode(XYStepMode.INCREMENT_BY_VAL);
        RollPlot.setRangeBoundaries(-40, 40, BoundaryMode.FIXED);
        SteerPlot.setRangeBoundaries(-40, 40, BoundaryMode.FIXED);
        //x-axis setup
//        RollPlot.setDomainStepMode(XYStepMode.INCREMENT_BY_VAL);//(XYStepMode.SUBDIVIDE, time.length);
//        SteerPlot.setDomainStepMode(XYStepMode.INCREMENT_BY_VAL);
        RollPlot.setDomainBoundaries(0, Size, BoundaryMode.FIXED);
        SteerPlot.setDomainBoundaries(0, Size, BoundaryMode.FIXED);
        //line and point setup
        LineAndPointFormatter formatter1 = new LineAndPointFormatter(Color.GREEN, null, null, null);
        LineAndPointFormatter formatter2 = new LineAndPointFormatter(Color.BLUE, null, null, null);
        RollPlot.addSeries(Roll, formatter1);
        SteerPlot.addSeries(Steer, formatter2);
        formatter1.getLinePaint().setStrokeJoin(Paint.Join.ROUND);
        formatter1.getLinePaint().setStrokeWidth(2);  //Defines the thickness of the line
        formatter2.getLinePaint().setStrokeJoin(Paint.Join.ROUND);
        formatter2.getLinePaint().setStrokeWidth(2);  //Defines the thickness of the line
        
        //X and Y Spacing
        RollPlot.setDomainStepValue(5);
        SteerPlot.setDomainStepValue(5);
        RollPlot.setRangeStepValue(10);//.setTicksPerRangeLabel(3);
        SteerPlot.setRangeStepValue(10);//.setTicksPerRangeLabel(3);
        //Labels
        RollPlot.setDomainLabel("Time/sec");
        //RollPlot.getDomainLabelWidget().pack();
        RollPlot.setRangeLabel("Angle/degree");
        //RollPlot.getDomainLabelWidget().pack();
        SteerPlot.setDomainLabel("Time/sec");
        //SteerPlot.getDomainLabelWidget().pack();
        SteerPlot.setRangeLabel("Angle/degree");
        //SteerPlot.getDomainLabelWidget().pack();
        
        RollPlot.setRangeValueFormat(new DecimalFormat("###.#"));
        SteerPlot.setRangeValueFormat(new DecimalFormat("###.#"));
        
     // create a dash effect for domain and range grid lines:
        DashPathEffect dashFx = new DashPathEffect(
                new float[] {PixelUtils.dpToPix(3), PixelUtils.dpToPix(3)}, 0);
        RollPlot.getGraphWidget().getDomainGridLinePaint().setPathEffect(dashFx);
        SteerPlot.getGraphWidget().getDomainGridLinePaint().setPathEffect(dashFx);
        RollPlot.getGraphWidget().getRangeGridLinePaint().setPathEffect(dashFx);
        SteerPlot.getGraphWidget().getRangeGridLinePaint().setPathEffect(dashFx);   
    }//End OnCreat
    
	@Override
	protected void onResume() {
		mStop.set(false);
		if(sNetworkThread == null){
			sNetworkThread = new Thread(smNetworkRunnable);
			sNetworkThread.start();
		}
		super.onResume();
	}

	@Override
	protected void onPause() {
		mStop.set(true);
		if(sNetworkThread != null) sNetworkThread.interrupt();
		super.onStop();
	}
	
	
	private AtomicBoolean mStop = new AtomicBoolean(false);

	private OutputStream mOutputStream = null;
	private InputStream mInputStream = null;
	
	private Socket mSocket = null;

	///********** Thread that sends data to Arduino yun  ***************///
	private static Thread sNetworkThread = null;
	private final Runnable smNetworkRunnable = new Runnable() {

		@Override
		public void run() {
			double volt;
			char type;
			log("starting snetwork thread");
			try {
				mSocket = new Socket(ARDUINO_IP_ADDRESS, PORT);
				mInputStream = mSocket.getInputStream();
				mOutputStream = mSocket.getOutputStream();
			} catch (UnknownHostException e1) {
				e1.printStackTrace();
				mStop.set(true);
			} catch (IOException e1) {
				e1.printStackTrace();
				mStop.set(true);
			}
			
			try {
				
				while(!mStop.get()){
					if(MasterApp.state == "start"){
						log("System Started");
						mOutputStream.write(("S").getBytes());
						for(int i=0; i<6; i++){
							mOutputStream.write((MasterApp.InData[i]+"\n").getBytes());
							log("sent value: "+ MasterApp.InData[i]);
						}
						MasterApp.state = "";
					} else if(MasterApp.state == "stop"){
						log("System Stopped");
						mOutputStream.write(("s").getBytes());
						MasterApp.state = "";
					} else if(MasterApp.state == "abort"){
						log("System Aborted");
						mOutputStream.write(("A").getBytes());
						MasterApp.state = "";
					}
					
					///The read function returns an int. between 0 and 255 (8bit number)
					///Thus, the sensor value is split into two (number before and number after the decimal)
					///These numbers are sent separately from the Arduino and reunited in Android Application
					///Given that the read function does not support negative numbers, the negative sign is removed form the 
					///the sensor value in the Arduino yun, and an indicator '-' is first sent to indicate the number that
					///follows is a negative number
					///Using the decimal values on the plot makes the plot itself very smooth and not stepped in as if int.s were used
					type = (char)mInputStream.read();
					if(type == 'R'){
						if((char)mInputStream.read() == '-'){
							volt = ((double)mInputStream.read()) * -1;
							volt -= (((double)mInputStream.read())/100);
							log("Received Roll angle: " + volt);
						} else{
							volt = (double)mInputStream.read();
							volt += (((double)mInputStream.read())/100);
							log("Received Roll angle: " + volt);
						}
						PlotUpdate(1, volt);
						//volt =0;
					}//end if input port reads 'R'
					else if(type == 'S'){
						if((char)mInputStream.read() == '-'){
							volt = ((double)mInputStream.read()) * -1;
							volt -= (((double)mInputStream.read())/100);
							log("Received Steer angle: " + volt);
						} else{
							volt = (double)mInputStream.read();
							volt += (((double)mInputStream.read())/100);
							log("Received Steer angle: " + volt);
						}
						PlotUpdate(2, volt);
						//volt = 0;
					}//end if 'S'	
				}//end !mStop.get()
			} catch (IOException e) {
				e.printStackTrace();
			}catch (Exception e) {
				e.printStackTrace();
			} finally{
				try {
					mStop.set(true);
					if(mOutputStream != null) mOutputStream.close();
					if(mInputStream != null) mInputStream.close();
					if(mSocket != null) mSocket.close();
				} catch (IOException e) {
					e.printStackTrace();
				} 
			}

			log("returning from snetwork thread");
			sNetworkThread = null;
		}
	};

	public void log(String s){
		Log.d(TAG, s);
	}
	
	
	
	/**Graph function
	 * This function Updates the Plots with the new values from the sensors
	 * @author St Cloud
	 * When Type= 1 => Roll plot is updated
	 * When Type= 2 => Steer plot is updated
	 * Data = Angle obtained from Sensor
	 */
	// Called whenever a new Sensor reading is taken.
    public void PlotUpdate(int Type, double data) {
        //Updates the plot
        if(Type == 2){
        	// get rid the oldest sample in history:
        	if (Steer.size() > Size){
            	Steer.removeFirst();
            }
        	// add the latest history sample:
        	Steer.addLast(null, data);
        	// redraw the Plots:
        	SteerPlot.redraw();
        	log("Received Steer angle: " + data);
        }
        if (Type == 1){
        	// get rid the oldest sample in history:
        	if (Roll.size() > Size) {
                Roll.removeFirst();
            }
        	// add the latest history sample:
        	Roll.addLast(null, data);
        	// redraw the Plots:
        	RollPlot.redraw();
        	log("Received Roll angle: " + data);
        }
    }//end PlotUpdate
}//end class PlotApp
