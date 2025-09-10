<script setup lang="ts">
import { ref, computed } from "vue";
import Markdown from "vue3-markdown-it";
import { ChevronUp, ChevronDown, Maximize2, X } from "lucide-vue-next";

// 工具函数
function safeJsonStringify(data: unknown): string {
  try {
    return typeof data === "string" ? data : JSON.stringify(data, null, 2);
  } catch {
    return String(data);
  }
}

interface Props {
  content: string;
  isJson?: boolean;
  className?: string;
  jsonThreshold?: number;
  textThreshold?: number;
  showFullscreen?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  content: "",
  isJson: false,
  className: "",
  jsonThreshold: 1000,
  textThreshold: 500,
  showFullscreen: true,
});

const isExpanded = ref(false);
const isFullscreen = ref(false);

const threshold = computed(() =>
    props.isJson ? props.jsonThreshold : props.textThreshold
);

const content = computed(() => safeJsonStringify(props.content));
const shouldTruncate = computed(() => content.value.length > threshold.value);

const displayContent = computed(() =>
    shouldTruncate.value && !isExpanded.value
        ? content.value.slice(0, threshold.value) + "..."
        : content.value
);

const proseClassName =
    "dark:prose-invert prose-table:border-hidden prose-td:border-t prose-th:border-b prose-ul:list-disc prose-sm prose-ol:list-decimal";

const toggleExpand = (e: Event) => {
  isExpanded.value = !isExpanded.value;
  e.stopPropagation();
};
</script>

<template>
  <div class="relative">
    <!-- 内容 -->
    <div
        class="transition-[max-height,opacity] overflow-auto duration-500 ease-in-out"
        :class="[
        shouldTruncate && !isExpanded ? 'max-h-[300px]' : 'max-h-[10000px]',
        className,
      ]"
    >
      <Markdown
          v-if="!isJson"
          :source="displayContent"
          :class="isExpanded ? `mt-4 text-sm text-primary ${proseClassName}` : ''"
      />
      <pre
          v-else
          class="mt-4 text-sm text-primary whitespace-pre-wrap"
          :class="proseClassName"
      >
        {{ displayContent }}
      </pre>

      <div
          v-if="shouldTruncate && !isExpanded"
          class="absolute bottom-0 left-0 right-0 h-24 bg-gradient-to-t from-secondary to-transparent opacity-20"
      />
    </div>

    <!-- 控制按钮 -->
    <div
        v-if="shouldTruncate"
        class="mt-2 flex items-center justify-end gap-2"
    >
      <button
          :title="isExpanded ? 'Show less' : 'Show more'"
          type="button"
          @click="toggleExpand"
          class="inline-flex items-center justify-center p-2 rounded bg-secondary text-primary hover:text-accent hover:scale-105 transition-all duration-300 z-10"
          :aria-label="isExpanded ? 'Show less' : 'Show more'"
      >
        <ChevronUp v-if="isExpanded" :size="18" />
        <ChevronDown v-else :size="18" />
      </button>

      <button
          v-if="showFullscreen"
          title="Fullscreen"
          type="button"
          @click="isFullscreen = true"
          class="inline-flex items-center justify-center p-2 rounded bg-secondary text-primary hover:text-accent hover:scale-105 transition-all duration-300 z-10"
          aria-label="Toggle fullscreen"
      >
        <Maximize2 :size="18" />
      </button>
    </div>

    <!-- 全屏模式 -->
    <div
        v-if="isFullscreen"
        class="fixed inset-0 dark:bg-black/80 bg-black/10 z-50 flex items-center justify-center"
        @click="isFullscreen = false"
    >
      <div
          class="relative bg-primary w-full h-full md:w-4/5 md:h-4/5 md:rounded-lg p-8 overflow-auto"
          style="opacity: 0.95"
          @click.stop
      >
        <button
            @click="isFullscreen = false"
            class="absolute top-4 right-4 p-2 rounded-full bg-black/50 hover:bg-black/70 text-primary transition-colors"
            aria-label="Close fullscreen view"
        >
          <X :size="24" />
        </button>

        <div class="mt-8 text-base text-primary" :class="proseClassName">
          <pre v-if="isJson" class="whitespace-pre-wrap">{{ content }}</pre>
          <Markdown v-else :source="content" class="text-primary" />
        </div>
      </div>
    </div>
  </div>
</template>
