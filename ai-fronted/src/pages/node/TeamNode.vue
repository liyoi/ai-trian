<script setup>
import { ref } from 'vue'
import { UserOutlined, StopOutlined, CloseOutlined } from '@ant-design/icons-vue'
import { Handle } from '@vue-flow/core'

defineProps({ data: Object })

// 拖拽状态
const isDraggingAgent = ref(false)
const isDraggingTermination = ref(false)

// Agents hover
const onDragEnterAgent = () => { isDraggingAgent.value = true }
const onDragLeaveAgent = () => { isDraggingAgent.value = false }

// Terminations hover
const onDragEnterTermination = () => { isDraggingTermination.value = true }
const onDragLeaveTermination = () => { isDraggingTermination.value = false }

// 删除元素
// const removeAgent = data.value.onDeleteAgent
// const removeTermination = data.value.onDeleteTermination
</script>

<template>
  <a-card size="small" title="👥 Team" class="team-card">
    <a-collapse ghost>
      <!-- Agents Panel -->
      <a-collapse-panel key="1">
        <template #header>
          <span class="header-content">
            <UserOutlined class="icon" />
            Agents
          </span>
        </template>
        <div
            class="drop-area"
            @dragover.prevent
            @dragenter.prevent="onDragEnterAgent"
            @dragleave.prevent="onDragLeaveAgent"
            @drop="data.onDropAgent($event); onDragLeaveAgent()"
        >
          <div
              v-for="(a, index) in data.agents"
              :key="a"
              class="button-wrapper"
          >
            <a-button
                type="default"
                class="draggable-button"
                draggable="true"
                @dragstart="$event.dataTransfer.setData('agent', a)"
            >
              <UserOutlined class="button-icon" />
              {{ a }}
              <a-button
                  type="text"
                  class="delete-button"
                  danger
                  shape="circle"
                  size="small"
                  @click.stop="data.onDeleteAgent(index)"
              >
                <CloseOutlined />
              </a-button>
            </a-button>
          </div>

          <div
              class="drop-placeholder"
              :class="{ 'hover': isDraggingAgent }"
          >
            Drop agents here
          </div>

          <Handle type="agents" position="right" id="agents" class="handle"/>
        </div>
      </a-collapse-panel>

      <!-- Terminations Panel -->
      <a-collapse-panel key="2">
        <template #header>
          <span class="header-content">
            <StopOutlined class="icon" />
            Terminations
          </span>
        </template>
        <div
            class="drop-area"
            @dragover.prevent
            @dragenter.prevent="onDragEnterTermination"
            @dragleave.prevent="onDragLeaveTermination"
            @drop="data.onDropTermination($event); onDragLeaveTermination()"
        >
          <div
              v-for="(t, index) in data.terminations"
              :key="t"
              class="button-wrapper"
          >
            <a-button
                type="default"
                class="draggable-button"
                draggable="true"
                @dragstart="$event.dataTransfer.setData('termination', t)"
            >
              <StopOutlined class="button-icon" />
              {{ t }}
              <a-button
                  type="text"
                  class="delete-button"
                  shape="circle"
                  danger
                  size="small"
                  @click.stop="data.onDeleteTermination(index)"
              >
                <CloseOutlined />
              </a-button>
            </a-button>
          </div>

          <div
              class="drop-placeholder"
              :class="{ 'hover': isDraggingTermination }"
          >
            Drop termination here
          </div>

          <Handle type="target" position="left" id="terminations" class="handle"/>
        </div>
      </a-collapse-panel>
    </a-collapse>
  </a-card>
</template>

<style scoped>
.team-card {
  width: 18rem;
}

/* header 左对齐 */
.header-content {
  display: flex;
  align-items: center;
  justify-content: flex-start;
}
.icon {
  margin-right: 0.5rem;
}

/* 拖拽区域 */
.drop-area {
  border: 1px solid #d9d9d9;
  border-radius: 0.25rem;
  padding: 0.5rem;
  background-color: #fafafa;
  min-height: 4rem;
  position: relative;
}

/* drop-placeholder 样式 */
.drop-placeholder {
  margin-top: 0.5rem;
  padding: 1rem;
  border: 2px dashed #d9d9d9;
  border-radius: 0.25rem;
  text-align: center;
  color: #888;
  transition: background-color 0.2s, border-color 0.2s;
}

/* hover 时效果 */
.drop-placeholder.hover {
  background-color: #f0f5ff;
  border-color: #1890ff;
  color: #000;
}

/* 拖拽按钮 */
.button-wrapper {
  position: relative;
  width: 100%;
  margin-bottom: 0.5rem;
  justify-content: flex-start
}
.draggable-button {
  display: flex;
  align-items: center;
  width: 100%;
  background-color: #f0f0f0;
  color: #000;
  border: none;
  text-align: left;
  cursor: move;
  font-size: 14px;
  padding: 0.5rem 1rem;
  justify-content: space-between;
}

/* 按钮图标 */
.button-icon {
  margin-right: 0.5rem;
  font-size: 16px;
}

/* 删除按钮，默认隐藏 */
.delete-button {
  visibility:hidden;
  color: #ff4d4f;
  border: none;
  background: none;

}

/* 鼠标悬停显示删除按钮 */
.button-wrapper:hover .delete-button {
  visibility:visible;
  background: none;
}

/* 按钮 hover 背景 */
.draggable-button:hover {
  background-color: #d9d9d9;
}

/* focus 去掉黑框 */
.draggable-button:focus {
  outline: none;
  box-shadow: none;
}

.handle{
  width: 8px;
  height: 8px;
}
</style>
