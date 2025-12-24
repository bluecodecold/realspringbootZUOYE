package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.Appointment;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.AppointmentService;
import com.example.springbootzuoye.service.PrescriptionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Controller
public class PrescriptionPageController {

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private AppointmentService appointmentService;

    // 药方页面
    @GetMapping("/prescription")
    public String prescriptionPage(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        return "prescription";
    }

    // 药方管理页面
    @GetMapping("/prescription/manage")
    public String prescriptionManage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (currentUser.getRole() == User.UserRole.DOCTOR) {
            model.addAttribute("prescriptions", prescriptionService.getPrescriptionsByDoctor(currentUser));

            // 医生已预约患者（去重），用于开方选择
            List<Appointment> appts = appointmentService.findByDoctorId(currentUser.getId());
            List<User> doctorPatients = new ArrayList<>();
            LinkedHashSet<Long> seen = new LinkedHashSet<>();
            for (Appointment a : appts) {
                if (a.getPatient() != null && a.getPatient().getId() != null && seen.add(a.getPatient().getId())) {
                    doctorPatients.add(a.getPatient());
                }
            }
            model.addAttribute("doctorPatients", doctorPatients);
        } else if (currentUser.getRole() == User.UserRole.PATIENT) {
            model.addAttribute("prescriptions", prescriptionService.getPrescriptionsByPatientId(currentUser.getId()));
        } else {
            model.addAttribute("prescriptions", prescriptionService.getAllPrescriptions());
        }
        model.addAttribute("doctorId", currentUser.getId());

        return "prescription/manage";
    }

    // 创建药方页面
    @GetMapping("/prescription/create")
    public String createPrescription(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 只有医生可以创建药方
        if (currentUser.getRole() == User.UserRole.DOCTOR) {
            return "prescription/manage";
        }

        return "redirect:/dashboard";
    }
}

