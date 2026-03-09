import request from './index'

export const adminApi = {
  // 手动触发爬虫
  triggerCrawler() {
    return request({
      url: '/api/admin/crawler/trigger',
      method: 'post'
    })
  },
  // 获取爬虫状态
  getCrawlerStatus() {
    return request({
      url: '/api/admin/crawler/status',
      method: 'get'
    })
  }
}