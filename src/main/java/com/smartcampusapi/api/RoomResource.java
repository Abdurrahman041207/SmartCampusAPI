package com.smartcampusapi.api;


import com.smartcampusapi.exception.RoomNotEmptyException;
import com.smartcampusapi.datastore.InMemoryDataStore;
import com.smartcampusapi.models.Room;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;

import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.Collection;

@Path("/rooms")
public class RoomResource {

    // Accessing thread-safe Singleton store
    private final InMemoryDataStore store = InMemoryDataStore.INSTANCE;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllRooms() {
        Collection<Room> rooms = store.getRooms().values();
        return Response.ok(rooms).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room,@Context UriInfo uriInfo) {
        if (room == null || room.getId() == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid room payload").build();
        }
        store.saveRoom(room);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(room.getId()).build()).build();
    }

    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = store.getRoom(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(room).build();
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = store.getRoom(roomId);
        // returning 204 No Content maintains the idempotent nature of DELETE.
        if (room == null) {
            return Response.noContent().build(); 
        }

        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            // Throw custom exception mapped to 409 Conflict via ExceptionMapper
           throw new RoomNotEmptyException("Cannot delete room: active sensors are still assigned.");
        }

        // Remove from the ConcurrentHashMap atomically
        store.deleteRoom(roomId);
        
        return Response.noContent().build();
    }
}