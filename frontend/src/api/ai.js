import request from '@/utils/request'

/**
 * 发送AI聊天消息
 */
export function sendMessage(message) {
  return request({
    url: '/ai/chat',
    method: 'post',
    data: { message },
    timeout: 60000 // AI请求需要更长的超时时间，设置为60秒
  })
}
