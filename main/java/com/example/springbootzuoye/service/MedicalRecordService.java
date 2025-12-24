package com.example.springbootzuoye.service;

import com.example.springbootzuoye.entity.MedicalRecord;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.repository.MedicalRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MedicalRecordService {
    
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;
    
    public MedicalRecord createMedicalRecord(MedicalRecord medicalRecord) {
        String recordNumber = "MR" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        medicalRecord.setRecordNumber(recordNumber);
        medicalRecord.setRecordDate(LocalDateTime.now());
        medicalRecord.setUpdateTime(LocalDateTime.now());
        medicalRecord.setIsShared(false);
        
        return medicalRecordRepository.save(medicalRecord);
    }
    
    public MedicalRecord updateMedicalRecord(Long id, MedicalRecord recordDetails) {
        MedicalRecord record = medicalRecordRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("病历不存在"));
        
        record.setChiefComplaint(recordDetails.getChiefComplaint());
        record.setPresentIllness(recordDetails.getPresentIllness());
        record.setPastHistory(recordDetails.getPastHistory());
        record.setPhysicalExam(recordDetails.getPhysicalExam());
        record.setDiagnosis(recordDetails.getDiagnosis());
        record.setTreatment(recordDetails.getTreatment());
        record.setUpdateTime(LocalDateTime.now());
        
        return medicalRecordRepository.save(record);
    }
    
    public MedicalRecord shareMedicalRecord(Long id) {
        MedicalRecord record = medicalRecordRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("病历不存在"));
        
        record.setIsShared(true);
        record.setUpdateTime(LocalDateTime.now());
        
        return medicalRecordRepository.save(record);
    }
    
    public MedicalRecord unshareMedicalRecord(Long id) {
        MedicalRecord record = medicalRecordRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("病历不存在"));
        
        record.setIsShared(false);
        record.setUpdateTime(LocalDateTime.now());
        
        return medicalRecordRepository.save(record);
    }
    
    public void deleteMedicalRecord(Long id) {
        medicalRecordRepository.deleteById(id);
    }
    
    public MedicalRecord getMedicalRecordById(Long id) {
        return medicalRecordRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("病历不存在"));
    }
    
    public MedicalRecord getMedicalRecordByNumber(String recordNumber) {
        return medicalRecordRepository.findByRecordNumber(recordNumber)
            .orElseThrow(() -> new RuntimeException("病历不存在"));
    }
    
    public List<MedicalRecord> getRecordsByPatient(User patient) {
        return medicalRecordRepository.findByPatient(patient);
    }
    
    public List<MedicalRecord> getRecordsByDoctor(User doctor) {
        return medicalRecordRepository.findByDoctor(doctor);
    }
    
    public List<MedicalRecord> getSharedRecordsByPatient(User patient) {
        return medicalRecordRepository.findByPatientAndIsShared(patient, true);
    }
    
    public List<MedicalRecord> getAllMedicalRecords() {
        return medicalRecordRepository.findAllOrderByRecordDateDesc();
    }
    
    public List<MedicalRecord> searchMedicalRecords(String keyword) {
        return medicalRecordRepository.findByKeyword(keyword);
    }

    public List<MedicalRecord> getMedicalRecordsByPatientId(Long patientId) {
        // 调用 Repository 层去查数据库
        return medicalRecordRepository.findByPatientId(patientId);
    }
}