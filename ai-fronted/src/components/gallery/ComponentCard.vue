<template>
  <div
      class="bg-secondary rounded overflow-hidden group h-full"
      :class="{ 'opacity-50 cursor-not-allowed': disabled, 'cursor-pointer': !disabled }"
      @click="!disabled && onEdit(item, index)"
  >
    <!-- 顶部标题栏 -->
    <div class="px-4 py-3 flex items-center justify-between border-b border-tertiary">
      <div class="text-xs text-secondary truncate flex-1">
        {{ item.label || "Unnamed Component" }}
      </div>
      <div class="flex gap-0">
        <!-- 删除按钮 -->
        <a-button
            v-if="allowDelete"
            title="Delete"
            type="text"
            class="h-6 w-6 flex items-center justify-center p-0 opacity-0 group-hover:opacity-100 transition-opacity text-red-500 hover:text-red-600"
            :icon="h(Trash, { class: 'w-3.5 h-3.5' })"
            :disabled="disabled"
            @click.stop="!disabled && onDelete(item, index)"
        />
        <!-- 复制按钮 -->
        <a-button
            title="Duplicate"
            type="text"
            class="h-6 w-6 flex items-center justify-center p-0 opacity-0 group-hover:opacity-100 transition-opacity"
            :icon="h(Copy, { class: 'w-3.5 h-3.5' })"
            :disabled="disabled"
            @click.stop="!disabled && onDuplicate(item, index)"
        />
        <!-- 编辑按钮 -->
        <a-button
            title="Edit"
            type="text"
            class="h-6 w-6 flex items-center justify-center p-0 opacity-0 group-hover:opacity-100 transition-opacity"
            :icon="h(Edit, { class: 'w-3.5 h-3.5' })"
            :disabled="disabled"
            @click.stop="!disabled && onEdit(item, index)"
        />
      </div>
    </div>

    <!-- 内容部分 -->
    <div class="p-4 pb-0 pt-3">
      <div class="text-base font-medium mb-2 flex items-center gap-2">
        <span class="line-clamp-1">{{ item.label || "Unnamed Component" }}</span>
      </div>
      <div class="text-xs text-secondary truncate mb-2">
        {{ item.provider }}
      </div>
      <div class="text-sm text-secondary line-clamp-2 mb-3 min-h-[40px]">
        <TruncatableText
            :content="item.description || ''"
            :showFullscreen="false"
            :textThreshold="70"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { h } from "vue";
import { Button as AButton } from "ant-design-vue";
import { Trash, Copy, Edit } from "lucide-vue-next";
import TruncatableText from "../TruncatableText.vue";
// import TruncatableText from "@/components/TruncatableText.vue";
// import Icon from "@/components/Icon.vue";
// import { isMcpWorkbench } from "@/utils/guards";

interface ComponentConfig {}
interface Component<T> {
  label?: string;
  provider?: string;
  description?: string;
  component_type?: string;
  [key: string]: any;
}

const props = defineProps<{
  item: Component<ComponentConfig>;
  index: number;
  allowDelete: boolean;
  disabled?: boolean;
  onEdit: (component: Component<ComponentConfig>, index: number) => void;
  onDuplicate: (component: Component<ComponentConfig>, index: number) => void;
  onDelete: (component: Component<ComponentConfig>, index: number) => void;
}>();

const { item, index, allowDelete, disabled = false, onEdit, onDuplicate, onDelete } = props;
</script>
