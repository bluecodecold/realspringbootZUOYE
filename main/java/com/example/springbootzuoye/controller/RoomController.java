package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.Room;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.RoomService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room-manage")
public class RoomController {

    @Autowired
    private RoomService roomService;

    private boolean isAdmin(User u) {
        return u != null && u.getRole() == User.UserRole.ADMIN;
    }

    @GetMapping
    public List<Room> list() {
        return roomService.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Room room, HttpSession session) {
        User current = (User) session.getAttribute("currentUser");
        if (!isAdmin(current)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("无权限");
        }
        try {
            return ResponseEntity.ok(roomService.create(room));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Room room, HttpSession session) {
        User current = (User) session.getAttribute("currentUser");
        if (!isAdmin(current)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("无权限");
        }
        try {
            return ResponseEntity.ok(roomService.update(id, room));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session) {
        User current = (User) session.getAttribute("currentUser");
        if (!isAdmin(current)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("无权限");
        }
        roomService.delete(id);
        return ResponseEntity.ok().build();
    }
}

