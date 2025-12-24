package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.MedicalRecord;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.AppointmentService;
import com.example.springbootzuoye.service.MedicalRecordService;
import com.example.springbootzuoye.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class MedicalRecordPageController {

    @Autowired
    private MedicalRecordService medicalRecordService;

    @Autowired
    private UserService userService;

    @Autowired
    private AppointmentService appointmentService;

    // 病历页面 - 根据角色返回不同页面
    @GetMapping("/medical-record")
    public String medicalRecordPage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 根据角色返回不同页面
        switch (currentUser.getRole()) {
            case PATIENT:
                // 患者查看自己的病历
                List<MedicalRecord> patientRecords = medicalRecordService.getRecordsByPatient(currentUser);
                model.addAttribute("records", patientRecords);
                return "patient/medical-record";
            case DOCTOR:
                // 医生查看自己创建的病历
                List<MedicalRecord> doctorRecords = medicalRecordService.getRecordsByDoctor(currentUser);
                model.addAttribute("records", doctorRecords);
                // 加载患者列表用于创建病历
                model.addAttribute("patients", userService.getActiveUsersByRole(User.UserRole.PATIENT));
                // 加载医生的待就诊预约，用于从预约创建病历
                model.addAttribute("appointments", appointmentService.findByDoctorId(currentUser.getId()));
                return "doctor/medical-record";
            case ADMIN:
                // 管理员也看医生视角的管理页
                List<MedicalRecord> allRecords = medicalRecordService.getAllMedicalRecords();
                model.addAttribute("records", allRecords);
                model.addAttribute("patients", userService.getActiveUsersByRole(User.UserRole.PATIENT));
                model.addAttribute("doctors", userService.getActiveUsersByRole(User.UserRole.DOCTOR));
                return "doctor/medical-record";
            default:
                return "redirect:/login";
        }
    }

    // 病历管理页面
    @GetMapping("/medical-record/manage")
    public String medicalRecordManage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 医生和管理员可以管理病历
        if (currentUser.getRole() == User.UserRole.DOCTOR || 
            currentUser.getRole() == User.UserRole.ADMIN) {
            
            List<MedicalRecord> records;
            if (currentUser.getRole() == User.UserRole.ADMIN) {
                // 管理员查看所有病历
                records = medicalRecordService.getAllMedicalRecords();
                // 加载医生和患者列表
                model.addAttribute("doctors", userService.getActiveUsersByRole(User.UserRole.DOCTOR));
            } else {
                // 医生查看自己创建的病历
                records = medicalRecordService.getRecordsByDoctor(currentUser);
            }
            
            model.addAttribute("records", records);
            // 加载患者列表用于创建病历
            model.addAttribute("patients", userService.getActiveUsersByRole(User.UserRole.PATIENT));
            
            return "doctor/medical-record";
        }

        return "redirect:/medical-record";
    }

    // 创建病历页面
    @GetMapping("/medical-record/create")
    public String createMedicalRecord(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 只有医生和管理员可以创建病历
        if (currentUser.getRole() == User.UserRole.DOCTOR || 
            currentUser.getRole() == User.UserRole.ADMIN) {
            // 加载患者列表
            model.addAttribute("patients", userService.getActiveUsersByRole(User.UserRole.PATIENT));
            if (currentUser.getRole() == User.UserRole.ADMIN) {
                // 管理员还需要加载医生列表
                model.addAttribute("doctors", userService.getActiveUsersByRole(User.UserRole.DOCTOR));
            }
            return "doctor/medical-record";
        }

        return "redirect:/dashboard";
    }
}

