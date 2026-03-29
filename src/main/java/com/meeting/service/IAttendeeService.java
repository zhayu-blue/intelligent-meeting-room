package com.meeting.service;

import com.meeting.entity.Attendee;
import java.util.List;

/**
 * 参会人员服务接口
 */
public interface IAttendeeService {

    /**
     * 添加参会人员
     */
    void addAttendee(Attendee attendee);

    /**
     * 获取预约的所有参会人员
     */
    List<Attendee> getAttendeesByReservationId(Long reservationId);

    /**
     * 删除参会人员
     */
    boolean deleteAttendee(Long attendeeId);

    /**
     * 批量添加参会人员
     */
    void batchAddAttendees(List<Attendee> attendees);
    /**
     * 更新参会人员信息
     */
    boolean updateAttendee(Attendee attendee);

    /**
     * 参会人员签到
     */
    boolean signAttendee(Long reservationId, String phone);

    /**
     * 获取统计信息
     */
    AttendeeStats getStatistics(Long reservationId);

    /**
     * 参会人员统计内部类
     */
    class AttendeeStats {
        private int total;
        private int checkedIn;
        private int notCheckedIn;

        public AttendeeStats(int total, int checkedIn, int notCheckedIn) {
            this.total = total;
            this.checkedIn = checkedIn;
            this.notCheckedIn = notCheckedIn;
        }

        public int getTotal() {
            return total;
        }

        public int getCheckedIn() {
            return checkedIn;
        }

        public int getNotCheckedIn() {
            return notCheckedIn;
        }
    }
}

