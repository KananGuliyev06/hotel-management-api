package com.example.roommanagement.controller;

import com.example.roommanagement.entity.RoomEntity;
import com.example.roommanagement.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomService;

    @PatchMapping("/{id}/maintenance")
    public RoomEntity updateRoomMaintenance(@PathVariable Long id) {
        return roomService.markRoomMaintenance(id);
    }

    @PatchMapping("/{id}/available")
    public RoomEntity finishRoomMaintenance(@PathVariable Long id) {
        return roomService.finishRoomMaintenance(id);
    }
}
