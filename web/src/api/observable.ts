import axios from 'axios';
import type { PageResult, Trace, Span, TraceFilter } from '@/types/trace';

const baseURL = '/api/observable';

const api = axios.create({
  baseURL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// 响应拦截器
api.interceptors.response.use(
  (response) => {
    const res = response.data;
    // 如果响应包含统一的 Result 格式
    if (res && typeof res === 'object' && 'code' in res) {
      if (res.code !== 200) {
        return Promise.reject(new Error(res.message || 'Error'));
      }
      return res.data;
    }
    return res;
  },
  (error) => {
    console.error('API Error:', error);
    return Promise.reject(error);
  }
);

/**
 * Trace 相关 API
 */
export const traceApi = {
  /**
   * 获取 Trace 列表
   */
  listTraces(filter: TraceFilter) {
    return api.get<PageResult<Trace>>('/traces', { params: filter });
  },

  /**
   * 获取 Trace 详情
   */
  getTraceDetail(traceId: string) {
    return api.get<Trace>(`/traces/${traceId}`);
  },

  /**
   * 获取 Span 详情
   */
  getSpanDetail(spanId: string) {
    return api.get<Span>(`/spans/${spanId}`);
  },

  /**
   * 获取 Observations 列表
   */
  listObservations(pageNum: number, pageSize: number, type?: string) {
    return api.get<PageResult<Span>>('/observations', {
      params: { pageNum, pageSize, type },
    });
  },
};

export default api;
