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

  // Domain Hooks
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

  // Video Playback & Scrubber Hook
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
      {/* 1. App Header */}
      <Header onNewProjectClick={() => setIsModalOpen(true)} />

      {/* 2. Main Multi-Panel Workspace */}
      <main className="panels-grid">
        {/* Left Sidebar: Media Library */}
        <MediaLibrary
          assets={assets}
          selectedAsset={selectedAsset}
          isLoading={isLoadingAssets}
          onSelectAsset={setSelectedAsset}
        />

        {/* Center Canvas: Video Player & Timeline */}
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

        {/* Right Sidebar: Comments & Workflow Orchestrator */}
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

      {/* 3. New Asset Upload Modal */}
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
