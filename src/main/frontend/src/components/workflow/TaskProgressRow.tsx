import type { WorkflowTask } from '../../types/workflow.types';

interface TaskProgressRowProps {
  task: WorkflowTask;
}

export function TaskProgressRow({ task }: TaskProgressRowProps) {
  const isFailed = task.status === 'FAILED';
  const isCompleted = task.status === 'COMPLETED';
  const isRunning = task.status === 'RUNNING';

  let taskLabel = 'Thumbnail Extraction';
  if (task.type === 'PROXY_GENERATION') taskLabel = 'Proxy Generation';
  if (task.type === 'AUDIO_TRANSCRIPTION') taskLabel = 'Audio Transcription';

  return (
    <div className="task-progress-row">
      <div className="task-progress-header">
        <span className="task-name">{taskLabel}</span>
        <span className="task-percent">
          {isFailed ? 'Error' : isCompleted ? 'Completed' : `${task.progressPercentage}%`}
        </span>
      </div>
      <div className="progress-bar-container">
        <div
          className={`progress-bar-fill ${
            isFailed ? 'failed' : isCompleted ? 'completed' : isRunning ? 'running' : 'pending'
          }`}
          style={{ width: `${isFailed ? 100 : task.progressPercentage}%` }}
        />
      </div>
      {isFailed && task.errorMessage && (
        <p className="task-error-text">Error: {task.errorMessage}</p>
      )}
    </div>
  );
}
