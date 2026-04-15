<template>
  <div class="trace-detail" v-loading="loading">
    <div class="header">
      <el-page-header @back="goBack">
        <template #content>
          <span class="trace-title">Trace 详情</span>
          <el-tag class="trace-id">{{ traceId }}</el-tag>
        </template>
      </el-page-header>
    </div>

    <div v-if="trace" class="content">
      <el-card class="trace-info">
        <template #header>
          <span>Trace 信息</span>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="应用名称">{{ trace.appName }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="trace.status === 'SUCCESS' ? 'success' : 'danger'" size="small">
              {{ trace.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="总耗时">{{ trace.totalLatencyMs }} ms</el-descriptions-item>
          <el-descriptions-item label="Token 用量">
            In: {{ trace.tokenInput }} / Out: {{ trace.tokenOutput }}
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatTime(trace.startedAt) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatTime(trace.endedAt) }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <div class="spans-section">
        <h3>调用链</h3>
        <el-card>
          <div class="spans-container">
            <div class="spans-tree">
              <SpanTree :spans="spans" :selected-span-id="selectedSpanId" @select="handleSpanSelect" />
            </div>
            <div class="spans-detail">
              <SpanDetail v-if="selectedSpan" :span="selectedSpan" />
              <el-empty v-else description="请选择一个 Span 查看详情" />
            </div>
          </div>
        </el-card>
      </div>

      <div class="input-output">
        <el-tabs>
          <el-tab-pane label="Input">
            <pre class="code-block">{{ trace.input }}</pre>
          </el-tab-pane>
          <el-tab-pane label="Output">
            <pre class="code-block">{{ trace.output }}</pre>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { traceApi } from '@/api/observable';
import SpanTree from '@/components/observable/SpanTree.vue';
import SpanDetail from '@/components/observable/SpanDetail.vue';
import type { Trace, Span } from '@/types/trace';

const router = useRouter();
const route = useRoute();
const loading = ref(false);
const trace = ref<Trace | null>(null);
const spans = ref<Span[]>([]);
const selectedSpanId = ref<string | undefined>();

const traceId = computed(() => route.params.traceId as string);

const selectedSpan = computed(() => {
  if (!selectedSpanId.value) return undefined;
  return findSpanById(spans.value, selectedSpanId.value);
});

const findSpanById = (spans: Span[], spanId: string): Span | undefined => {
  for (const span of spans) {
    if (span.spanId === spanId) {
      return span;
    }
    if (span.children) {
      const found = findSpanById(span.children, spanId);
      if (found) return found;
    }
  }
  return undefined;
};

const loadTraceDetail = async () => {
  loading.value = true;
  try {
    const res = await traceApi.getTraceDetail(traceId.value);
    trace.value = res as unknown as Trace;
    // 注意：实际项目中需要从后端 API 获取 spans 数据
    // 这里假设后端返回的 Trace 包含 spans 信息
    spans.value = (res as any).spans || [];
  } catch (error) {
    ElMessage.error('加载 Trace 详情失败');
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const handleSpanSelect = (span: Span) => {
  selectedSpanId.value = span.spanId;
};

const goBack = () => {
  router.back();
};

const formatTime = (timeStr: string) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  return date.toLocaleString('zh-CN');
};

onMounted(() => {
  loadTraceDetail();
});
</script>

<style scoped>
.trace-detail {
  padding: 20px;
}

.header {
  margin-bottom: 20px;
}

.trace-title {
  margin-right: 12px;
  font-weight: 500;
  font-size: 16px;
}

.trace-id {
  font-size: 12px;
}

.content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.trace-info {
  margin-bottom: 20px;
}

.spans-section h3 {
  margin-bottom: 12px;
  color: #303133;
}

.spans-container {
  display: flex;
  gap: 20px;
  height: 600px;
}

.spans-tree {
  width: 400px;
  border-right: 1px solid #e4e7ed;
  overflow: auto;
}

.spans-detail {
  flex: 1;
  overflow: auto;
}

.input-output {
  margin-top: 20px;
}

.code-block {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 4px;
  font-family: 'Courier New', Courier, monospace;
  font-size: 13px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-wrap: break-word;
  max-height: 300px;
  overflow: auto;
}
</style>
