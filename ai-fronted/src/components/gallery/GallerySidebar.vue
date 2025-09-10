<template>
  <!-- 折叠状态 -->
  <div v-if="!isOpen" class="h-full border-r border-secondary">
    <div class="p-2 -ml-2">
      <a-tooltip :title="`Galleries (${galleries.length})`">
        <button
            @click="onToggle"
            class="p-2 rounded-md hover:bg-secondary hover:text-accent text-secondary transition-colors focus:outline-none focus:ring-2 focus:ring-accent focus:ring-opacity-50"
        >
          <PanelLeftOpen :stroke-width="1.5" class="h-6 w-6" />
        </button>
      </a-tooltip>
    </div>

    <div class="mt-4 px-2 -ml-1">
      <a-tooltip title="Create new gallery">
        <a-button
            type="text"
            class="w-full p-2 flex justify-center"
            @click="onCreateGallery"
        >
          <Plus class="w-4 h-4" />
        </a-button>
      </a-tooltip>
    </div>
  </div>

  <!-- 展开状态 -->
  <div v-else class="h-full border-r border-secondary">
    <!-- Header -->
    <div class="flex items-center justify-between pt-0 p-4 pl-2 pr-2 border-b border-secondary">
      <div class="flex items-center gap-2">
        <span class="text-primary font-medium">Galleries</span>
        <span class="px-2 py-0.5 text-xs bg-accent/10 text-accent rounded">
          {{ galleries.length }}
        </span>
      </div>
      <a-tooltip title="Close Sidebar">
        <button
            @click="onToggle"
            class="p-2 rounded-md hover:bg-secondary hover:text-accent text-secondary transition-colors focus:outline-none focus:ring-2 focus:ring-accent focus:ring-opacity-50"
        >
          <PanelLeftClose :stroke-width="1.5" class="h-6 w-6" />
        </button>
      </a-tooltip>
    </div>

    <!-- Create Gallery Button -->
    <div class="my-4 flex text-sm">
      <div class="mr-2 w-full">
        <a-tooltip title="Create new gallery">
          <a-button
              type="primary"
              class="w-full"
              @click="onCreateGallery"
          >
            <template #icon><Plus class="w-4 h-4" /></template>
            New Gallery
          </a-button>
        </a-tooltip>
      </div>
    </div>

    <!-- Section Label -->
    <div class="py-2 flex text-sm text-secondary">
      <div class="flex">All Galleries</div>
      <RefreshCw v-if="isLoading" class="w-4 h-4 ml-2 animate-spin" />
    </div>

    <!-- No galleries -->
    <div
        v-if="!isLoading && galleries.length === 0"
        class="p-2 mr-2 text-center text-secondary text-sm border border-dashed rounded"
    >
      <Info class="w-4 h-4 inline-block mr-1.5 -mt-0.5" />
      No galleries found
    </div>

    <!-- Galleries List -->
    <div class="scroll overflow-y-auto h-[calc(100%-170px)]">
      <div
          v-for="gallery in galleries"
          :key="gallery.id"
          class="relative border-secondary"
      >
        <div
            class="absolute top-1 left-0.5 z-50 h-[calc(100%-8px)] w-1 bg-opacity-80 rounded"
            :class="currentGallery?.id === gallery.id ? 'bg-accent' : 'bg-tertiary'"
        />
        <div
            v-if="gallery.config && gallery.config.components"
            class="group ml-1 flex flex-col p-3 rounded-l cursor-pointer hover:bg-secondary"
            :class="currentGallery?.id === gallery.id ? 'border-accent bg-secondary' : 'border-transparent'"
            @click="onSelectGallery(gallery)"
        >
          <!-- Gallery Name + Actions -->
          <div class="flex items-center justify-between min-w-0">
            <div class="flex items-center gap-2 min-w-0 flex-1">
              <div class="truncate flex-1">
                <span class="font-medium text-sm">
                  {{ gallery.config.name }}
                </span>
              </div>
              <a-tooltip v-if="gallery.config.url" title="Remote Gallery">
                <Globe class="w-3 h-3 text-secondary flex-shrink-0" />
              </a-tooltip>
            </div>

            <div
                class="flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity ml-2 flex-shrink-0"
            >
              <a-tooltip v-if="gallery.config.url" title="Sync gallery">
                <a-button
                    type="text"
                    size="small"
                    class="p-0 min-w-[24px] h-6"
                    @click.stop="onSyncGallery(gallery.id!)"
                >
                  <template #icon><RefreshCw class="w-4 h-4" /></template>
                </a-button>
              </a-tooltip>

              <a-tooltip
                  :title="galleries.length === 1 ? 'Cannot delete the last gallery' : 'Delete gallery'"
              >
                <a-button
                    type="text"
                    size="small"
                    class="p-0 min-w-[24px] h-6"
                    danger
                    :disabled="galleries.length === 1"
                    @click.stop="onDeleteGallery(gallery.id!)"
                >
                  <template #icon><Trash2 class="w-4 h-4 text-red-500" /></template>
                </a-button>
              </a-tooltip>
            </div>
          </div>

          <!-- Metadata -->
          <div class="mt-1 flex items-center gap-2 text-xs text-secondary">
            <span class="bg-secondary/20 truncate rounded px-1">
              v{{ gallery.config.metadata.version }}
            </span>
            <div class="flex items-center gap-1">
              <Package class="w-3 h-3" />
              <span>
                {{ getComponentsCount(gallery) }} components
              </span>
            </div>
          </div>

          <!-- Updated timestamp -->
          <div
              v-if="gallery.updated_at"
              class="mt-1 flex items-center gap-1 text-xs text-secondary"
          >
            <span>{{ getRelativeTimeString(gallery.updated_at) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Button as AButton, Tooltip as ATooltip } from "ant-design-vue";
import {
  Plus,
  Trash2,
  PanelLeftClose,
  PanelLeftOpen,
  Package,
  RefreshCw,
  Globe,
  Info,
} from "lucide-vue-next";
import type { Gallery } from "../../types/datamodel";
// import { getRelativeTimeString } from "../atoms";

function getRelativeTimeString(s){
  return "1天以前";
}

interface Props {
  isOpen: boolean;
  galleries: Gallery[];
  currentGallery: Gallery | null;
  isLoading?: boolean;
}
interface Emits {
  (e: "toggle"): void;
  (e: "selectGallery", gallery: Gallery): void;
  (e: "createGallery"): void;
  (e: "deleteGallery", galleryId: number): void;
  (e: "syncGallery", galleryId: number): void;
}

const props = defineProps<Props>();
const emit = defineEmits<Emits>();

const onToggle = () => emit("toggle");
const onSelectGallery = (g: Gallery) => emit("selectGallery", g);
const onCreateGallery = () => emit("createGallery");
const onDeleteGallery = (id: number) => emit("deleteGallery", id);
const onSyncGallery = (id: number) => emit("syncGallery", id);

const getComponentsCount = (gallery: Gallery) =>
    Object.values(gallery.config.components).reduce(
        (sum, arr) => sum + arr.length,
        0
    );
</script>
