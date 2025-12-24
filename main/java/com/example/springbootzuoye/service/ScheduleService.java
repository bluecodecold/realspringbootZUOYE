package com.example.springbootzuoye.service;

import com.example.springbootzuoye.entity.Schedule;
import com.example.springbootzuoye.entity.ScheduleStatus;
import com.example.springbootzuoye.entity.ShiftType;
import com.example.springbootzuoye.repository.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepository;

    // 1. 查找所有
    public List<Schedule> findAll() {
        return normalizeStatus(scheduleRepository.findAll());
    }

    // 2. 根据医生ID查找
    public List<Schedule> findByDoctorId(Long doctorId) {
        return normalizeStatus(scheduleRepository.findByDoctorId(doctorId));
    }

    // 3. 查找所有待审核的请假
    public List<Schedule> findPendingLeaves() {
        return scheduleRepository.findByStatus(ScheduleStatus.LEAVE_PENDING);
    }

    // 4. 保存
    public void save(Schedule schedule) {
        if (schedule.getStatus() == null) {
            schedule.setStatus(ScheduleStatus.NORMAL);
        }
        scheduleRepository.save(schedule);
    }

    // 5. 申请请假
    public void applyForLeave(Long id, String reason) {
        // 使用 .orElse(null) 防止报错，虽然最好是用 .orElseThrow
        Schedule s = scheduleRepository.findById(id).orElse(null);
        if (s != null) {
            if (s.getStatus() == null) {
                s.setStatus(ScheduleStatus.NORMAL);
            }
            s.setStatus(ScheduleStatus.LEAVE_PENDING);
            s.setLeaveReason(reason);
            // 如果你想存 reason，需要在 Schedule 实体里加 private String leaveReason;
            scheduleRepository.save(s);
        }
    }

    // 6. 批准请假
    public Schedule approveLeave(Long id) {
        Schedule s = scheduleRepository.findById(id).orElse(null);
        if (s != null) {
            s.setStatus(ScheduleStatus.LEAVE_APPROVED);
            return scheduleRepository.save(s);
        }
        return null;
    }

    // 6.1 驳回请假
    public Schedule rejectLeave(Long id) {
        Schedule s = scheduleRepository.findById(id).orElse(null);
        if (s != null) {
            s.setStatus(ScheduleStatus.NORMAL);
            s.setLeaveReason(null);
            return scheduleRepository.save(s);
        }
        return null;
    }

    // 7. 寻找替补
    public Schedule findAvailableSchedule(LocalDate date, ShiftType shift) {
        List<Schedule> candidates = scheduleRepository.findByDateAndShiftTypeAndStatus(date, shift, ScheduleStatus.NORMAL);
        for (Schedule s : candidates) {
            if (s.getBookedCount() < s.getMaxCount()) {
                return s;
            }
        }
        return null;
    }

    // 8. 增加预约数
    public void incrementBookedCount(Long id) {
        Schedule s = scheduleRepository.findById(id).orElse(null);
        if (s != null) {
            s.setBookedCount(s.getBookedCount() + 1);
            scheduleRepository.save(s);
        }
    }

    // 将 status 为空的记录补为 NORMAL，避免前端过滤后无数据
    private List<Schedule> normalizeStatus(List<Schedule> schedules) {
        boolean changed = false;
        for (Schedule s : schedules) {
            if (s.getStatus() == null) {
                s.setStatus(ScheduleStatus.NORMAL);
                changed = true;
            }
        }
        if (changed) {
            scheduleRepository.saveAll(schedules);
        }
        return schedules;
    }
}