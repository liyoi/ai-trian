<script setup>
defineProps({ data: Object })
</script>

<template>
  <a-card size="small" title="📦 Model" class="w-64">
    <p class="text-xs">Configuration</p>
    <div class="border rounded p-2 text-xs text-gray-500">
      {{ data.config || 'Drop model config here' }}
    </div>
  </a-card>
</template>
