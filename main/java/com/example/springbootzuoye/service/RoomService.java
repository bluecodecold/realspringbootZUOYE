package com.example.springbootzuoye.service;

import com.example.springbootzuoye.entity.Room;
import com.example.springbootzuoye.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    public List<Room> findAll() {
        return roomRepository.findAll();
    }

    public Room create(Room room) {
        if (roomRepository.existsByName(room.getName())) {
            throw new RuntimeException("病房名称已存在");
        }
        normalizeRoom(room);
        room.setUpdateTime(LocalDateTime.now());
        return roomRepository.save(room);
    }

    public Room update(Long id, Room payload) {
        Room room = roomRepository.findById(id).orElseThrow(() -> new RuntimeException("病房不存在"));
        if (payload.getName() != null && !payload.getName().equals(room.getName())) {
            if (roomRepository.existsByName(payload.getName())) {
                throw new RuntimeException("病房名称已存在");
            }
            room.setName(payload.getName());
        }
        if (payload.getCapacity() != null) {
            room.setCapacity(payload.getCapacity());
        }
        if (payload.getOccupied() != null) {
            room.setOccupied(payload.getOccupied());
        }
        if (payload.getStatus() != null) {
            room.setStatus(payload.getStatus());
        }
        if (payload.getRemark() != null) {
            room.setRemark(payload.getRemark());
        }
        normalizeRoom(room);
        room.setUpdateTime(LocalDateTime.now());
        return roomRepository.save(room);
    }

    public void delete(Long id) {
        roomRepository.deleteById(id);
    }

    public UsageSummary usageSummary() {
        List<Room> rooms = roomRepository.findAll();
        int totalBeds = rooms.stream().mapToInt(r -> r.getCapacity() == null ? 0 : r.getCapacity()).sum();
        int occupiedBeds = rooms.stream().mapToInt(r -> r.getOccupied() == null ? 0 : r.getOccupied()).sum();
        int usage = totalBeds == 0 ? 0 : (int) Math.round(occupiedBeds * 100.0 / totalBeds);
        UsageSummary summary = new UsageSummary();
        summary.totalBeds = totalBeds;
        summary.occupiedBeds = occupiedBeds;
        summary.usageRate = usage;
        return summary;
    }

    private void normalizeRoom(Room room) {
        if (room.getCapacity() == null || room.getCapacity() < 0) {
            room.setCapacity(0);
        }
        if (room.getOccupied() == null || room.getOccupied() < 0) {
            room.setOccupied(0);
        }
        if (room.getOccupied() > room.getCapacity()) {
            room.setOccupied(room.getCapacity());
        }
        if (room.getStatus() == null) {
            room.setStatus(Room.Status.AVAILABLE);
        }
        if (room.getOccupied() >= room.getCapacity() && room.getCapacity() > 0) {
            room.setStatus(Room.Status.FULL);
        }
    }

    public static class UsageSummary {
        public int totalBeds;
        public int occupiedBeds;
        public int usageRate;
    }
}

