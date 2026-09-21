import { useState, type FormEvent } from 'react';
import { UploadCloud } from 'lucide-react';
import type { CreateAssetPayload } from '../../types/asset.types';

interface NewAssetModalProps {
  isOpen: boolean;
  isLoading: boolean;
  onClose: () => void;
  onSubmit: (payload: CreateAssetPayload) => Promise<void>;
}

export function NewAssetModal({
  isOpen,
  isLoading,
  onClose,
  onSubmit,
}: NewAssetModalProps) {
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [file, setFile] = useState<File | null>(null);

  if (!isOpen) return null;

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!name.trim() || !file) return;

    await onSubmit({
      file,
      name: name.trim(),
      description: description.trim(),
    });

    setName('');
    setDescription('');
    setFile(null);
  };

  return (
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
          <UploadCloud size={20} style={{ color: 'hsl(var(--primary))' }} /> Upload New Asset
        </h3>

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Asset Name</label>
            <input
              type="text"
              className="form-input"
              placeholder="e.g. Rough Cut V2"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
              disabled={isLoading}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Description / Notes</label>
            <textarea
              className="form-input"
              placeholder="Notes or instructions for review..."
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              rows={3}
              disabled={isLoading}
              style={{ resize: 'none', height: '70px' }}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Video File (.mp4, .mov, .webm)</label>
            <input
              type="file"
              accept="video/*,.mp4,.mov,.webm"
              onChange={(e) => {
                if (e.target.files && e.target.files.length > 0) {
                  setFile(e.target.files[0]);
                }
              }}
              required
              disabled={isLoading}
              style={{ marginTop: '8px', width: '100%' }}
            />
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '24px' }}>
            <button
              type="button"
              className="btn btn-secondary"
              onClick={onClose}
              disabled={isLoading}
            >
              Cancel
            </button>
            <button
              type="submit"
              className="btn btn-primary"
              disabled={isLoading || !name.trim() || !file}
            >
              {isLoading ? 'Uploading...' : 'Upload & Ingest'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
