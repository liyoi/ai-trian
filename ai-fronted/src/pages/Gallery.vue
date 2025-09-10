<template>
  <div class="relative flex h-full w-full">
    <!-- message context -->
    <context-holder />

    <!-- Create Modal -->
<!--    <GalleryCreateModal-->
<!--        :open="isCreateModalOpen"-->
<!--        @cancel="isCreateModalOpen = false"-->
<!--        @createGallery="handleCreateGallery"-->
<!--    />-->

    <!-- Sidebar -->
    <div
        class="absolute left-0 top-0 h-full transition-all duration-200 ease-in-out"
        :class="isSidebarOpen ? 'w-64' : 'w-12'"
    >
      <GallerySidebar
          :isOpen="isSidebarOpen"
          :galleries="galleries"
          :currentGallery="currentGallery"
          :isLoading="isLoading"
          @toggle="isSidebarOpen = !isSidebarOpen"
          @selectGallery="(gallery) => handleSelectGallery(gallery.id!)"
          @createGallery="() => (isCreateModalOpen = true)"
          @deleteGallery="handleDeleteGallery"
          @syncGallery="handleSyncGallery"
      />
    </div>

    <!-- Main Content -->
    <div
        class="flex-1 transition-all -mr-6 duration-200"
        :class="isSidebarOpen ? 'ml-64' : 'ml-12'"
    >
      <div class="p-4 pt-2">
        <!-- Breadcrumb -->
        <div class="flex items-center gap-2 mb-4 text-sm">
          <span class="text-primary font-medium">Galleries</span>
          <template v-if="currentGallery">
            <ChevronRight class="w-4 h-4 text-secondary" />
            <span class="text-secondary">
              {{ currentGallery.config.name }}
            </span>
          </template>
        </div>

        <!-- Content Area -->
        <div v-if="isLoading && !currentGallery" class="flex items-center justify-center h-[calc(100vh-120px)] text-secondary">
          Loading galleries...
        </div>
        <GalleryDetail
            v-else-if="currentGallery"
            :gallery="currentGallery"
            :on-save="handleUpdateGallery"
            :on-dirty-state-change="(v) => (hasUnsavedChanges = v)"
        />
        <div v-else class="flex items-center justify-center h-[calc(100vh-120px)] text-secondary">
          Select a gallery from the sidebar or create a new one
        </div>
      </div>
    </div>
  </div>

  <!-- If not logged in -->
  <div v-if="!user?.id" class="flex items-center justify-center h-[calc(100vh-120px)] text-secondary">
    Please log in to view galleries
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from "vue";
import { message, Modal } from "ant-design-vue";
import { ChevronRight } from "lucide-vue-next";
import { useUserStore } from "../store/store"; // Vue化后的 appContext
// import { galleryAPI } from "./api";
// import GallerySidebar from "../components/gallery/sidebar.vue";
import GalleryDetail from "../components/gallery/Detail.vue";
// import GalleryCreateModal from "./create-modal.vue";
// import type { Gallery } from "../../types/datamodel";
import {storeToRefs} from "pinia";
import {Gallery,mockGalleries} from "../types/datamodel";
import GallerySidebar from "../components/gallery/GallerySidebar.vue";

const userStore = useUserStore();
// const { user } = storeToRefs(userStore);

const user = ref({
  id: "string",
  name: "test",
  email: "263@qq.com",
  // avatar_url: string,
  // provider: string,
  roles: ['admin']
})

const isLoading = ref(false);
const galleries = ref<Gallery[]>(mockGalleries);
const currentGallery = ref<Gallery | null>(mockGalleries[0]);
const isCreateModalOpen = ref(false);
const hasUnsavedChanges = ref(false);

// Sidebar 状态持久化
const isSidebarOpen = ref(true);
if (typeof window !== "undefined") {
  const stored = localStorage.getItem("gallerySidebar");
  isSidebarOpen.value = stored !== null ? JSON.parse(stored) : true;
}
watch(isSidebarOpen, (val) => {
  if (typeof window !== "undefined") {
    localStorage.setItem("gallerySidebar", JSON.stringify(val));
  }
});

// antd message
const [messageApi, contextHolder] = message.useMessage();

const fetchGalleries = async () => {
  if (!user?.value.id) return;
  try {
    isLoading.value = true;
    // const data = await galleryAPI.listGalleries(user.value.id);
    // galleries.value = data;
    // if (!currentGallery.value && data.length > 0) {
    //   currentGallery.value = data[0];
    // }
  } catch (error) {
    console.error("Error fetching galleries:", error);
    messageApi.error("Failed to fetch galleries");
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => {
  fetchGalleries();

  // Handle URL params
  const params = new URLSearchParams(window.location.search);
  const galleryId = params.get("galleryId");
  if (galleryId && !currentGallery.value) {
    const numericId = parseInt(galleryId, 10);
    if (!isNaN(numericId)) {
      handleSelectGallery(numericId);
    }
  }
});

// Update URL when gallery changes
watch(
    () => currentGallery.value?.id,
    (id) => {
      if (id) {
        window.history.pushState({}, "", `?galleryId=${id.toString()}`);
      }
    }
);

const handleSelectGallery = async (galleryId: number) => {
  if (!user?.value.id) return;

  if (hasUnsavedChanges.value) {
    Modal.confirm({
      title: "Unsaved Changes",
      content: "You have unsaved changes. Do you want to discard them?",
      okText: "Discard",
      cancelText: "Go Back",
      onOk: () => {
        switchToGallery(galleryId);
        hasUnsavedChanges.value = false;
      },
    });
  } else {
    await switchToGallery(galleryId);
  }
};

const switchToGallery = async (galleryId: number) => {
  if (!user?.value.id) return;

  isLoading.value = true;
  try {
    // const data = await galleryAPI.getGallery(galleryId, user.value.id);
    // currentGallery.value = data;
  } catch (error) {
    console.error("Error loading gallery:", error);
    messageApi.error("Failed to load gallery");
  } finally {
    isLoading.value = false;
  }
};

const handleCreateGallery = async (galleryData: Gallery) => {
  if (!user?.value.id) return;

  galleryData.user_id = user.value.id;
  try {
    // const savedGallery = await galleryAPI.createGallery(galleryData, user.value.id);
    // galleries.value = [savedGallery, ...galleries.value];
    // currentGallery.value = savedGallery;
    isCreateModalOpen.value = false;
    messageApi.success("Gallery created successfully");
  } catch (error) {
    console.error("Error creating gallery:", error);
    messageApi.error("Failed to create gallery");
  }
};

const handleUpdateGallery = async (updates: Partial<Gallery>) => {
  if (!user?.value.id || !currentGallery.value?.id) return;

  try {
    const sanitizedUpdates = {
      ...updates,
      created_at: undefined,
      updated_at: undefined,
    };
    // const updatedGallery = await galleryAPI.updateGallery(
    //     currentGallery.value.id,
    //     sanitizedUpdates,
    //     user.value.id
    // );
    // galleries.value = galleries.value.map((g) =>
    //     g.id === updatedGallery.id ? updatedGallery : g
    // );
    // currentGallery.value = updatedGallery;
    hasUnsavedChanges.value = false;
    messageApi.success("Gallery updated successfully");
  } catch (error) {
    console.error("Error updating gallery:", error);
    messageApi.error("Failed to update gallery");
  }
};

const handleDeleteGallery = async (galleryId: number) => {
  if (!user?.value.id) return;

  try {
    // await galleryAPI.deleteGallery(galleryId, user.id);
    galleries.value = galleries.value.filter((g) => g.id !== galleryId);
    if (currentGallery.value?.id === galleryId) {
      currentGallery.value = null;
    }
    messageApi.success("Gallery deleted successfully");
  } catch (error) {
    console.error("Error deleting gallery:", error);
    messageApi.error("Failed to delete gallery");
  }
};

const handleSyncGallery = async (galleryId: number) => {
  if (!user?.value.id) return;

  try {
    isLoading.value = true;
    const gallery = galleries.value.find((g) => g.id === galleryId);
    if (!gallery?.config.url) return;

    // const remoteGallery = await galleryAPI.syncGallery(gallery.config.url);
    // await handleUpdateGallery({
    //   ...remoteGallery,
    //   id: galleryId,
    //   config: {
    //     ...remoteGallery.config,
    //     metadata: {
    //       ...remoteGallery.config.metadata,
    //       lastSynced: new Date().toISOString(),
    //     },
    //   },
    // });

    messageApi.success("Gallery synced successfully");
  } catch (error) {
    console.error("Error syncing gallery:", error);
    messageApi.error("Failed to sync gallery");
  } finally {
    isLoading.value = false;
  }
};
</script>
