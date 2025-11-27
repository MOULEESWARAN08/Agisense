import com.fazecast.jSerialComm.SerialPort;
import static spark.Spark.*;

public class SoilMoistureMonitor {

    static String soilMoistureValue = "Fetching...";

    public static void main(String[] args) {

        // Set up serial communication with Arduino
        SerialPort comPort = SerialPort.getCommPorts()[4];  // Adjust if necessary
        comPort.setBaudRate(9600);
        comPort.openPort();

        // Start a thread to read from the serial port
        new Thread(() -> {
            while (true) {
                if (comPort.bytesAvailable() > 0) {
                    byte[] readBuffer = new byte[comPort.bytesAvailable()];
                    comPort.readBytes(readBuffer, readBuffer.length);
                    soilMoistureValue = new String(readBuffer);  // Update the moisture value
                }
                try {
                    Thread.sleep(1000);  // Delay between reads
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();

        // Setup web server
        port(4567);

        // Serve the soil moisture value
        get("/moisture", (req, res) -> soilMoistureValue);
    }
}
