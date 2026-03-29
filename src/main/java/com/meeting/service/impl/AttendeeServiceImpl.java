package com.meeting.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meeting.entity.Attendee;
import com.meeting.mapper.AttendeeMapper;
import com.meeting.service.IAttendeeService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 参会人员服务实现类
 */
@Service
public class AttendeeServiceImpl extends ServiceImpl<AttendeeMapper, Attendee> implements IAttendeeService {

    @Override
    public void addAttendee(Attendee attendee) {
        if (attendee.getCreateTime() == null) {
            attendee.setCreateTime(LocalDateTime.now());
        }
        attendee.setUpdateTime(LocalDateTime.now());
        this.save(attendee);
    }

    @Override
    public List<Attendee> getAttendeesByReservationId(Long reservationId) {
        QueryWrapper<Attendee> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("reservation_id", reservationId)
                .orderByAsc("name");
        return this.list(queryWrapper);
    }

    @Override
    public boolean deleteAttendee(Long attendeeId) {
        Attendee attendee = this.getById(attendeeId);
        if (attendee != null) {
            attendee.setDeleted(1);
            attendee.setUpdateTime(LocalDateTime.now());
            return this.updateById(attendee);
        }
        return false;
    }

    @Override
    public void batchAddAttendees(List<Attendee> attendees) {
        LocalDateTime now = LocalDateTime.now();
        for (Attendee attendee : attendees) {
            if (attendee.getCreateTime() == null) {
                attendee.setCreateTime(now);
            }
            attendee.setUpdateTime(now);
        }
        this.saveBatch(attendees);
    }

    @Override
    public boolean updateAttendee(Attendee attendee) {
        attendee.setUpdateTime(LocalDateTime.now());
        return this.updateById(attendee);
    }

    @Override
    public boolean signAttendee(Long reservationId, String phone) {
        QueryWrapper<Attendee> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("reservation_id", reservationId)
                .eq("phone", phone)
                .eq("deleted", 0);

        Attendee attendee = this.getOne(queryWrapper);
        if (attendee != null) {
            if (attendee.getStatus() == 1) {
                throw new RuntimeException("该用户已签到");
            }
            attendee.setStatus(1);
            attendee.setSignTime(LocalDateTime.now());
            attendee.setUpdateTime(LocalDateTime.now());
            return this.updateById(attendee);
        }
        throw new RuntimeException("该手机号不在参会名单中");
    }

    @Override
    public AttendeeStats getStatistics(Long reservationId) {
        QueryWrapper<Attendee> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("reservation_id", reservationId)
                .eq("deleted", 0);

        List<Attendee> attendees = this.list(queryWrapper);
        int total = attendees.size();
        int checkedIn = 0;

        for (Attendee attendee : attendees) {
            if (attendee.getStatus() == 1) {
                checkedIn++;
            }
        }

        return new AttendeeStats(total, checkedIn, total - checkedIn);
    }
}
