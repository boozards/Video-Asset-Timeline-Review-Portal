import React, { useState, useEffect, useRef } from 'react';
import { 
  Play, Pause, Plus, RotateCcw, AlertTriangle, CheckCircle, 
  MessageSquare, User, Clock, Film, ListOrdered, HardDrive, 
  UploadCloud, ChevronRight, RefreshCw, Layers
} from 'lucide-react';

// Interfaces mapping to Backend entities
interface VideoAsset {
  id: number;
  name: string;
  description: string;
  videoUrl: string;
  thumbnailUrl: string;
  durationInSeconds: number;
  status: 'PENDING' | 'PROCESSING' | 'READY' | 'FAILED';
  createdAt: string;
}

interface Comment {
  id?: number;
  author: string;
  content: string;
  timestampInSeconds: number;
  createdAt?: string;
}

interface WorkflowTask {
  id: number;
  type: 'PROXY_GENERATION' | 'AUDIO_TRANSCRIPTION' | 'THUMBNAIL_EXTRACTION';
  status: 'PENDING' | 'RUNNING' | 'COMPLETED' | 'FAILED';
  progressPercentage: number;
  errorMessage: string;
  startedAt?: string;
  completedAt?: string;
}

export default function App() {
  // --- States ---
  const [assets, setAssets] = useState<VideoAsset[]>([]);
  const [selectedAsset, setSelectedAsset] = useState<VideoAsset | null>(null);
  const [comments, setComments] = useState<Comment[]>([]);
  const [tasks, setTasks] = useState<WorkflowTask[]>([]);
  
  // Video playback states
  const [currentTime, setCurrentTime] = useState(0);
  const [duration, setDuration] = useState(0);
  const [isPlaying, setIsPlaying] = useState(false);
  
  // Comment entry form states
  const [commentAuthor, setCommentAuthor] = useState('');
  const [commentContent, setCommentContent] = useState('');
  
  // Upload modal & form states
  const [showUploadModal, setShowUploadModal] = useState(false);
  const [newAssetName, setNewAssetName] = useState('');
  const [newAssetDesc, setNewAssetDesc] = useState('');
  const [newAssetUrl, setNewAssetUrl] = useState('https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4'); // default preset
  const [newAssetDuration, setNewAssetDuration] = useState(15.0);

  // Hover markers
  const [hoveredComment, setHoveredComment] = useState<Comment | null>(null);
  const [tooltipPos, setTooltipPos] = useState({ left: 0 });

  // Loading & Action states
  const [isLoadingAssets, setIsLoadingAssets] = useState(true);
  const [isActionLoading, setIsActionLoading] = useState(false);

  // --- Refs ---
  const videoRef = useRef<HTMLVideoElement>(null);
  const timelineRef = useRef<HTMLDivElement>(null);
  const pollingIntervalRef = useRef<number | null>(null);

  // API Host URL
  const API_BASE = 'http://localhost:8080/api';

  // --- Effects ---
  // 1. Fetch initial video assets on load
  useEffect(() => {
    fetchAssets(true);
  }, []);

  // 2. Clear polling interval on unmount
  useEffect(() => {
    return () => {
      stopPolling();
    };
  }, []);

  // 3. Selection Changed: load comments, tasks, and update polling
  useEffect(() => {
    if (!selectedAsset) {
      setComments([]);
      setTasks([]);
      stopPolling();
      return;
    }

    fetchComments(selectedAsset.id);
    fetchTasks(selectedAsset.id);

    // If asset is processing or pending, start real-time updates
    if (selectedAsset.status === 'PENDING' || selectedAsset.status === 'PROCESSING') {
      startPolling(selectedAsset.id);
    } else {
      stopPolling();
    }

    // Reset video state
    setIsPlaying(false);
    setCurrentTime(0);
    if (videoRef.current) {
      videoRef.current.load();
    }
  }, [selectedAsset]);

  // --- API Calls ---
  const fetchAssets = async (selectFirst = false) => {
    try {
      const response = await fetch(`${API_BASE}/assets`);
      if (response.ok) {
        const data: VideoAsset[] = await response.json();
        setAssets(data);
        if (selectFirst && data.length > 0) {
          setSelectedAsset(data[0]);
        } else if (selectedAsset) {
          // Keep current selection updated in list
          const updated = data.find(a => a.id === selectedAsset.id);
          if (updated) setSelectedAsset(updated);
        }
      }
    } catch (err) {
      console.error('Error fetching assets:', err);
    } finally {
      setIsLoadingAssets(false);
    }
  };

  const fetchComments = async (assetId: number) => {
    try {
      const response = await fetch(`${API_BASE}/assets/${assetId}/comments`);
      if (response.ok) {
        const data = await response.json();
        setComments(data);
      }
    } catch (err) {
      console.error('Error fetching comments:', err);
    }
  };

  const fetchTasks = async (assetId: number) => {
    try {
      const response = await fetch(`${API_BASE}/assets/${assetId}/tasks`);
      if (response.ok) {
        const data = await response.json();
        setTasks(data);
      }
    } catch (err) {
      console.error('Error fetching tasks:', err);
    }
  };

  // --- Real-time Polling for Workflows ---
  const startPolling = (assetId: number) => {
    stopPolling(); // clear previous
    console.log(`Starting real-time progress polling for asset: ${assetId}`);
    pollingIntervalRef.current = window.setInterval(async () => {
      try {
        // Fetch specific asset status
        const assetRes = await fetch(`${API_BASE}/assets/${assetId}`);
        if (assetRes.ok) {
          const asset: VideoAsset = await assetRes.json();
          
          // Update selected asset and list
          setSelectedAsset(asset);
          setAssets(prev => prev.map(a => a.id === asset.id ? asset : a));
          
          // Fetch tasks progress
          fetchTasks(assetId);

          // Stop polling if status is terminal
          if (asset.status === 'READY' || asset.status === 'FAILED') {
            console.log(`Ingest pipeline completed with state: ${asset.status}. Stopping poll.`);
            stopPolling();
            // Re-fetch entire asset list to sync thumbnails
            fetchAssets(false);
          }
        }
      } catch (err) {
        console.error('Error polling workflow progress:', err);
      }
    }, 1000);
  };

  const stopPolling = () => {
    if (pollingIntervalRef.current !== null) {
      clearInterval(pollingIntervalRef.current);
      pollingIntervalRef.current = null;
    }
  };

  // --- Handlers ---
  // Create comment
  const handleAddComment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedAsset || !commentContent.trim()) return;

    const author = commentAuthor.trim() || 'Anonymous Editor';
    const commentBody: Comment = {
      author,
      content: commentContent.trim(),
      timestampInSeconds: currentTime
    };

    try {
      const response = await fetch(`${API_BASE}/assets/${selectedAsset.id}/comments`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(commentBody)
      });
      if (response.ok) {
        fetchComments(selectedAsset.id);
        setCommentContent('');
      }
    } catch (err) {
      console.error('Error adding comment:', err);
    }
  };

  // Create Video Project
  const handleCreateAsset = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newAssetName.trim()) return;

    setIsActionLoading(true);
    const assetPayload = {
      name: newAssetName.trim(),
      description: newAssetDesc.trim(),
      videoUrl: newAssetUrl,
      durationInSeconds: newAssetDuration
    };

    try {
      const response = await fetch(`${API_BASE}/assets`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(assetPayload)
      });
      if (response.ok) {
        const createdAsset: VideoAsset = await response.json();
        setShowUploadModal(false);
        // Clear inputs
        setNewAssetName('');
        setNewAssetDesc('');
        // Refresh list and select the new asset
        await fetchAssets(false);
        setSelectedAsset(createdAsset);
      }
    } catch (err) {
      console.error('Error creating asset:', err);
    } finally {
      setIsActionLoading(false);
    }
  };

  // Retry pipeline
  const handleRetryPipeline = async () => {
    if (!selectedAsset || selectedAsset.status !== 'FAILED') return;
    setIsActionLoading(true);
    try {
      const response = await fetch(`${API_BASE}/assets/${selectedAsset.id}/retry`, {
        method: 'POST'
      });
      if (response.ok) {
        const updated: VideoAsset = await response.json();
        setSelectedAsset(updated);
        setAssets(prev => prev.map(a => a.id === updated.id ? updated : a));
        startPolling(updated.id);
      }
    } catch (err) {
      console.error('Error retrying workflow:', err);
    } finally {
      setIsActionLoading(false);
    }
  };

  // --- Video Controls ---
  const handlePlayPause = () => {
    if (!videoRef.current || (selectedAsset && selectedAsset.status !== 'READY')) return;
    if (isPlaying) {
      videoRef.current.pause();
    } else {
      videoRef.current.play().catch(err => console.log('Playback error:', err));
    }
    setIsPlaying(!isPlaying);
  };

  const handleTimeUpdate = () => {
    if (videoRef.current) {
      setCurrentTime(videoRef.current.currentTime);
    }
  };

  const handleLoadedMetadata = () => {
    if (videoRef.current) {
      setDuration(videoRef.current.duration || selectedAsset?.durationInSeconds || 0);
    }
  };

  const seekTo = (seconds: number) => {
    if (videoRef.current && (selectedAsset && selectedAsset.status === 'READY')) {
      videoRef.current.currentTime = seconds;
      setCurrentTime(seconds);
    }
  };

  // Timeline scrub click and drag handler
  const handleTimelineScrub = (e: React.MouseEvent<HTMLDivElement>) => {
    if (!timelineRef.current || !duration || (selectedAsset && selectedAsset.status !== 'READY')) return;
    const rect = timelineRef.current.getBoundingClientRect();
    const clickX = e.clientX - rect.left;
    const percentage = Math.max(0, Math.min(1, clickX / rect.width));
    seekTo(percentage * duration);
  };

  // Helper formatting seconds -> MM:SS
  const formatTime = (seconds: number) => {
    if (isNaN(seconds)) return '00:00';
    const m = Math.floor(seconds / 60);
    const s = Math.floor(seconds % 60);
    return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`;
  };

  const activeDuration = duration || (selectedAsset?.durationInSeconds) || 1;

  return (
    <div className="workspace-container">
      {/* 1. App Header */}
      <header className="app-header">
        <div className="logo-section">
          <span className="logo-badge">DVA</span>
          <h1 className="logo-title">Cloud Video Ingest & Timeline Review Portal</h1>
        </div>
        <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
          <span style={{ fontSize: '0.8rem', color: 'hsl(var(--text-muted))' }}>
            Adobe SE Prep Workspace
          </span>
          <button className="btn btn-primary" onClick={() => setShowUploadModal(true)}>
            <Plus size={16} /> New Asset Project
          </button>
        </div>
      </header>

      {/* 2. Panels Workspace */}
      <main className="panels-grid">
        {/* Left Panel: Media Assets library */}
        <section className="dva-panel">
          <div className="panel-header">
            <span style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
              <Film size={14} /> Media Library
            </span>
            <span style={{ fontSize: '0.75rem', opacity: 0.6 }}>{assets.length} items</span>
          </div>
          <div className="panel-content" style={{ padding: '12px' }}>
            {isLoadingAssets ? (
              <div className="loader-container">
                <div className="loader-spinner"></div>
                <span style={{ fontSize: '0.8rem', color: 'hsl(var(--text-muted))' }}>Loading Assets...</span>
              </div>
            ) : (
              assets.map(asset => {
                const isActive = selectedAsset?.id === asset.id;
                return (
                  <div 
                    key={asset.id} 
                    className={`media-card ${isActive ? 'active' : ''}`}
                    onClick={() => setSelectedAsset(asset)}
                  >
                    {asset.thumbnailUrl ? (
                      <img src={asset.thumbnailUrl} className="media-thumb" alt={asset.name} />
                    ) : (
                      <div className="media-thumb-placeholder">
                        <Layers size={36} />
                      </div>
                    )}
                    <div className="media-info">
                      <h4 className="media-title">{asset.name}</h4>
                      <div className="media-duration">
                        <span>{formatTime(asset.durationInSeconds)}</span>
                        <span className={`badge-status badge-${asset.status.toLowerCase()}`}>
                          {asset.status}
                        </span>
                      </div>
                    </div>
                  </div>
                );
              })
            )}
          </div>
        </section>

        {/* Center Panel: Video workspace + custom scrubber timeline */}
        <section className="video-workspace">
          {/* Top Video Player container */}
          <div className="video-player-pane">
            {selectedAsset ? (
              selectedAsset.status === 'READY' ? (
                <>
                  <video 
                    ref={videoRef}
                    src={selectedAsset.videoUrl}
                    className="video-element"
                    onTimeUpdate={handleTimeUpdate}
                    onLoadedMetadata={handleLoadedMetadata}
                    onClick={handlePlayPause}
                  />
                  {/* Custom controls bar overlay */}
                  <div className="playback-controls">
                    <button className="control-btn" onClick={() => seekTo(Math.max(0, currentTime - 5))}>
                      <RotateCcw size={16} />
                    </button>
                    <button className="control-btn active" onClick={handlePlayPause}>
                      {isPlaying ? <Pause size={20} fill="currentColor" /> : <Play size={20} fill="currentColor" />}
                    </button>
                    <span style={{ fontSize: '0.75rem', fontFamily: 'monospace', color: 'white', minWidth: '85px', textAlign: 'center' }}>
                      {formatTime(currentTime)} / {formatTime(activeDuration)}
                    </span>
                  </div>
                </>
              ) : selectedAsset.status === 'PROCESSING' ? (
                <div className="loader-container">
                  <div className="loader-spinner"></div>
                  <h3 style={{ fontFamily: 'var(--font-title)', fontWeight: 500 }}>Asset is Ingesting...</h3>
                  <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))', textAlign: 'center', maxWidth: '300px' }}>
                    Adobe cloud services are converting proxy edits and transcribing subtitles. Follow progress on the right sidebar.
                  </span>
                </div>
              ) : selectedAsset.status === 'FAILED' ? (
                <div className="loader-container" style={{ color: 'hsl(var(--status-error))' }}>
                  <AlertTriangle size={48} />
                  <h3 style={{ fontFamily: 'var(--font-title)', fontWeight: 500, color: 'white' }}>Ingest Pipeline Failed</h3>
                  <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))', textAlign: 'center', maxWidth: '300px', marginBottom: '12px' }}>
                    An error occurred while generating proxy markers. Check task logs to retry.
                  </span>
                  <button className="btn btn-secondary" style={{ borderColor: 'hsl(var(--status-error))', color: 'white' }} onClick={handleRetryPipeline}>
                    <RefreshCw size={14} /> Recover & Retry Pipeline
                  </button>
                </div>
              ) : (
                <div className="loader-container">
                  <Film size={48} style={{ color: 'hsl(var(--text-dark))' }} />
                  <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))' }}>Waiting for Cloud Orchestrator...</span>
                </div>
              )
            ) : (
              <div className="loader-container">
                <Film size={48} style={{ color: 'hsl(var(--text-dark))' }} />
                <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))' }}>Please select a project to review</span>
              </div>
            )}
          </div>

          {/* Bottom Custom Scrubbing timeline */}
          <div className="timeline-pane">
            <div className="timeline-ruler">
              <span>00:00</span>
              <span>{formatTime(activeDuration * 0.25)}</span>
              <span>{formatTime(activeDuration * 0.5)}</span>
              <span>{formatTime(activeDuration * 0.75)}</span>
              <span>{formatTime(activeDuration)}</span>
            </div>

            <div 
              ref={timelineRef}
              className="timeline-track-container"
              onClick={handleTimelineScrub}
            >
              {/* Progress track background glow */}
              <div 
                className="timeline-progress-fill" 
                style={{ width: `${(currentTime / activeDuration) * 100}%` }}
              />

              {/* Seek playhead */}
              <div 
                className="timeline-playhead-line" 
                style={{ left: `${(currentTime / activeDuration) * 100}%` }}
              />
              <div 
                className="timeline-playhead-handle" 
                style={{ left: `${(currentTime / activeDuration) * 100}%` }}
              />

              {/* Pre-anchored review comments markers */}
              {comments.map((comment, idx) => {
                const markerPosPercent = (comment.timestampInSeconds / activeDuration) * 100;
                return (
                  <div
                    key={comment.id || idx}
                    className="timeline-marker-dot"
                    style={{ left: `${markerPosPercent}%` }}
                    onClick={(e) => {
                      e.stopPropagation(); // don't trigger scrub
                      seekTo(comment.timestampInSeconds);
                    }}
                    onMouseEnter={(e) => {
                      setHoveredComment(comment);
                      setTooltipPos({ left: markerPosPercent });
                    }}
                    onMouseLeave={() => setHoveredComment(null)}
                  />
                );
              })}

              {/* Hover Tooltip display */}
              {hoveredComment && (
                <div 
                  className="marker-tooltip"
                  style={{ left: `${tooltipPos.left}%` }}
                >
                  <p className="tooltip-author">{hoveredComment.author}</p>
                  <p style={{ fontSize: '0.65rem', color: 'hsl(var(--text-muted))', margin: '2px 0' }}>
                    at {formatTime(hoveredComment.timestampInSeconds)}
                  </p>
                  <p className="tooltip-content">{hoveredComment.content}</p>
                </div>
              )}
            </div>
            
            <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: '8px', fontSize: '0.75rem', color: 'hsl(var(--text-muted))' }}>
              <span>Timeline Resolution: Frame-Accurate Scrubbing</span>
              <span>Total Comments: {comments.length}</span>
            </div>
          </div>
        </section>

        {/* Right Panel: Time-coded Review Comments & Async Tasks */}
        <section className="dva-panel right-sidebar">
          {/* Top segment: Review Comments panel */}
          <div style={{ display: 'flex', flexDirection: 'column', height: '60%' }}>
            <div className="panel-header">
              <span style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                <MessageSquare size={14} /> Review Comments
              </span>
            </div>
            <div className="panel-content">
              {comments.length === 0 ? (
                <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', color: 'hsl(var(--text-dark))', gap: '8px' }}>
                  <MessageSquare size={36} />
                  <span style={{ fontSize: '0.8rem', textAlign: 'center' }}>No review markers on this timeline. Add comments to get started!</span>
                </div>
              ) : (
                comments.map((comment, idx) => (
                  <div key={comment.id || idx} className="comment-item">
                    <div className="comment-header">
                      <span className="comment-author">{comment.author}</span>
                      <span 
                        className="comment-time-anchor" 
                        onClick={() => seekTo(comment.timestampInSeconds)}
                      >
                        <Clock size={10} style={{ display: 'inline', marginRight: '4px', verticalAlign: 'middle' }} />
                        {formatTime(comment.timestampInSeconds)}
                      </span>
                    </div>
                    <p className="comment-body">{comment.content}</p>
                  </div>
                ))
              )}
            </div>
            {/* Adding Review Comment (fixed at bottom of section) */}
            <div style={{ padding: '16px', background: 'rgba(0, 0, 0, 0.2)', borderTop: '1px solid hsl(var(--border-color))' }}>
              <form onSubmit={handleAddComment}>
                <div style={{ display: 'flex', gap: '8px', marginBottom: '8px' }}>
                  <input
                    type="text"
                    className="form-input"
                    placeholder="Your Name (e.g. Lead Editor)"
                    value={commentAuthor}
                    onChange={(e) => setCommentAuthor(e.target.value)}
                    style={{ flex: 1, padding: '6px 10px', fontSize: '0.75rem' }}
                  />
                  <span className="btn btn-secondary" style={{ padding: '4px 10px', fontSize: '0.75rem', gap: '4px', background: 'rgba(230, 81, 0, 0.08)', borderColor: 'rgba(230, 81, 0, 0.25)', color: 'hsl(var(--accent-gold))' }}>
                    <Clock size={12} /> {formatTime(currentTime)}
                  </span>
                </div>
                <div style={{ display: 'flex', gap: '8px' }}>
                  <input
                    type="text"
                    className="form-input"
                    placeholder="Add comment at current frame..."
                    value={commentContent}
                    onChange={(e) => setCommentContent(e.target.value)}
                    required
                    style={{ flex: 1, padding: '6px 10px', fontSize: '0.75rem' }}
                    disabled={!selectedAsset || selectedAsset.status !== 'READY'}
                  />
                  <button 
                    type="submit" 
                    className="btn btn-primary" 
                    style={{ padding: '6px 12px', fontSize: '0.75rem' }}
                    disabled={!selectedAsset || selectedAsset.status !== 'READY'}
                  >
                    Add
                  </button>
                </div>
              </form>
            </div>
          </div>

          {/* Bottom segment: Cloud Workflows Monitor */}
          <div style={{ display: 'flex', flexDirection: 'column', height: '40%', borderTop: '1px solid hsl(var(--border-color))', background: 'rgba(0,0,0,0.1)' }}>
            <div className="panel-header">
              <span style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                <Layers size={14} /> DVA Cloud Orchestrator
              </span>
              {selectedAsset && (
                <span className={`badge-status badge-${selectedAsset.status.toLowerCase()}`}>
                  {selectedAsset.status}
                </span>
              )}
            </div>
            <div className="panel-content" style={{ padding: '16px' }}>
              {selectedAsset ? (
                <>
                  <div className="console-title">
                    <HardDrive size={12} /> Active Ingest Pipe Status
                  </div>
                  {tasks.length === 0 ? (
                    <div style={{ fontSize: '0.75rem', color: 'hsl(var(--text-muted))', textAlign: 'center', padding: '16px' }}>
                      No tasks are running. Asset is ready for playback.
                    </div>
                  ) : (
                    tasks.map(task => {
                      const isFailed = task.status === 'FAILED';
                      const isCompleted = task.status === 'COMPLETED';
                      const isRunning = task.status === 'RUNNING';
                      
                      let taskLabel = 'Thumbnail Extraction';
                      if (task.type === 'PROXY_GENERATION') taskLabel = 'Edit Proxy Generation';
                      if (task.type === 'AUDIO_TRANSCRIPTION') taskLabel = 'Speech-to-Text Subtitles';

                      return (
                        <div key={task.id} className="task-progress-row">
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
                          {isFailed && (
                            <p className="task-error-text">
                              Error: {task.errorMessage}
                            </p>
                          )}
                        </div>
                      );
                    })
                  )}

                  {selectedAsset.status === 'FAILED' && (
                    <button 
                      className="btn btn-primary" 
                      onClick={handleRetryPipeline}
                      style={{ width: '100%', marginTop: '10px', fontSize: '0.75rem', gap: '6px' }}
                      disabled={isActionLoading}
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
        </section>
      </main>

      {/* 3. New Asset Project Modal */}
      {showUploadModal && (
        <div style={{
          position: 'fixed', top: 0, left: 0, right: 0, bottom: 0,
          background: 'rgba(0,0,0,0.7)', backdropFilter: 'blur(4px)',
          display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000
        }}>
          <div style={{
            background: 'hsl(var(--bg-panel))', border: '1px solid hsl(var(--border-color))',
            borderRadius: '12px', width: '480px', padding: '24px', boxShadow: '0 10px 40px rgba(0,0,0,0.5)'
          }}>
            <h3 style={{ fontFamily: 'var(--font-title)', fontSize: '1.2rem', marginBottom: '16px', color: 'white', display: 'flex', alignItems: 'center', gap: '8px' }}>
              <UploadCloud size={20} style={{ color: 'hsl(var(--primary))' }} /> Register New Asset Project
            </h3>
            
            <form onSubmit={handleCreateAsset}>
              <div className="form-group">
                <label className="form-label">Asset Project Name</label>
                <input 
                  type="text" 
                  className="form-input" 
                  placeholder="e.g. Creative Promo Edit"
                  value={newAssetName}
                  onChange={(e) => setNewAssetName(e.target.value)}
                  required
                />
              </div>

              <div className="form-group">
                <label className="form-label">Project Description</label>
                <textarea 
                  className="form-input" 
                  placeholder="Review notes for this video. Tip: Include the word 'fail' to test backend error handling and retry mechanisms!"
                  value={newAssetDesc}
                  onChange={(e) => setNewAssetDesc(e.target.value)}
                  rows={3}
                  style={{ resize: 'none', height: '70px' }}
                />
              </div>

              {/* Stock Presets selector */}
              <div className="form-group">
                <label className="form-label">Select Video Source (Stock presets)</label>
                <select 
                  className="form-input"
                  value={newAssetUrl}
                  onChange={(e) => {
                    setNewAssetUrl(e.target.value);
                    // Match default durations for seamless timeline resolution
                    if (e.target.value.includes('Joyrides')) {
                      setNewAssetDuration(15.0);
                    } else if (e.target.value.includes('Blazes')) {
                      setNewAssetDuration(15.0);
                    } else {
                      setNewAssetDuration(596.0);
                    }
                  }}
                  style={{ background: 'hsl(var(--bg-main))' }}
                >
                  <option value="https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4">
                    Adobe Creative Blazes Ad (15s MP4)
                  </option>
                  <option value="https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4">
                    Creative Cloud Joyride Intro (15s MP4)
                  </option>
                  <option value="https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4">
                    Standard Animated Short (10m MP4)
                  </option>
                </select>
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '24px' }}>
                <button 
                  type="button" 
                  className="btn btn-secondary" 
                  onClick={() => setShowUploadModal(false)}
                  disabled={isActionLoading}
                >
                  Cancel
                </button>
                <button 
                  type="submit" 
                  className="btn btn-primary"
                  disabled={isActionLoading}
                >
                  {isActionLoading ? 'Booting Cloud Service...' : 'Create & Ingest'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
