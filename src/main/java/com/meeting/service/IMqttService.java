package com.meeting.service;

import com.meeting.entity.SmartDevice;
import java.util.Map;

/**
 * MQTT服务接口
 */
public interface IMqttService {

    /**
     * 发送设备控制命令
     */
    void sendDeviceControl(SmartDevice device);

    /**
     * 发送设备状态查询
     */
    void sendDeviceStatusQuery(Long deviceId);

    /**
     * 发布消息到指定主题
     */
    boolean publish(String topic, Map<String, Object> payload);

    /**
     * 连接MQTT服务器
     */
    boolean connect();

    /**
     * 断开MQTT连接
     */
    void disconnect();

    /**
     * 检查连接状态
     */
    boolean isConnected();

    /**
     * 订阅设备主题
     */
    void subscribeToDeviceTopic(Long deviceId);

    /**
     * 取消订阅设备主题
     */
    void unsubscribeFromDeviceTopic(Long deviceId);
}
