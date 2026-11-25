/**
 * 用户状态管理
 * 管理登录用户信息、头像等
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const user = ref(JSON.parse(localStorage.getItem('blindbox-user') || '{}'))

  function setUser(u) {
    user.value = u
    localStorage.setItem('blindbox-user', JSON.stringify(u))
  }

  function clearUser() {
    user.value = {}
    localStorage.removeItem('blindbox-user')
  }

  function updateAvatar(avatar) {
    user.value.avatar = avatar
    localStorage.setItem('blindbox-user', JSON.stringify(user.value))
  }

  function updateUser(u) {
    Object.assign(user.value, u)
    localStorage.setItem('blindbox-user', JSON.stringify(user.value))
  }

  function updateBalance(balance) {
    user.value.balance = balance
    localStorage.setItem('blindbox-user', JSON.stringify(user.value))
  }

  return { user, setUser, clearUser, updateAvatar, updateUser, updateBalance }
})
