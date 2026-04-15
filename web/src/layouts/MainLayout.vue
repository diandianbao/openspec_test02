<template>
  <div class="main-layout">
    <el-menu
      :default-active="activeMenu"
      mode="horizontal"
      router
      class="main-menu"
    >
      <el-menu-item index="/observable/traces">
        <el-icon><DataLine /></el-icon>
        <span>Traces</span>
      </el-menu-item>
      <el-menu-item index="/observable/observations">
        <el-icon><Operation /></el-icon>
        <span>Observations</span>
      </el-menu-item>
    </el-menu>
    
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';

const route = useRoute();

const activeMenu = computed(() => {
  return route.path;
});
</script>

<style scoped>
.main-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.main-menu {
  border-bottom: 1px solid #e4e7ed;
  padding: 0 20px;
}

.main-content {
  flex: 1;
  overflow: auto;
  padding: 20px;
  background-color: #f5f7fa;
}
</style>
