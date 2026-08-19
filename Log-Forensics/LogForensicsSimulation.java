import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import java.util.*;

public class LogForensicsSimulation {
    
    // Define a basic LogEntry class since it's missing in the provided code
    public static class LogEntry {
        public long timestamp;
        public String sourceIp;
        public String destinationIp;
        public String message;
        
        public LogEntry(long timestamp, String sourceIp, String destinationIp, String message) {
            this.timestamp = timestamp;
            this.sourceIp = sourceIp;
            this.destinationIp = destinationIp;
            this.message = message;
        }
        
        @Override
        public String toString() {
            return "[" + timestamp + "] " + sourceIp + " -> " + destinationIp + " : " + message;
        }
    }

    public static void main(String[] args) {
        int numUsers = 1;
        Calendar calendar = Calendar.getInstance();
        CloudSim.init(numUsers, calendar, false);

        List<LogEntry> logData = generateLogData();
        List<LogEntry> suspiciousActivities = detectSuspiciousActivities(logData);
        List<LogEntry> anomalies = detectAnomalies(logData);
        
        printSuspiciousActivities(suspiciousActivities);
        printAnomalies(anomalies);
    }

    private static List<LogEntry> generateLogData() {
        List<LogEntry> logData = new ArrayList<>();
        logData.add(new LogEntry(1001, "192.168.1.10", "10.0.0.5", "Login successful"));
        logData.add(new LogEntry(1002, "192.168.1.11", "10.0.0.5", "Failed login attempt"));
        logData.add(new LogEntry(1003, "192.168.1.11", "10.0.0.5", "Failed login attempt"));
        logData.add(new LogEntry(1004, "192.168.1.11", "10.0.0.5", "Failed login attempt"));
        logData.add(new LogEntry(1005, "192.168.1.12", "10.0.0.6", "Data accessed"));
        logData.add(new LogEntry(1006, "192.168.1.13", "10.0.0.7", "Port scanning detected"));
        return logData;
    }

    private static List<LogEntry> detectSuspiciousActivities(List<LogEntry> logData) {
        List<LogEntry> suspicious = new ArrayList<>();
        for (LogEntry entry : logData) {
            if (entry.message.contains("Failed login attempt") || entry.message.contains("Port scanning")) {
                suspicious.add(entry);
            }
        }
        return suspicious;
    }

    private static List<LogEntry> detectAnomalies(List<LogEntry> logData) {
        List<LogEntry> anomalies = new ArrayList<>();
        for (LogEntry entry : logData) {
            if (entry.message.contains("Port scanning") || entry.message.contains("Failed login attempt")) {
                anomalies.add(entry);
            }
        }
        return anomalies;
    }

    private static void printSuspiciousActivities(List<LogEntry> suspiciousActivities) {
        System.out.println("========== SUSPICIOUS ACTIVITIES DETECTED ==========");
        for (LogEntry entry : suspiciousActivities) {
            System.out.println(entry.toString());
        }
    }

    private static void printAnomalies(List<LogEntry> anomalies) {
        System.out.println("========== ANOMALIES DETECTED ==========");
        for (LogEntry entry : anomalies) {
            System.out.println(entry.toString());
        }
    }
}
