package com.smartcampusapi.config;


import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;


@ApplicationPath("/api/v1") // Sets the versioned base URI [cite: 78]
public class SmartCampusApplication extends Application {
    // The container scans for resources automatically[cite: 164].
}
