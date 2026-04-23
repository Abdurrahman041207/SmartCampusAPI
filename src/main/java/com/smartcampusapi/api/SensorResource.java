package com.smartcampusapi.api;

import com.smartcampusapi.datastore.InMemoryDataStore;
import com.smartcampusapi.exception.LinkedResourceNotFoundException;
import com.smartcampusapi.models.Sensor;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Path("/sensors")
public class SensorResource {

    private final InMemoryDataStore store = InMemoryDataStore.INSTANCE;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllSensors(@QueryParam("type") String type) {
    Collection<Sensor> sensors = store.getSensors().values();
    
    // If a type parameter was provided, filter the list
        if (type != null && !type.trim().isEmpty()) {
            List<Sensor> filteredSensors = new ArrayList<>();
            for (Sensor sensor : sensors) {
                if (type.equalsIgnoreCase(sensor.getType())) {
                    filteredSensors.add(sensor);
                }
            }
            return Response.ok(filteredSensors).build();
        }
    
    return Response.ok(sensors).build();
}

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor, @Context UriInfo uriInfo) {
        if (sensor == null || sensor.getId() == null || sensor.getRoomId() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity("{\"error\": \"Invalid sensor payload.\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
        }

        if (sensor.getRoomId() == null || !store.getRooms().containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException("Validation failed: Room ID '" + sensor.getRoomId() + "' does not exist.");
        }
        // If it passes validation, save the sensor
        store.saveSensor(sensor);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(sensor.getId()).build()).build();
    }
    

    @GET
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensor(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(sensor).build();
    }

    //SUB RESOURCE LOCATOR
    @Path("/{sensorId}/readings")
    public Object getSensorReadingsResource(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensor(sensorId);
        if (sensor == null) {
            // If the sensor is missing, halt the chain and return a 404 immediately
            throw new NotFoundException("Sensor not found with ID: " + sensorId);
        }
        
        // Hand off control to the child resource, passing the sensorId context
        return new SensorReadingResource(sensorId);
    }
}
