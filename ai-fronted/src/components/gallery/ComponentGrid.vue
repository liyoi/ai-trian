<template>
  <div>
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 auto-rows-fr">
      <ComponentCard
          v-for="(item, idx) in items"
          :key="idx"
          :item="item"
          :index="idx"
          :allowDelete="items.length > 1"
          :disabled="disabled"
          :onEdit="onEdit"
          :onDuplicate="onDuplicate"
          :onDelete="onDelete"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import ComponentCard from "./ComponentCard.vue";

interface ComponentConfig {}
interface Component<T> {
  [key: string]: any;
}

const props = defineProps<{
  items: Component<ComponentConfig>[];
  title: string;
  disabled?: boolean;
  onEdit: (component: Component<ComponentConfig>, index: number) => void;
  onDuplicate: (component: Component<ComponentConfig>, index: number) => void;
  onDelete: (component: Component<ComponentConfig>, index: number) => void;
}>();

const { items, title, disabled = false, onEdit, onDuplicate, onDelete } = props;
</script>
