<script setup>
defineProps({ data: Object })
</script>

<template>
  <a-card size="small" title="🤖 Agent" class="w-72">
    <a-collapse ghost>
      <a-collapse-panel header="Model" key="1">
        <div
            class="border rounded p-2 text-xs text-gray-500"
            @dragover.prevent
            @drop="data.onDropModel($event)"
        >
          <div v-if="data.model">{{ data.model }}</div>
          Drop model here
        </div>
      </a-collapse-panel>

      <a-collapse-panel header="Tools" key="2">
        <div
            class="border rounded p-2 text-xs text-gray-500"
            @dragover.prevent
            @drop="data.onDropTool($event)"
        >
          <div v-for="t in data.tools" :key="t">{{ t }}</div>
          Drop tools here
        </div>
      </a-collapse-panel>
    </a-collapse>
  </a-card>
</template>
