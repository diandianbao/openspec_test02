<template>
  <div class="span-tree-node">
    <div
      class="node-content"
      :class="{ selected: span.spanId === selectedSpanId }"
      @click="handleClick"
    >
      <el-icon class="expand-icon" @click.stop="toggle">
        <ArrowRight v-if="hasChildren && !expanded" />
        <ArrowDown v-if="hasChildren && expanded" />
        <div v-else class="placeholder" />
      </el-icon>
      
      <el-tag :type="getTypeTag(span.type)" size="small" class="type-tag">
        {{ span.type }}
      </el-tag>
      
      <span class="node-name">{{ span.name || span.spanId }}</span>
      
      <span class="node-latency">{{ span.latencyMs }} ms</span>
      
      <el-tag v-if="span.status === 'FAILED'" type="danger" size="small" class="status-tag">
        FAILED
      </el-tag>
    </div>
    
    <div v-if="hasChildren && expanded && span.children" class="children">
      <span-tree-node
        v-for="child in span.children"
        :key="child.spanId"
        :span="child"
        :selected-span-id="selectedSpanId"
        @select="$emit('select', $event)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import type { Span } from '@/types/trace';

interface Props {
  span: Span;
  selectedSpanId?: string;
}

const props = defineProps<Props>();
const emit = defineEmits<{
  select: [span: Span];
}>();

const expanded = ref(true);

const hasChildren = computed(() => {
  return props.span.children && props.span.children.length > 0;
});

const toggle = () => {
  expanded.value = !expanded.value;
};

const handleClick = () => {
  emit('select', props.span);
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
.span-tree-node {
  user-select: none;
}

.node-content {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  cursor: pointer;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.node-content:hover {
  background-color: #f5f7fa;
}

.node-content.selected {
  background-color: #ecf5ff;
  border-left: 3px solid #409eff;
}

.expand-icon {
  width: 16px;
  height: 16px;
  margin-right: 8px;
  cursor: pointer;
  color: #909399;
}

.expand-icon .placeholder {
  width: 16px;
  height: 16px;
}

.type-tag {
  margin-right: 8px;
  min-width: 60px;
  text-align: center;
}

.node-name {
  flex: 1;
  font-size: 14px;
  color: #303133;
}

.node-latency {
  font-size: 12px;
  color: #909399;
  margin-right: 12px;
}

.status-tag {
  margin-left: 8px;
}

.children {
  margin-left: 24px;
  border-left: 1px solid #e4e7ed;
}
</style>
