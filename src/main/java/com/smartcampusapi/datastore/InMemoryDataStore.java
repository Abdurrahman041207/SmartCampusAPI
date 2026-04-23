package com.smartcampusapi.datastore;

import com.smartcampusapi.models.Room;
import com.smartcampusapi.models.Sensor;
import com.smartcampusapi.models.SensorReading;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public enum InMemoryDataStore {
    INSTANCE;

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, Sensor> sensors = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> sensorReadings = new ConcurrentHashMap<>();

    //ROOM LOGIC
    public Map<String, Room> getRooms() { return Collections.unmodifiableMap(rooms); }
    public Room getRoom(String id) { return rooms.get(id); }
    public void saveRoom(Room room) { rooms.put(room.getId(), room); }
    public void deleteRoom(String id) { rooms.remove(id); }


    //SENSOR LOGIC
    public Map<String, Sensor> getSensors() { return Collections.unmodifiableMap(sensors); }
    public Sensor getSensor(String id) { return sensors.get(id); }
    public void saveSensor(Sensor sensor) { 
        sensors.put(sensor.getId(), sensor); 
        Room room = rooms.get(sensor.getRoomId());
        if (room != null) {
            if (!room.getSensorIds().contains(sensor.getId())) {
                room.getSensorIds().add(sensor.getId());
            }
        }
    }
    
    //SENSOR READING LOGIC
    public void addReading(String sensorId, SensorReading reading) {
        sensorReadings.computeIfAbsent(sensorId, k -> new CopyOnWriteArrayList<>())
                      .add(reading);
    }
    
    public List<SensorReading> getReadings(String sensorId) {
        return sensorReadings.getOrDefault(sensorId, new CopyOnWriteArrayList<>());
    }
}