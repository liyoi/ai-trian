<script setup lang="ts">
import { Handle, Position } from '@vue-flow/core'

const props = defineProps<{
  id: string
  data: {
    title: string
    agents: string[]
    terminations: string[]
  }
}>()
</script>

<template>
  <div class="bg-white shadow rounded-xl border p-2 w-64">
    <!-- Header -->
    <div class="flex justify-between items-center mb-2">
      <span class="font-semibold text-sm">{{ props.data.title }}</span>
      <span class="text-xs text-gray-400">team</span>
    </div>

    <!-- Agents Section -->
    <div class="border rounded p-2 mb-2 bg-gray-50">
      <p class="text-xs text-gray-500">AGENTS ({{ props.data.agents.length }})</p>
      <div class="text-sm">
        <div
            v-for="a in props.data.agents"
            :key="a"
            class="bg-blue-100 px-2 py-1 rounded mt-1"
        >
          {{ a }}
        </div>
        <!-- Drop zone -->
        <div class="border-dashed border mt-2 text-xs text-gray-400 text-center py-2">
          Drop agents here
        </div>
      </div>
    </div>

    <!-- Terminations Section -->
    <div class="border rounded p-2 bg-gray-50">
      <p class="text-xs text-gray-500">TERMINATIONS</p>
      <div class="text-sm">
        <div
            v-for="t in props.data.terminations"
            :key="t"
            class="bg-red-100 px-2 py-1 rounded mt-1"
        >
          {{ t }}
        </div>
        <div class="border-dashed border mt-2 text-xs text-gray-400 text-center py-2">
          Drop terminations here
        </div>
      </div>
    </div>

    <!-- Handles for edges -->
    <Handle type="source" :position="Position.Right" />
    <Handle type="target" :position="Position.Left" />
  </div>
</template>
