<script setup>
import { ref } from 'vue'
import {Panel, PanelPosition, VueFlow} from '@vue-flow/core'
import { Controls } from '@vue-flow/controls'
import { Background } from '@vue-flow/background'
import { MiniMap } from '@vue-flow/minimap'
import '@vue-flow/core/dist/style.css'
import '@vue-flow/core/dist/theme-default.css'

import ComponentLibrary from './ComponentLibrary.vue'
import TeamNode from './node/TeamNode.vue'
import AgentNode from './node/AgentNode.vue'
import ModelNode from './node/ModelNode.vue'
import TerminationNode from './node/TerminationNode.vue'

const nodes = ref([
  {
    id: 'team-1',
    type: 'teamNode',
    position: { x: 200, y: 150 },
    data: {
      agents: ['websurfer_agent'],
      terminations: [],
      onDropAgent: (e) => {
        const agent = e.dataTransfer.getData('agent')
        if (agent) nodes.value[0].data.agents.push(agent)
      },
      onDeleteAgent:(idx)=>{
        nodes.value[0].data.agents.splice(idx, 1);
      },
      onDropTermination: (e) => {
        const term = e.dataTransfer.getData('termination')
        if (term) nodes.value[0].data.terminations.push(term)
      },
      onDeleteTermination:(idx)=>{
        nodes.value[0].data.terminations.splice(idx, 1);
      },
    }
  },
  {
    id: 'agent-1',
    type: 'agentNode',
    position: { x: 500, y: 100 },
    data: {
      model: null,
      tools: [],
      onDropModel: (e) => {
        const model = e.dataTransfer.getData('model')
        if (model) nodes.value[1].data.model = model
      },
      onDropTool: (e) => {
        const tool = e.dataTransfer.getData('tool')
        if (tool) nodes.value[1].data.tools.push(tool)
      },
      onDeleteTool:(idx)=>{
        nodes.value[0].data.tools.splice(idx, 1);
      },
    }
  },
  {
    id: 'model-1',
    type: 'modelNode',
    position: { x: 500, y: 300 },
    data: { config: 'gpt-4o-2024-08-06' }
  },
  {
    id: 'termination-1',
    type: 'terminationNode',
    position: { x: 50, y: 250 },
    data: { maxMessages: 10 }
  }
])

const edges = ref([
  { id: 'e1-4', source: 'termination-1', target: 'team-1' },
  { id: 'e1-2', source: 'team-1', target: 'agent-1' },
  { id: 'e1-3', source: 'team-1', target: 'model-1' }
])
</script>

<template>
  <a-layout style="height: 100vh">
    <!-- 左侧侧边栏 -->
    <a-layout-sider width="250" theme="light">
      <ComponentLibrary />
    </a-layout-sider>

    <!-- 右侧主内容 -->
    <a-layout-content style="">
      <VueFlow
          v-model:nodes="nodes"
          v-model:edges="edges"
          :node-types="{
          teamNode: TeamNode,
          agentNode: AgentNode,
          modelNode: ModelNode,
          terminationNode: TerminationNode
        }"
          fit-view-on-init
          style="width: 100%; height: 100%"
      >
        <Background />
        <Controls />
<!--        <Panel :position="PanelPosition.TopRight">-->
<!--          <div>-->
<!--            <label for="ishidden">-->
<!--              hidden-->
<!--              <input id="ishidden" v-model="isHidden" type="checkbox" />-->
<!--            </label>-->
<!--          </div>-->
<!--        </Panel>-->
        <MiniMap />
      </VueFlow>
    </a-layout-content>
  </a-layout>
</template>