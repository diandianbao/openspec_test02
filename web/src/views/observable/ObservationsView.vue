<template>
  <div class="observations-view">
    <div class="header">
      <h2>Observations</h2>
      <div class="filters">
        <el-select
          v-model="selectedType"
          placeholder="Span 类型"
          clearable
          @change="loadObservations"
        >
          <el-option label="LLM" value="LLM" />
          <el-option label="EMBEDDING" value="EMBEDDING" />
          <el-option label="RETRIEVAL" value="RETRIEVAL" />
          <el-option label="RERANK" value="RERANK" />
          <el-option label="TOOL" value="TOOL" />
          <el-option label="AGENT" value="AGENT" />
          <el-option label="RAG" value="RAG" />
        </el-select>
        
        <el-input
          v-model="searchKeyword"
          placeholder="搜索..."
          clearable
          class="search-input"
          @keyup.enter="loadObservations"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <el-table :data="observations" v-loading="loading" style="width: 100%">
      <el-table-column prop="spanId" label="Span ID" min-width="200">
        <template #default="{ row }">
          <el-tag size="small">{{ row.spanId }}</el-tag>
        </template>
      </el-table-column>
      
      <el-table-column prop="traceId" label="Trace ID" min-width="200">
        <template #default="{ row }">
          <el-link type="primary" @click="goToTrace(row.traceId)">
            {{ row.traceId }}
          </el-link>
        </template>
      </el-table-column>
      
      <el-table-column prop="type" label="类型" width="120">
        <template #default="{ row }">
          <el-tag :type="getTypeTag(row.type)" size="small">{{ row.type }}</el-tag>
        </template>
      </el-table-column>
      
      <el-table-column prop="name" label="名称" min-width="150" />
      
      <el-table-column prop="latencyMs" label="耗时 (ms)" width="100" sortable>
        <template #default="{ row }">
          {{ row.latencyMs }}
        </template>
      </el-table-column>
      
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'danger'" size="small">
            {{ row.status }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column prop="startedAt" label="时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.startedAt) }}
        </template>
      </el-table-column>
      
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="viewDetail(row)">
            详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadObservations"
        @current-change="loadObservations"
      />
    </div>

    <el-dialog v-model="detailVisible" title="Span 详情" width="800px">
      <SpanDetail v-if="selectedSpan" :span="selectedSpan" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { traceApi } from '@/api/observable';
import SpanDetail from '@/components/observable/SpanDetail.vue';
import type { Span } from '@/types/trace';

const router = useRouter();
const loading = ref(false);
const observations = ref<Span[]>([]);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(20);
const selectedType = ref<string | undefined>();
const searchKeyword = ref('');
const detailVisible = ref(false);
const selectedSpan = ref<Span | null>(null);

const loadObservations = async () => {
  loading.value = true;
  try {
    const res = await traceApi.listObservations(pageNum.value, pageSize.value, selectedType.value);
    observations.value = res.data.records;
    total.value = res.data.total;
  } catch (error) {
    ElMessage.error('加载 Observations 失败');
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const goToTrace = (traceId: string) => {
  router.push(`/observable/traces/${traceId}`);
};

const viewDetail = (span: Span) => {
  selectedSpan.value = span;
  detailVisible.value = true;
};

const getTypeTag = (type: string): string => {
  const typeMap: Record<string, string> = {
    LLM: '',
    EMBEDDING: 'success',
    RETRIEVAL: 'primary',
    RERANK: 'warning',
    RAG: 'info',
    TOOL: 'success',
    AGENT: 'primary',
  };
  return typeMap[type] || '';
};

const formatTime = (timeStr: string) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  return date.toLocaleString('zh-CN');
};

onMounted(() => {
  loadObservations();
});
</script>

<style scoped>
.observations-view {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
  color: #303133;
}

.filters {
  display: flex;
  gap: 12px;
}

.search-input {
  width: 240px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
