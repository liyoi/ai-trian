<template>
  <div class="max-w-7xl px-4">
    <div class="relative h-64 rounded bg-secondary overflow-hidden mb-8">
      <img
          src="/vite.svg"
          alt="Gallery Banner"
          class="absolute w-full h-full object-cover"
      />
      <div class="relative z-10 p-6 h-full flex flex-col justify-between">
        <div>
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-2">
              <a-input
                  v-if="isEditingDetails"
                  v-model:value="tempName"
                  class="text-2xl font-medium bg-background/50 backdrop-blur px-2 py-1 rounded w-[400px]"
              />
              <h1 v-else class="text-2xl font-medium text-primary">
                {{ currentGallery.config.name }}
              </h1>
              <a-tooltip v-if="currentGallery.config.url" title="Remote Gallery">
                <Globe class="w-5 h-5 text-secondary" />
              </a-tooltip>
            </div>
          </div>

          <a-textarea
              v-if="isEditingDetails"
              v-model:value="tempDescription"
              rows="2"
              class="w-1/2 bg-background/50 backdrop-blur px-2 py-1 rounded mt-2"
          />
          <div v-else class="flex flex-col gap-2">
            <p class="text-secondary w-1/2 mt-2 line-clamp-2">
              {{ currentGallery.config.metadata.description }}
            </p>
            <div class="flex gap-0">
              <a-tooltip title="Edit Gallery">
                <a-button
                    type="text"
                    :icon="h(Edit, { class: 'w-4 h-4' })"
                    @click="isEditingDetails = true"
                    :disabled="isJsonEditing"
                />
              </a-tooltip>
              <a-tooltip title="Download Gallery">
                <a-button
                    type="text"
                    :icon="h(Download, { class: 'w-4 h-4' })"
                    @click="handleDownload"
                />
              </a-tooltip>
              <a-tooltip :title="isJsonEditing ? 'Form Editor' : 'JSON Editor'">
                <a-button
                    type="text"
                    :icon="isJsonEditing ? h(FormInput, { class: 'w-4 h-4' }) : h(Code, { class: 'w-4 h-4' })"
                    @click="toggleJsonEditor"
                />
              </a-tooltip>
            </div>
          </div>

          <div v-if="isEditingDetails" class="flex gap-2 mt-2">
            <a-button @click="isEditingDetails = false">Cancel</a-button>
            <a-button type="primary" @click="handleDetailsSave">Save</a-button>
          </div>
        </div>

        <div class="flex gap-2">
          <div class="bg-tertiary backdrop-blur rounded p-2 flex items-center gap-2">
            <Package class="w-4 h-4 text-secondary" />
            <span class="text-sm">
              {{ totalComponents }} components
            </span>
          </div>
          <div class="bg-tertiary backdrop-blur rounded p-2 text-sm">
            v{{ currentGallery.config.metadata.version }}
          </div>
        </div>
      </div>
    </div>

<!--    &lt;!&ndash; JSON 编辑模式 &ndash;&gt;-->
<!--    <div v-if="isJsonEditing" class="space-y-4">-->
<!--      <div class="flex items-center justify-between">-->
<!--        <div class="flex items-center gap-2">-->
<!--          <h2 class="text-xl font-medium">JSON Editor</h2>-->
<!--          <span v-if="isDirty" class="text-orange-500 text-sm">• Unsaved changes</span>-->
<!--        </div>-->
<!--        <div class="flex gap-2">-->
<!--          <a-button @click="cancelJsonEdit">Cancel</a-button>-->
<!--          <a-button type="primary" @click="handleJsonSave">Save Changes</a-button>-->
<!--        </div>-->
<!--      </div>-->
<!--      <div class="h-[600px] border border-secondary rounded">-->
<!--        &lt;!&ndash; 这里用 vue-monaco-editor &ndash;&gt;-->
<!--        <MonacoEditor-->
<!--            v-model="jsonValue"-->
<!--            language="json"-->
<!--            :minimap="true"-->
<!--        />-->
<!--      </div>-->
<!--    </div>-->

    <!-- Tabs 模式 -->
    <a-tabs
        v-model:activeKey="activeTab"
        size="large"
        class="gallery-tabs"
    >
      <a-tab-pane
          v-for="(icon, key) in iconMap"
          :key="key"
          :tab="renderTabLabel(key, icon)"
      >
        <div class="flex justify-between items-center mb-4">
          <h3 class="text-base font-medium">
            {{ currentGallery.config.components[getCategoryKey(key)].length }}
            {{ key }}
          </h3>
<!--          <AddComponentDropdown-->
<!--              :componentType="key"-->
<!--              :gallery="currentGallery"-->
<!--              @componentAdded="handleComponentAdded"-->
<!--              :disabled="isJsonEditing"-->
<!--          />-->
        </div>
        <ComponentGrid
            :items="currentGallery.config.components[getCategoryKey(key)]"
            :title="key"
            :disabled="isJsonEditing"
            v-bind="handlers"
        />
      </a-tab-pane>
    </a-tabs>

<!--    &lt;!&ndash; 抽屉编辑器 &ndash;&gt;-->
<!--    <a-drawer-->
<!--        title="Edit Component"-->
<!--        placement="right"-->
<!--        size="large"-->
<!--        v-model:open="!!editingComponent"-->
<!--        class="component-editor-drawer"-->
<!--    >-->
<!--      <ComponentEditor-->
<!--          v-if="editingComponent"-->
<!--          :component="editingComponent.component"-->
<!--          @change="handleComponentUpdate"-->
<!--          @close="editingComponent = null"-->
<!--          :navigationDepth="true"-->
<!--      />-->
<!--    </a-drawer>-->
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, h } from "vue";
import { Tabs, Button, Tooltip, Drawer, Input, message } from "ant-design-vue";
import { Package, Users, Bot, Globe, Wrench, Brain, Timer, Edit, Copy, Trash, Plus, Download, Briefcase, Code, FormInput } from "lucide-vue-next";
// import MonacoEditor from "@/components/MonacoEditor.vue";
// import AddComponentDropdown from "@/components/AddComponentDropdown.vue";
import ComponentGrid from "./ComponentGrid.vue";
// import ComponentEditor from "./ComponentEditor.vue";

const props = defineProps<{
  gallery: any;
  onSave: (updates: Partial<any>) => void;
  onDirtyStateChange: (isDirty: boolean) => void;
}>();

const isEditingDetails = ref(false);
const isJsonEditing = ref(false);
const editingComponent = ref<any | null>(null);
const activeTab = ref("team");
const tempName = ref(props.gallery.config.name);
const tempDescription = ref(props.gallery.config.metadata.description);
const jsonValue = ref(JSON.stringify(props.gallery, null, 2));
const isDirty = ref(false);

const currentGallery = computed(() => (isJsonEditing.value ? props.gallery : props.gallery));

const iconMap = {
  team: Users,
  agent: Bot,
  tool: Wrench,
  model: Brain,
  termination: Timer,
  workbench: Briefcase,
};

const totalComponents = computed(() =>
    Object.values(currentGallery.value.config.components).reduce((sum: number, arr: any) => sum + arr.length, 0)
);

function getCategoryKey(type: string) {
  return type + "s";
}

function handleDetailsSave() {
  props.onSave({
    ...props.gallery,
    config: {
      ...props.gallery.config,
      name: tempName.value,
      metadata: { ...props.gallery.config.metadata, description: tempDescription.value },
    },
  });
  props.onDirtyStateChange(true);
  isEditingDetails.value = false;
}

function handleDownload() {
  const dataStr = JSON.stringify(props.gallery, null, 2);
  const blob = new Blob([dataStr], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = props.gallery.config.name.toLowerCase().replace(/\s+/g, "_") + ".json";
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}

function toggleJsonEditor() {
  isJsonEditing.value = !isJsonEditing.value;
  if (isJsonEditing.value) {
    jsonValue.value = JSON.stringify(props.gallery, null, 2);
    isDirty.value = false;
  }
}

function handleJsonSave() {
  try {
    const updated = JSON.parse(jsonValue.value);
    props.onSave(updated);
    props.onDirtyStateChange(true);
    isJsonEditing.value = false;
    isDirty.value = false;
    message.success("Gallery updated successfully!");
  } catch (err) {
    message.error("Invalid JSON format!");
  }
}

function cancelJsonEdit() {
  isJsonEditing.value = false;
  isDirty.value = false;
  jsonValue.value = JSON.stringify(props.gallery, null, 2);
}

function handleComponentAdded(component: any, category: string) {
  console.log("Add component", component, category);
}

function handleComponentUpdate(updated: any) {
  editingComponent.value = null;
}

const handlers = {
  onEdit: (comp: any, index: number) => {},
  onDuplicate: (comp: any, index: number) => {},
  onDelete: (comp: any, index: number) => {},
};

function renderTabLabel(key: string, Icon: any) {
  return h("span", { class: "flex items-center gap-2" }, [
    h(Icon, { class: "w-5 h-5" }),
    key.charAt(0).toUpperCase() + key.slice(1) + "s",
  ]);
}
</script>
