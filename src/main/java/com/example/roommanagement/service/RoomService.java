package com.example.roommanagement.service;

import com.example.roommanagement.Exceptions.InvalidStatusTransitionException;
import com.example.roommanagement.Exceptions.RoomNotFoundException;
import com.example.roommanagement.entity.RoomEntity;
import com.example.roommanagement.enums.RoomStatus;
import com.example.roommanagement.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class RoomService {
    private final RoomRepository roomRepository;

    public List<RoomEntity> getAllRooms() {
        return roomRepository.findAll();
    }

    public RoomEntity getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RoomNotFoundException("Room with id " + id + " not found"));
    }

    @Transactional
    public RoomEntity markRoomMaintenance(Long id) {
        RoomEntity room = getRoomById(id);
        if (room.getRoomStatus() == RoomStatus.OCCUPIED) {
            throw new InvalidStatusTransitionException("Occupied room cannot be marked for maintenance");
        }
        room.setRoomStatus(RoomStatus.MAINTENANCE);
        return roomRepository.save(room);
    }

    @Transactional
    public RoomEntity finishRoomMaintenance(Long id) {
        RoomEntity room = getRoomById(id);
        if (room.getRoomStatus() != RoomStatus.MAINTENANCE) {
            throw new InvalidStatusTransitionException("Only a room with MAINTENANCE status can be marked as available");
        }
        room.setRoomStatus(RoomStatus.AVAILABLE);
        return roomRepository.save(room);
    }
}
