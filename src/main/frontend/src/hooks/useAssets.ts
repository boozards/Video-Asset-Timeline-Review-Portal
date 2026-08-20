import { useState, useEffect, useCallback } from 'react';
import type { VideoAsset, CreateAssetPayload } from '../types/asset.types';
import { assetApi } from '../api/assetApi';

export function useAssets() {
  const [assets, setAssets] = useState<VideoAsset[]>([]);
  const [selectedAsset, setSelectedAsset] = useState<VideoAsset | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isActionLoading, setIsActionLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchAssets = useCallback(async (selectFirst = false) => {
    try {
      setError(null);
      const data = await assetApi.getAllAssets();
      setAssets(data);
      if (selectFirst && data.length > 0) {
        setSelectedAsset(data[0]);
      } else if (selectedAsset) {
        const updated = data.find(a => a.id === selectedAsset.id);
        if (updated) setSelectedAsset(updated);
      }
    } catch (err) {
      console.error('Failed to load assets:', err);
      setError(err instanceof Error ? err.message : 'Unknown error');
    } finally {
      setIsLoading(false);
    }
  }, [selectedAsset]);

  useEffect(() => {
    fetchAssets(true);
  }, []);

  const createAsset = async (payload: CreateAssetPayload): Promise<VideoAsset> => {
    setIsActionLoading(true);
    try {
      const created = await assetApi.createAsset(payload);
      await fetchAssets(false);
      setSelectedAsset(created);
      return created;
    } catch (err) {
      console.error('Failed to create asset:', err);
      throw err;
    } finally {
      setIsActionLoading(false);
    }
  };

  const retryWorkflow = async (assetId: number) => {
    setIsActionLoading(true);
    try {
      const updated = await assetApi.retryWorkflow(assetId);
      setSelectedAsset(updated);
      setAssets(prev => prev.map(a => a.id === updated.id ? updated : a));
      return updated;
    } catch (err) {
      console.error('Failed to retry workflow:', err);
      throw err;
    } finally {
      setIsActionLoading(false);
    }
  };

  return {
    assets,
    selectedAsset,
    isLoading,
    isActionLoading,
    error,
    setSelectedAsset,
    fetchAssets,
    createAsset,
    retryWorkflow,
    updateAssetInList: (updated: VideoAsset) => {
      setSelectedAsset(updated);
      setAssets(prev => prev.map(a => a.id === updated.id ? updated : a));
    },
  };
}
