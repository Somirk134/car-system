<template>
  <a-layout style="min-height: 100vh">
    <!-- 侧边栏 -->
    <a-layout-sider v-model:collapsed="collapsed" collapsible>
      <div class="logo">
        <CarOutlined style="font-size: 24px; color: #fff;" />
        <span v-if="!collapsed" style="margin-left: 10px; color: #fff; font-weight: bold;">
          车辆管理系统
        </span>
      </div>
      <a-menu
        v-model:selectedKeys="selectedKeys"
        theme="dark"
        mode="inline"
        @click="handleMenuClick"
      >
        <a-menu-item key="dashboard">
          <DashboardOutlined />
          <span>数据看板</span>
        </a-menu-item>
        <a-menu-item key="customer">
          <UserOutlined />
          <span>客户管理</span>
        </a-menu-item>
        <a-menu-item key="vehicle">
          <CarOutlined />
          <span>车辆管理</span>
        </a-menu-item>
        <a-menu-item key="maintenance">
          <ToolOutlined />
          <span>保养记录</span>
        </a-menu-item>
        <a-menu-item key="repair">
          <SettingOutlined />
          <span>维修记录</span>
        </a-menu-item>
        <a-menu-item key="ai-chat">
          <RobotOutlined />
          <span>AI客服</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>

    <a-layout>
      <!-- 顶部栏 -->
      <a-layout-header style="background: #fff; padding: 0 20px; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 1px 4px rgba(0,21,41,.08);">
        <div style="font-size: 18px; font-weight: bold; color: #1890ff;">
          {{ currentTitle }}
        </div>
        <a-dropdown>
          <a-space style="cursor: pointer;">
            <a-avatar style="background-color: #1890ff;">
              {{ userInfo.realName?.charAt(0) || 'U' }}
            </a-avatar>
            <span>{{ userInfo.realName }}</span>
            <DownOutlined />
          </a-space>
          <template #overlay>
            <a-menu>
              <a-menu-item key="profile">
                <UserOutlined />
                <span>个人信息</span>
              </a-menu-item>
              <a-menu-divider />
              <a-menu-item key="logout" @click="handleLogout">
                <LogoutOutlined />
                <span>退出登录</span>
              </a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
      </a-layout-header>

      <!-- 内容区 -->
      <a-layout-content style="margin: 16px; padding: 24px; background: #fff; border-radius: 4px;">
        <router-view />
      </a-layout-content>

      <!-- 底部 -->
      <a-layout-footer style="text-align: center; background: #f0f2f5;">
        车辆保养维修记录系统 ©2025 Created by Car System
      </a-layout-footer>
    </a-layout>

    <!-- 悬浮AI客服按钮 -->
    <a-float-button
      type="primary"
      :style="{ 
        right: '24px', 
        bottom: '24px',
        width: '60px',
        height: '60px'
      }"
      @click="goToAiChat"
      v-if="selectedKeys[0] !== 'ai-chat'"
    >
      <template #icon>
        <RobotOutlined :style="{ fontSize: '24px' }" />
      </template>
    </a-float-button>
    
    <!-- AI客服提示文字 -->
    <div 
      v-if="selectedKeys[0] !== 'ai-chat'"
      :style="{
        position: 'fixed',
        right: '92px',
        bottom: '32px',
        background: '#1890ff',
        color: 'white',
        padding: '8px 16px',
        borderRadius: '20px',
        fontSize: '14px',
        fontWeight: 'bold',
        boxShadow: '0 2px 8px rgba(0,0,0,0.15)',
        cursor: 'pointer',
        zIndex: 1000
      }"
      @click="goToAiChat"
    >
      AI客服
    </div>
  </a-layout>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Modal, message } from 'ant-design-vue'
import {
  DashboardOutlined,
  UserOutlined,
  CarOutlined,
  ToolOutlined,
  SettingOutlined,
  DownOutlined,
  LogoutOutlined,
  RobotOutlined
} from '@ant-design/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const collapsed = ref(false)
const selectedKeys = ref([route.name?.toLowerCase() || 'dashboard'])

const userInfo = computed(() => userStore.userInfo)

const menuTitles = {
  dashboard: '数据看板',
  customer: '客户管理',
  vehicle: '车辆管理',
  maintenance: '保养记录',
  repair: '维修记录',
  'ai-chat': 'AI客服'
}

const currentTitle = computed(() => {
  return menuTitles[selectedKeys.value[0]] || '车辆保养维修记录系统'
})

// 监听路由变化
watch(
  () => route.name,
  (newName) => {
    if (newName) {
      selectedKeys.value = [newName.toLowerCase()]
    }
  }
)

// 菜单点击
const handleMenuClick = ({ key }) => {
  router.push(`/${key}`)
}

// 跳转到AI客服
const goToAiChat = () => {
  router.push('/ai-chat')
}

// 退出登录
const handleLogout = () => {
  Modal.confirm({
    title: '确认退出',
    content: '确定要退出登录吗？',
    okText: '确定',
    cancelText: '取消',
    onOk: async () => {
      try {
        await userStore.logout()
        message.success('退出成功')
        router.push('/login')
      } catch (error) {
        console.error('退出失败：', error)
      }
    }
  })
}
</script>

<style scoped>
.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
}

:deep(.ant-layout-sider-children) {
  display: flex;
  flex-direction: column;
}
</style>

