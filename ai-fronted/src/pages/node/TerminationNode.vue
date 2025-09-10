<script setup>
defineProps({ data: Object })
</script>

<template>
  <a-card size="small" title="⏹ Termination" class="w-64">
    <p class="text-xs">Configuration</p>
    <div class="border rounded p-2 text-xs text-gray-500">
      Max Messages: {{ data.maxMessages }}
    </div>
  </a-card>
</template>
