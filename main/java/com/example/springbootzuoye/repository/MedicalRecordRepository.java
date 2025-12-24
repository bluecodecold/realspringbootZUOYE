package com.example.springbootzuoye.repository;

import com.example.springbootzuoye.entity.MedicalRecord;
import com.example.springbootzuoye.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    Optional<MedicalRecord> findByRecordNumber(String recordNumber);
    List<MedicalRecord> findByPatient(User patient);
    List<MedicalRecord> findByDoctor(User doctor);
    List<MedicalRecord> findByPatientAndIsShared(User patient, Boolean isShared);

    List<MedicalRecord> findByPatientId(Long patientId);
    @Query("SELECT m FROM MedicalRecord m ORDER BY m.recordDate DESC")
    List<MedicalRecord> findAllOrderByRecordDateDesc();
    
    @Query("SELECT m FROM MedicalRecord m WHERE m.patient.realName LIKE %?1% OR m.doctor.realName LIKE %?1% OR m.recordNumber LIKE %?1%")
    List<MedicalRecord> findByKeyword(String keyword);


}