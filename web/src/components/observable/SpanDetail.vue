<template>
  <div class="span-detail">
    <el-descriptions title="Span 详情" :column="2" border>
      <el-descriptions-item label="Span ID">
        <el-tag size="small">{{ span.spanId }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="类型">
        <el-tag :type="getTypeTag(span.type)" size="small">{{ span.type }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="名称">{{ span.name }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="span.status === 'SUCCESS' ? 'success' : 'danger'" size="small">
          {{ span.status }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="耗时">{{ span.latencyMs }} ms</el-descriptions-item>
      <el-descriptions-item label="Token 用量">
        In: {{ span.tokenInput }} / Out: {{ span.tokenOutput }}
      </el-descriptions-item>
      <el-descriptions-item label="开始时间" :span="2">
        {{ span.startedAt }}
      </el-descriptions-item>
    </el-descriptions>

    <el-tabs v-model="activeTab" class="detail-tabs">
      <el-tab-pane label="Input" name="input">
        <pre class="code-block">{{ span.input }}</pre>
      </el-tab-pane>
      <el-tab-pane label="Output" name="output">
        <pre class="code-block">{{ span.output }}</pre>
      </el-tab-pane>
      <el-tab-pane label="Metadata" name="metadata">
        <pre class="code-block">{{ JSON.stringify(span.metadata, null, 2) }}</pre>
      </el-tab-pane>
      <el-tab-pane v-if="span.errorMessage" label="Error" name="error">
        <el-alert :title="span.errorMessage" type="error" show-icon />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import type { Span } from '@/types/trace';

interface Props {
  span: Span;
}

defineProps<Props>();

const activeTab = ref('input');

const getTypeTag = (type: string): string => {
  const typeMap: Record<string, string> = {
    LLM: '',
    EMBEDDING: 'success',
    RETRIEVAL: 'primary',
    RERANK: 'warning',
    RAG: 'info',
    TOOL: 'success',
    AGENT: 'primary',
    MEMORY: 'warning',
    GUARDRAIL: 'danger',
    ROUTER: 'info',
    PLANNER: '',
    CHAIN: 'success',
    CUSTOM: 'info',
  };
  return typeMap[type] || '';
};
</script>

<style scoped>
.span-detail {
  padding: 20px;
}

.detail-tabs {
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
  max-height: 400px;
  overflow: auto;
}
</style>
