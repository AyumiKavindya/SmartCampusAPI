package com.smartcampus.resource;

import com.smartcampus.model.Room;
import com.smartcampus.store.DataStore;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.*;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    @GET
    public Response getAllRooms() {
        List<Room> roomList = new ArrayList<>(DataStore.rooms.values());
        return Response.ok(roomList).build();
    }

    @POST
    public Response createRoom(Room room) {
        if (room.getId() == null || room.getId().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Room ID is required");
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(error).build();
        }
        if (DataStore.rooms.containsKey(room.getId())) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Room with this ID already exists");
            return Response.status(Response.Status.CONFLICT)
                    .entity(error).build();
        }
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }
        DataStore.rooms.put(room.getId(), room);
        return Response.status(Response.Status.CREATED)
                .entity(room).build();
    }

    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.rooms.get(roomId);
        if (room == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Room not found: " + roomId);
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(error).build();
        }
        return Response.ok(room).build();
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.rooms.get(roomId);
        if (room == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Room not found: " + roomId);
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(error).build();
        }
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Cannot delete room it still has active sensors");
            error.put("sensorCount", room.getSensorIds().size());
            error.put("sensorIds", room.getSensorIds());
            return Response.status(Response.Status.CONFLICT)
                    .entity(error).build();
        }
        DataStore.rooms.remove(roomId);
        Map<String, String> msg = new HashMap<>();
        msg.put("message", "Room deleted successfully");
        msg.put("id", roomId);
        return Response.ok(msg).build();
    }
}