package com.meeting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.meeting.entity.Attendee;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AttendeeMapper extends BaseMapper<Attendee> {
}
