package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.MedicalRecord;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.MedicalRecordService;
import com.example.springbootzuoye.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {
    
    @Autowired
    private MedicalRecordService medicalRecordService;
    
    @Autowired
    private UserService userService;
    
    @PostMapping
    public ResponseEntity<MedicalRecord> createMedicalRecord(@RequestBody MedicalRecord medicalRecord, @RequestParam Long doctorId) {
        try {
            User doctor = userService.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("医生不存在"));
            medicalRecord.setDoctor(doctor);
            MedicalRecord newRecord = medicalRecordService.createMedicalRecord(medicalRecord);
            return ResponseEntity.ok(newRecord);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<MedicalRecord> updateMedicalRecord(@PathVariable Long id, @RequestBody MedicalRecord recordDetails) {
        try {
            MedicalRecord updatedRecord = medicalRecordService.updateMedicalRecord(id, recordDetails);
            return ResponseEntity.ok(updatedRecord);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}/share")
    public ResponseEntity<MedicalRecord> shareMedicalRecord(@PathVariable Long id) {
        try {
            MedicalRecord updatedRecord = medicalRecordService.shareMedicalRecord(id);
            return ResponseEntity.ok(updatedRecord);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}/unshare")
    public ResponseEntity<MedicalRecord> unshareMedicalRecord(@PathVariable Long id) {
        try {
            MedicalRecord updatedRecord = medicalRecordService.unshareMedicalRecord(id);
            return ResponseEntity.ok(updatedRecord);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<MedicalRecord> getMedicalRecord(@PathVariable Long id) {
        try {
            MedicalRecord record = medicalRecordService.getMedicalRecordById(id);
            return ResponseEntity.ok(record);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/no/{recordNumber}")
    public ResponseEntity<MedicalRecord> getMedicalRecordByNumber(@PathVariable String recordNumber) {
        try {
            MedicalRecord record = medicalRecordService.getMedicalRecordByNumber(recordNumber);
            return ResponseEntity.ok(record);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<MedicalRecord>> getPatientMedicalRecords(@PathVariable Long patientId) {
        User patient = userService.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在"));
        List<MedicalRecord> records = medicalRecordService.getRecordsByPatient(patient);
        return ResponseEntity.ok(records);
    }
    
    @GetMapping("/patient/{patientId}/shared")
    public ResponseEntity<List<MedicalRecord>> getSharedPatientMedicalRecords(@PathVariable Long patientId) {
        User patient = userService.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在"));
        List<MedicalRecord> records = medicalRecordService.getSharedRecordsByPatient(patient);
        return ResponseEntity.ok(records);
    }
    
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<MedicalRecord>> getDoctorMedicalRecords(@PathVariable Long doctorId) {
        User doctor = userService.findById(doctorId)
            .orElseThrow(() -> new RuntimeException("医生不存在"));
        List<MedicalRecord> records = medicalRecordService.getRecordsByDoctor(doctor);
        return ResponseEntity.ok(records);
    }
    
    @GetMapping
    public ResponseEntity<List<MedicalRecord>> getAllMedicalRecords() {
        List<MedicalRecord> records = medicalRecordService.getAllMedicalRecords();
        return ResponseEntity.ok(records);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<MedicalRecord>> searchMedicalRecords(@RequestParam String keyword) {
        List<MedicalRecord> records = medicalRecordService.searchMedicalRecords(keyword);
        return ResponseEntity.ok(records);
    }
}