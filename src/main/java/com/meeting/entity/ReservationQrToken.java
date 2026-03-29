package com.meeting.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("reservation_qr_token")
public class ReservationQrToken {
    /**
     * 每一条 QR Token 绑定的 id 用于唯一标识每一条 ReservationQrToken 记录
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 表示当前 QR Token 属于哪一次预约。
     */
    @TableField("reservation_id")
    private Long reservationId;

    /**
     * 预约二维码的 token，用于用户扫码签到
     **/
    @TableField("token")
    private String token;

    /**
     * 预约二维码的 token 的过期时间
     **/
    @TableField("expire_time")
    private LocalDateTime expireTime;

    /**
     * 预约二维码的 token 的签到状态
     **/
    @TableField("signed")
    private Integer signed; // 0=未签到，1=已签到

    /**
     * 预约二维码的 token 的创建时间
     **/
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 删除标记
     **/
    @TableField("deleted")
    private Integer deleted; // 0=未删除，1=已删除
    
    /**
     * 签到时间
     **/
    @TableField("sign_time")
    private LocalDateTime signTime;
}
