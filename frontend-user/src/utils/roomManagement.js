import api from './api'

export const roomManagementApi = {
  // 创建会议室并自动识别设备
  createRoomWithDevices(data) {
    return api.post('/room-management/create', data)
  },

  // 更新会议室信息
  updateRoom(roomId, data) {
    return api.put(`/room-management/${roomId}`, data)
  },

  // 删除会议室
  deleteRoom(roomId) {
    return api.delete(`/room-management/${roomId}`)
  },

  // 获取会议室详情
  getRoomById(roomId) {
    return api.get(`/room-management/${roomId}`)
  },

  // 获取所有会议室
  getAllRooms() {
    return api.get('/room-management/list')
  },

  // 获取会议室设备
  getRoomDevices(roomId) {
    return api.get(`/room-management/${roomId}/devices`)
  },

  // 自动创建设备
  autoCreateDevices(roomId, deviceConfig) {
    return api.post(`/room-management/${roomId}/auto-create-devices`, deviceConfig)
  },

  // 删除会议室设备
  deleteRoomDevices(roomId) {
    return api.delete(`/room-management/${roomId}/devices`)
  }
}
