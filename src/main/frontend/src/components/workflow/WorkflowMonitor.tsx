import React from 'react';
import { Layers, HardDrive, RotateCcw } from 'lucide-react';
import type { VideoAsset } from '../../types/asset.types';
import type { WorkflowTask } from '../../types/workflow.types';
import { StatusBadge } from '../common/StatusBadge';
import { TaskProgressRow } from './TaskProgressRow';

interface WorkflowMonitorProps {
  asset: VideoAsset | null;
  tasks: WorkflowTask[];
  isActionLoading: boolean;
  onRetry: () => void;
}

export const WorkflowMonitor: React.FC<WorkflowMonitorProps> = ({
  asset,
  tasks,
  isActionLoading,
  onRetry,
}) => {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', height: '40%', borderTop: '1px solid hsl(var(--border-color))', background: 'rgba(0,0,0,0.1)' }}>
      <div className="panel-header">
        <span style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
          <Layers size={14} /> DVA Cloud Orchestrator
        </span>
        {asset && <StatusBadge status={asset.status} />}
      </div>
      <div className="panel-content" style={{ padding: '16px' }}>
        {asset ? (
          <>
            <div className="console-title">
              <HardDrive size={12} /> Active Ingest Pipe Status
            </div>
            {tasks.length === 0 ? (
              <div style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))', textAlign: 'center', padding: '16px' }}>
                No tasks are running. Asset is ready for playback.
              </div>
            ) : (
              tasks.map(task => <TaskProgressRow key={task.id} task={task} />)
            )}

            {asset.status === 'FAILED' && (
              <button
                className="btn btn-primary"
                onClick={onRetry}
                disabled={isActionLoading}
                style={{ width: '100%', marginTop: '10px', fontSize: '0.75rem', gap: '6px' }}
              >
                <RotateCcw size={12} /> Retry Failed Operations
              </button>
            )}
          </>
        ) : (
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100%', color: 'hsl(var(--text-dark))', fontSize: '0.75rem' }}>
            No active project selected.
          </div>
        )}
      </div>
    </div>
  );
};
