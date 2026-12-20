package com.example.myapplication.api;

public class DatabaseConfig {

    // Set my Server IP or Host (Use "10.0.2.2" for localhost on emulator, or "10.240.72.69" for campus network)
    public static final String SERVER_IP = "10.240.72.69";

    // Set my Server Port (e.g. 80, 8000, 8080, 3306)
    public static final String SERVER_PORT = "80";

    // Set my Database Name
    public static final String DATABASE_NAME = "COMP2001_ABinney";

    // Set my API / Database Username
    public static final String DB_USERNAME = "ABinney";

    // Set my API / Database Password
    public static final String DB_PASSWORD = "DnwD770";

    // Base REST API URL construct
    public static String getBaseUrl() {
        if ("80".equals(SERVER_PORT) || SERVER_PORT.isEmpty()) {
            return "http://" + SERVER_IP + "/comp2000/coursework/";
        }
        return "http://" + SERVER_IP + ":" + SERVER_PORT + "/comp2000/coursework/";
    }
}
