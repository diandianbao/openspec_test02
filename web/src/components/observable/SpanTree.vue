<template>
  <div class="span-tree">
    <span-tree-node
      v-for="span in spans"
      :key="span.spanId"
      :span="span"
      :selected-span-id="selectedSpanId"
      @select="$emit('select', $event)"
    />
  </div>
</template>

<script setup lang="ts">
import type { Span } from '@/types/trace';
import SpanTreeNode from './SpanTreeNode.vue';

interface Props {
  spans: Span[];
  selectedSpanId?: string;
}

defineProps<Props>();
defineEmits<{
  select: [span: Span];
}>();
</script>

<style scoped>
.span-tree {
  padding: 16px;
}
</style>
