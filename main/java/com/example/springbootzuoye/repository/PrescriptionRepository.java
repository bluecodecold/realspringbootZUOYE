package com.example.springbootzuoye.repository;

import com.example.springbootzuoye.entity.Prescription;
import com.example.springbootzuoye.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    Optional<Prescription> findByPrescriptionNo(String prescriptionNo);
    List<Prescription> findByPatient(User patient);
    List<Prescription> findByPatientIdOrderByCreateTimeDesc(Long patientId);
    List<Prescription> findByDoctor(User doctor);
    List<Prescription> findByStatus(Prescription.PrescriptionStatus status);
    List<Prescription> findByPatientAndStatus(User patient, Prescription.PrescriptionStatus status);
    List<Prescription> findByDoctorAndStatus(User doctor, Prescription.PrescriptionStatus status);
    
    @Query("SELECT p FROM Prescription p ORDER BY p.createTime DESC")
    List<Prescription> findAllOrderByCreateTimeDesc();
    
    @Query("SELECT p FROM Prescription p WHERE p.patient.realName LIKE %?1% OR p.doctor.realName LIKE %?1% OR p.prescriptionNo LIKE %?1%")
    List<Prescription> findByKeyword(String keyword);
}