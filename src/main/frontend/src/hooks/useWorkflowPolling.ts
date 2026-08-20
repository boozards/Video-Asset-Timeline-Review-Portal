import { useState, useEffect, useRef, useCallback } from 'react';
import type { VideoAsset } from '../types/asset.types';
import type { WorkflowTask } from '../types/workflow.types';
import { assetApi } from '../api/assetApi';
import { WORKFLOW_POLL_INTERVAL_MS } from '../constants/config';

export function useWorkflowPolling(
  selectedAsset: VideoAsset | null,
  onAssetUpdated: (asset: VideoAsset) => void,
  onAllAssetsRefresh: () => void
) {
  const [tasks, setTasks] = useState<WorkflowTask[]>([]);
  const intervalRef = useRef<number | null>(null);

  const fetchTasks = useCallback(async (assetId: number) => {
    try {
      const data = await assetApi.getWorkflowTasks(assetId);
      setTasks(data);
    } catch (err) {
      console.error('Failed to fetch tasks:', err);
    }
  }, []);

  const stopPolling = useCallback(() => {
    if (intervalRef.current !== null) {
      clearInterval(intervalRef.current);
      intervalRef.current = null;
    }
  }, []);

  const startPolling = useCallback((assetId: number) => {
    stopPolling();
    intervalRef.current = window.setInterval(async () => {
      try {
        const asset = await assetApi.getAssetById(assetId);
        onAssetUpdated(asset);
        await fetchTasks(assetId);

        if (asset.status === 'READY' || asset.status === 'FAILED') {
          stopPolling();
          onAllAssetsRefresh();
        }
      } catch (err) {
        console.error('Polling error:', err);
      }
    }, WORKFLOW_POLL_INTERVAL_MS);
  }, [stopPolling, onAssetUpdated, fetchTasks, onAllAssetsRefresh]);

  useEffect(() => {
    if (!selectedAsset) {
      setTasks([]);
      stopPolling();
      return;
    }

    fetchTasks(selectedAsset.id);

    if (selectedAsset.status === 'PENDING' || selectedAsset.status === 'PROCESSING') {
      startPolling(selectedAsset.id);
    } else {
      stopPolling();
    }

    return () => {
      stopPolling();
    };
  }, [selectedAsset?.id, selectedAsset?.status, fetchTasks, startPolling, stopPolling]);

  return {
    tasks,
    fetchTasks,
  };
}
