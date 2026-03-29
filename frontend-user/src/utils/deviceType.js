import api from './api'

export const deviceTypeApi = {
  // 获取所有启用的设备类型
  getAllEnabledDeviceTypes() {
    return api.get('/device-type/list')
  },

  // 根据ID获取设备类型
  getDeviceTypeById(id) {
    return api.get(`/device-type/${id}`)
  },

  // 根据代码获取设备类型
  getDeviceTypeByCode(typeCode) {
    return api.get(`/device-type/code/${typeCode}`)
  },

  // 创建设备类型
  createDeviceType(data) {
    return api.post('/device-type/create', data)
  },

  // 更新设备类型
  updateDeviceType(id, data) {
    return api.put(`/device-type/${id}`, data)
  },

  // 删除设备类型
  deleteDeviceType(id) {
    return api.delete(`/device-type/${id}`)
  }
}
