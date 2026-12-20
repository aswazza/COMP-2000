package com.example.myapplication.model;

public class RoomModel {
    private String id;
    private String roomName;
    private String roomType;
    private String roomSize;
    private String status;

    public RoomModel(String id, String roomName, String roomType, String roomSize, String status) {
        this.id = id;
        this.roomName = roomName;
        this.roomType = roomType;
        this.roomSize = roomSize;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public String getRoomSize() { return roomSize; }
    public void setRoomSize(String roomSize) { this.roomSize = roomSize; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
