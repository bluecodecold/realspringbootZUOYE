package com.example.springbootzuoye.service;

import com.example.springbootzuoye.entity.Prescription;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PrescriptionService {
    
    @Autowired
    private PrescriptionRepository prescriptionRepository;
    
    public Prescription createPrescription(Prescription prescription) {
        String prescriptionNo = "RX" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        prescription.setPrescriptionNo(prescriptionNo);
        prescription.setCreateTime(LocalDateTime.now());
        prescription.setUpdateTime(LocalDateTime.now());
        return prescriptionRepository.save(prescription);
    }
    
    public Prescription updatePrescription(Long id, Prescription prescriptionDetails) {
        Prescription prescription = prescriptionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("处方不存在"));
        
        prescription.setMedicines(prescriptionDetails.getMedicines());
        prescription.setDosage(prescriptionDetails.getDosage());
        prescription.setNotes(prescriptionDetails.getNotes());
        prescription.setUpdateTime(LocalDateTime.now());
        
        return prescriptionRepository.save(prescription);
    }
    
    public Prescription updatePrescriptionStatus(Long id, Prescription.PrescriptionStatus status) {
        Prescription prescription = prescriptionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("处方不存在"));
        
        prescription.setStatus(status);
        prescription.setUpdateTime(LocalDateTime.now());
        
        return prescriptionRepository.save(prescription);
    }
    
    public void deletePrescription(Long id) {
        prescriptionRepository.deleteById(id);
    }
    
    public Prescription getPrescriptionById(Long id) {
        return prescriptionRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("处方不存在"));
    }
    
    public Prescription getPrescriptionByNo(String prescriptionNo) {
        return prescriptionRepository.findByPrescriptionNo(prescriptionNo)
            .orElseThrow(() -> new RuntimeException("处方不存在"));
    }
    
    public List<Prescription> getPrescriptionsByPatient(User patient) {
        return prescriptionRepository.findByPatient(patient);
    }

    public List<Prescription> getPrescriptionsByPatientId(Long patientId) {
        return prescriptionRepository.findByPatientIdOrderByCreateTimeDesc(patientId);
    }
    
    public List<Prescription> getPrescriptionsByDoctor(User doctor) {
        return prescriptionRepository.findByDoctor(doctor);
    }
    
    public List<Prescription> getPrescriptionsByStatus(Prescription.PrescriptionStatus status) {
        return prescriptionRepository.findByStatus(status);
    }
    
    public List<Prescription> getPendingPrescriptions() {
        return prescriptionRepository.findByStatus(Prescription.PrescriptionStatus.PENDING);
    }
    
    public List<Prescription> getAllPrescriptions() {
        return prescriptionRepository.findAllOrderByCreateTimeDesc();
    }
    
    public List<Prescription> searchPrescriptions(String keyword) {
        return prescriptionRepository.findByKeyword(keyword);
    }
}