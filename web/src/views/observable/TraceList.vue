<template>
  <div class="trace-list">
    <TraceFilter v-model="filterForm" @search="loadTraces" />
    
    <el-table
      :data="traces"
      v-loading="loading"
      style="width: 100%"
      @sort-change="handleSortChange"
    >
      <el-table-column prop="traceId" label="Trace ID" min-width="280">
        <template #default="{ row }">
          <el-link type="primary" @click="goToDetail(row.traceId)">
            {{ row.traceId }}
          </el-link>
        </template>
      </el-table-column>
      
      <el-table-column prop="appName" label="应用名称" width="150" />
      
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'danger'" size="small">
            {{ row.status }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column prop="totalLatencyMs" label="耗时 (ms)" width="100" sortable>
        <template #default="{ row }">
          {{ row.totalLatencyMs }}
        </template>
      </el-table-column>
      
      <el-table-column label="Token 用量" width="120">
        <template #default="{ row }">
          <span>In: {{ row.tokenInput }} / Out: {{ row.tokenOutput }}</span>
        </template>
      </el-table-column>
      
      <el-table-column prop="startedAt" label="开始时间" width="180" sortable>
        <template #default="{ row }">
          {{ formatTime(row.startedAt) }}
        </template>
      </el-table-column>
      
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="goToDetail(row.traceId)">
            详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="filterForm.pageNum"
        v-model:page-size="filterForm.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadTraces"
        @current-change="loadTraces"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { traceApi } from '@/api/observable';
import TraceFilter from '@/components/observable/TraceFilter.vue';
import type { Trace, TraceFilter as TraceFilterType } from '@/types/trace';

const router = useRouter();
const loading = ref(false);
const traces = ref<Trace[]>([]);
const total = ref(0);

const filterForm = ref<TraceFilterType>({
  pageNum: 1,
  pageSize: 20,
  appName: undefined,
  status: undefined,
});

const loadTraces = async () => {
  loading.value = true;
  try {
    const res = await traceApi.listTraces(filterForm.value);
    traces.value = res.data.records;
    total.value = res.data.total;
  } catch (error) {
    ElMessage.error('加载 Trace 列表失败');
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const handleSortChange = ({ prop, order }: { prop: string; order: string }) => {
  // 实现排序逻辑
  console.log('Sort:', prop, order);
};

const goToDetail = (traceId: string) => {
  router.push(`/observable/traces/${traceId}`);
};

const formatTime = (timeStr: string) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  return date.toLocaleString('zh-CN');
};

onMounted(() => {
  loadTraces();
});
</script>

<style scoped>
.trace-list {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
