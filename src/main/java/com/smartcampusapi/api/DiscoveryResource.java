package com.smartcampusapi.api;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.HashMap;
import java.util.Map;

@Path("/") // Resolves to the base /api/v1
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDiscoveryInfo(@Context UriInfo uriInfo) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("version", "v1.0");
        metadata.put("adminContact", "admin@smartcampus.ac.uk");
        
        // HATEOAS Links for dynamic discovery
        Map<String, String> links = new HashMap<>();
        String baseUri = uriInfo.getBaseUri().toString();
        links.put("rooms", baseUri + "rooms");
        links.put("sensors", baseUri + "sensors");
        
        metadata.put("_links", links);

        return Response.ok(metadata).build();
    }
}