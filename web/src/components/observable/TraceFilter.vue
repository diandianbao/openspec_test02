<template>
  <div class="trace-filter">
    <el-form :inline="true" :model="filterForm" class="filter-form">
      <el-form-item label="应用名称">
        <el-input
          v-model="filterForm.appName"
          placeholder="请输入应用名称"
          clearable
          @clear="handleSearch"
        />
      </el-form-item>
      
      <el-form-item label="状态">
        <el-select v-model="filterForm.status" placeholder="全部状态" clearable @clear="handleSearch">
          <el-option label="成功" value="SUCCESS" />
          <el-option label="失败" value="FAILED" />
        </el-select>
      </el-form-item>
      
      <el-form-item label="时间范围">
        <el-date-picker
          v-model="dateRange"
          type="datetimerange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="YYYY-MM-DD HH:mm:ss"
          @change="handleSearch"
        />
      </el-form-item>
      
      <el-form-item>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="handleReset">
          <el-icon><Refresh /></el-icon>
          重置
        </el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import type { TraceFilter } from '@/types/trace';

interface Props {
  modelValue: TraceFilter;
}

const props = defineProps<Props>();
const emit = defineEmits<{
  'update:modelValue': [value: TraceFilter];
  search: [];
}>();

const filterForm = ref<TraceFilter>({ ...props.modelValue });
const dateRange = ref<[string, string] | null>(null);

watch(
  () => props.modelValue,
  (newVal) => {
    filterForm.value = { ...newVal };
  },
  { deep: true }
);

const handleSearch = () => {
  emit('update:modelValue', {
    ...filterForm.value,
    pageNum: 1,
  });
  emit('search');
};

const handleReset = () => {
  filterForm.value = {
    pageNum: 1,
    pageSize: 20,
    appName: undefined,
    status: undefined,
  };
  dateRange.value = null;
  emit('update:modelValue', filterForm.value);
  emit('search');
};
</script>

<style scoped>
.trace-filter {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}
</style>
