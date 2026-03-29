package com.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meeting.entity.SmartDevice;
import com.meeting.entity.MeetingRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SmartDeviceMapper extends BaseMapper<SmartDevice> {

    @Select("SELECT * FROM meeting_room WHERE id = #{roomId} AND deleted = 0")
    MeetingRoom selectMeetingRoomById(Long roomId);
}
