<template>
  <a-card size="small" title="Component Library" class="component-library-card">
    <a-collapse ghost>
      <!-- Agents Panel -->
      <a-collapse-panel key="1">
        <template #header>
          <span class="header-content">
            <UserOutlined class="icon" />
            Agents
          </span>
        </template>
        <a-button
            v-for="a in ['assistant_agent','user_agent']"
            :key="a"
            type="default"
            class="draggable-button"
            draggable="true"
            @dragstart="$event.dataTransfer.setData('agent', a)"
        >
          <UserOutlined class="button-icon" />
          {{ a }}
        </a-button>
      </a-collapse-panel>

      <!-- Models Panel -->
      <a-collapse-panel key="2">
        <template #header>
          <span class="header-content">
            <RobotOutlined class="icon" />
            Models
          </span>
        </template>
        <a-button
            type="default"
            class="draggable-button"
            draggable="true"
            @dragstart="$event.dataTransfer.setData('model', 'gpt-4o-2024-08-06')"
        >
          <RobotOutlined class="button-icon" />
          gpt-4o-2024-08-06
        </a-button>
      </a-collapse-panel>

      <!-- Tools Panel -->
      <a-collapse-panel key="3">
        <template #header>
          <span class="header-content">
            <ToolOutlined class="icon" />
            Tools
          </span>
        </template>
        <a-button
            v-for="t in ['search_api','calc_tool']"
            :key="t"
            type="default"
            class="draggable-button"
            draggable="true"
            @dragstart="$event.dataTransfer.setData('tool', t)"
        >
          <ToolOutlined class="button-icon" />
          {{ t }}
        </a-button>
      </a-collapse-panel>

      <!-- Terminations Panel -->
      <a-collapse-panel key="4">
        <template #header>
          <span class="header-content">
            <StopOutlined class="icon" />
            Terminations
          </span>
        </template>
        <a-button
            v-for="t in ['MaxMessageTermination','TimeoutTermination']"
            :key="t"
            type="default"
            class="draggable-button"
            draggable="true"
            @dragstart="$event.dataTransfer.setData('termination', t)"
        >
          <StopOutlined class="button-icon" />
          {{ t }}
        </a-button>
      </a-collapse-panel>
    </a-collapse>
  </a-card>
</template>

<script setup>
import { UserOutlined, RobotOutlined, ToolOutlined, StopOutlined } from '@ant-design/icons-vue'
</script>

<style scoped>
/* 卡片容器 */
.component-library-card {
  width: 16rem;   /* 约 w-64 */
  height: 100vh;  /* 全屏高度 */
  overflow: auto;
}

/* header 内容左对齐 */
.header-content {
  display: flex;
  align-items: center;
  justify-content: flex-start;
}

/* header 图标 */
.icon {
  margin-right: 0.5rem;
}

/* 拖拽按钮样式 */
.draggable-button {
  display: flex;              /* 图标和文字水平排列 */
  align-items: center;        /* 垂直居中 */
  width: 100%;                /* 占满整行 */
  margin-bottom: 0.5rem;      /* 下间距 */
  padding: 0.5rem 1rem;       /* 内边距 */
  background-color: #f0f0f0;  /* 灰底 */
  color: #000;                /* 黑字 */
  border: none;               /* 去掉边框 */
  text-align: left;           /* 文本左对齐 */
  cursor: move;               /* 拖拽光标 */
  font-size: 14px;
}

/* 按钮图标与文字间距 */
.button-icon {
  margin-right: 0.5rem;
  font-size: 16px;
}

/* hover 背景加深 */
.draggable-button:hover {
  background-color: #d9d9d9;
}

/* focus 时移除边框阴影 */
.draggable-button:focus {
  outline: none;
  box-shadow: none;
}
</style>
