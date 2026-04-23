package com.smartcampusapi.api;

import com.smartcampusapi.datastore.InMemoryDataStore;
import com.smartcampusapi.exception.SensorUnavailableException;
import com.smartcampusapi.models.Sensor;
import com.smartcampusapi.models.SensorReading;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;
import java.util.UUID;

public class SensorReadingResource {

    private final String sensorId;
    private final InMemoryDataStore store = InMemoryDataStore.INSTANCE;

    // Constructor injected with the context from the parent locator
    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllReadings() {
        // The sensorId is safely stored in the class instance
        List<SensorReading> readings = store.getReadings(sensorId);
        return Response.ok(readings).build();
    }


    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading, @Context UriInfo uriInfo) {
        if (reading == null) {
            return Response.status(Response.Status.BAD_REQUEST)
            .entity("{\"error\": \"Invalid reading payload.\"}")
            .type(MediaType.APPLICATION_JSON)
            .build();
        }

        Sensor parentSensor = store.getSensor(sensorId);
        if (parentSensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
            .entity("{\"error\": \"Sensor not found.\"}")
            .type(MediaType.APPLICATION_JSON)
            .build();
        }

        String status = parentSensor.getStatus();
        if (status != null && (status.equalsIgnoreCase("OFFLINE") || status.equalsIgnoreCase("MAINTENANCE"))) {
            throw new SensorUnavailableException("Cannot accept readings. Sensor " + sensorId + " is currently " + status.toUpperCase() + ".");
        }

        if (reading.getId() == null) {
            reading.setId(UUID.randomUUID().toString());
        }
        store.addReading(sensorId, reading);
        parentSensor.setCurrentValue(reading.getValue());
        store.saveSensor(parentSensor);

        return Response.created(uriInfo.getAbsolutePathBuilder().path(reading.getId()).build()).build();
    }

        
    }