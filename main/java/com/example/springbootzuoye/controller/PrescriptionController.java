package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.Prescription;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.PrescriptionService;
import com.example.springbootzuoye.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {
    
    @Autowired
    private PrescriptionService prescriptionService;
    
    @Autowired
    private UserService userService;
    
    @PostMapping
    public ResponseEntity<?> createPrescription(@RequestBody CreatePrescriptionRequest req, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != User.UserRole.DOCTOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("无权限");
        }

        if (req.getPatientId() == null || req.getMedicines() == null || req.getMedicines().isEmpty()) {
            return ResponseEntity.badRequest().body("缺少必填项");
        }

        try {
            User doctor = userService.findById(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException("医生不存在"));
            User patient = userService.findById(req.getPatientId())
                    .orElseThrow(() -> new RuntimeException("患者不存在"));

            Prescription prescription = new Prescription();
            prescription.setDoctor(doctor);
            prescription.setPatient(patient);
            prescription.setMedicines(req.getMedicines());
            prescription.setDosage(req.getDosage());
            prescription.setNotes(req.getNotes());

            Prescription newPrescription = prescriptionService.createPrescription(prescription);
            return ResponseEntity.ok(newPrescription);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Prescription> updatePrescription(@PathVariable Long id, @RequestBody Prescription prescriptionDetails) {
        try {
            Prescription updatedPrescription = prescriptionService.updatePrescription(id, prescriptionDetails);
            return ResponseEntity.ok(updatedPrescription);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updatePrescriptionStatus(@PathVariable Long id,
                                                      @RequestParam Prescription.PrescriptionStatus status,
                                                      HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() == User.UserRole.PATIENT) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("无权限");
        }

        try {
            Prescription target = prescriptionService.getPrescriptionById(id);
            // 医生只能操作自己的处方；管理员放行
            if (currentUser.getRole() == User.UserRole.DOCTOR &&
                (target.getDoctor() == null || !target.getDoctor().getId().equals(currentUser.getId()))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("无权操作该处方");
            }

            Prescription updatedPrescription = prescriptionService.updatePrescriptionStatus(id, status);
            return ResponseEntity.ok(updatedPrescription);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Prescription> getPrescription(@PathVariable Long id) {
        try {
            Prescription prescription = prescriptionService.getPrescriptionById(id);
            return ResponseEntity.ok(prescription);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/no/{prescriptionNo}")
    public ResponseEntity<Prescription> getPrescriptionByNo(@PathVariable String prescriptionNo) {
        try {
            Prescription prescription = prescriptionService.getPrescriptionByNo(prescriptionNo);
            return ResponseEntity.ok(prescription);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Prescription>> getPatientPrescriptions(@PathVariable Long patientId) {
        User patient = userService.findById(patientId)
            .orElseThrow(() -> new RuntimeException("患者不存在"));
        List<Prescription> prescriptions = prescriptionService.getPrescriptionsByPatient(patient);
        return ResponseEntity.ok(prescriptions);
    }
    
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<Prescription>> getDoctorPrescriptions(@PathVariable Long doctorId) {
        User doctor = userService.findById(doctorId)
            .orElseThrow(() -> new RuntimeException("医生不存在"));
        List<Prescription> prescriptions = prescriptionService.getPrescriptionsByDoctor(doctor);
        return ResponseEntity.ok(prescriptions);
    }
    
    @GetMapping("/pending")
    public ResponseEntity<List<Prescription>> getPendingPrescriptions() {
        List<Prescription> prescriptions = prescriptionService.getPendingPrescriptions();
        return ResponseEntity.ok(prescriptions);
    }
    
    @GetMapping
    public ResponseEntity<List<Prescription>> getAllPrescriptions() {
        List<Prescription> prescriptions = prescriptionService.getAllPrescriptions();
        return ResponseEntity.ok(prescriptions);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Prescription>> searchPrescriptions(@RequestParam String keyword) {
        List<Prescription> prescriptions = prescriptionService.searchPrescriptions(keyword);
        return ResponseEntity.ok(prescriptions);
    }

    // --- DTO ---
    public static class CreatePrescriptionRequest {
        private Long patientId;
        private String medicines;
        private String dosage;
        private String notes;

        public Long getPatientId() { return patientId; }
        public void setPatientId(Long patientId) { this.patientId = patientId; }
        public String getMedicines() { return medicines; }
        public void setMedicines(String medicines) { this.medicines = medicines; }
        public String getDosage() { return dosage; }
        public void setDosage(String dosage) { this.dosage = dosage; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}