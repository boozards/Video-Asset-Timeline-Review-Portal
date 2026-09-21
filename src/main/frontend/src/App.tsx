import { useState } from 'react';
import { useAssets } from './hooks/useAssets';
import { useComments } from './hooks/useComments';
import { useWorkflowPolling } from './hooks/useWorkflowPolling';
import { useVideoPlayer } from './hooks/useVideoPlayer';

import { Header } from './components/layout/Header';
import { MediaLibrary } from './components/media/MediaLibrary';
import { VideoPlayer } from './components/player/VideoPlayer';
import { Timeline } from './components/timeline/Timeline';
import { CommentPanel } from './components/comments/CommentPanel';
import { WorkflowMonitor } from './components/workflow/WorkflowMonitor';
import { NewAssetModal } from './components/modals/NewAssetModal';

export default function App() {
  const [isModalOpen, setIsModalOpen] = useState(false);

  const {
    assets,
    selectedAsset,
    isLoading: isLoadingAssets,
    isActionLoading,
    setSelectedAsset,
    fetchAssets,
    createAsset,
    retryWorkflow,
    updateAssetInList,
  } = useAssets();

  const { comments, addComment } = useComments(selectedAsset?.id);

  const { tasks } = useWorkflowPolling(
    selectedAsset,
    updateAssetInList,
    () => fetchAssets(false)
  );

  const {
    videoRef,
    timelineRef,
    currentTime,
    duration,
    isPlaying,
    handlePlayPause,
    handleTimeUpdate,
    handleLoadedMetadata,
    seekTo,
    handleTimelineScrub,
  } = useVideoPlayer(selectedAsset?.videoUrl, selectedAsset?.durationInSeconds);

  return (
    <div className="workspace-container">
      <Header onNewProjectClick={() => setIsModalOpen(true)} />

      <main className="panels-grid">
        <MediaLibrary
          assets={assets}
          selectedAsset={selectedAsset}
          isLoading={isLoadingAssets}
          onSelectAsset={setSelectedAsset}
        />

        <section className="video-workspace">
          <VideoPlayer
            asset={selectedAsset}
            videoRef={videoRef}
            isPlaying={isPlaying}
            currentTime={currentTime}
            duration={duration}
            isActionLoading={isActionLoading}
            onPlayPause={handlePlayPause}
            onSeek={seekTo}
            onTimeUpdate={handleTimeUpdate}
            onLoadedMetadata={handleLoadedMetadata}
            onRetryPipeline={() => selectedAsset && retryWorkflow(selectedAsset.id)}
          />

          <Timeline
            timelineRef={timelineRef}
            currentTime={currentTime}
            duration={duration}
            comments={comments}
            isReady={selectedAsset?.status === 'READY'}
            onScrub={handleTimelineScrub}
            onSeek={seekTo}
          />
        </section>

        <section className="dva-panel right-sidebar">
          <CommentPanel
            comments={comments}
            currentTime={currentTime}
            isReady={selectedAsset?.status === 'READY'}
            onSeek={seekTo}
            onAddComment={(author, content) => addComment(author, content, currentTime)}
          />

          <WorkflowMonitor
            asset={selectedAsset}
            tasks={tasks}
            isActionLoading={isActionLoading}
            onRetry={() => selectedAsset && retryWorkflow(selectedAsset.id)}
          />
        </section>
      </main>

      <NewAssetModal
        isOpen={isModalOpen}
        isLoading={isActionLoading}
        onClose={() => setIsModalOpen(false)}
        onSubmit={async (payload) => {
          await createAsset(payload);
          setIsModalOpen(false);
        }}
      />
    </div>
  );
}
