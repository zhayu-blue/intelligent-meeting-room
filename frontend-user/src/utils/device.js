import api from './api'

export const deviceApi = {
  // 获取所有设备
  getAllDevices() {
    return api.get('/device/list')
  },

  // 根据会议室ID获取设备
  getDevicesByRoomId(roomId) {
    return api.get(`/device/room/${roomId}`)
  },

  // 根据设备ID获取设备详情
  getDeviceById(id) {
    return api.get(`/device/${id}`)
  },

  // 控制设备
  controlDevice(data) {
    return api.post('/device/control', data)
  },

  // 开启设备
  turnOnDevice(id) {
    return api.post(`/device/${id}/turn-on`)
  },

  // 关闭设备
  turnOffDevice(id) {
    return api.post(`/device/${id}/turn-off`)
  },

  // 设置设备值
  setDeviceValue(id, value) {
    return api.put(`/device/${id}/value?value=${value}`)
  },

  // 设置设备模式
  setDeviceMode(id, mode) {
    return api.put(`/device/${id}/mode?mode=${mode}`)
  },

  // 根据设备类型获取设备
  getDevicesByType(deviceType) {
    return api.get(`/device/type/${deviceType}`)
  },

  // 检查设备在线状态
  checkDeviceOnline(id) {
    return api.get(`/device/${id}/online`)
  },

  // 广播控制
  broadcastControl(deviceType, status, value) {
    let url = `/device/broadcast/${deviceType}?status=${status}`
    if (value !== undefined) {
      url += `&value=${value}`
    }
    return api.post(url)
  },

  // 创建设备
  createDevice(data) {
    return api.post('/device/create', data)
  },

  // 删除设备
  deleteDevice(id) {
    return api.delete(`/device/${id}`)
  }
}
