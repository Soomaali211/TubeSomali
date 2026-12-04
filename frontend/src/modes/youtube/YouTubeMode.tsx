import { useState } from 'react';
import type { FormEvent } from 'react';
import { so } from '../../locales/so.ts';

export function extractYouTubeVideoId(raw: string): string | null {
  const input = raw.trim();
  if (!input) return null;

  let url: URL;
  try {
    url = new URL(input.startsWith('http://') || input.startsWith('https://') ? input : `https://${input}`);
  } catch {
    return null;
  }

  const host = url.hostname.toLowerCase().replace(/^www\./, '');
  if (!['youtube.com', 'm.youtube.com', 'youtu.be', 'youtube-nocookie.com'].includes(host)) {
    return null;
  }

  const parts = url.pathname.split('/').filter(Boolean);
  const candidate = host === 'youtu.be'
    ? parts[0]
    : parts[0] === 'watch'
      ? url.searchParams.get('v')
      : ['shorts', 'live', 'embed'].includes(parts[0] ?? '')
        ? parts[1]
        : null;

  return candidate && /^[A-Za-z0-9_-]{11}$/.test(candidate) ? candidate : null;
}

export default function YouTubeMode() {
  const [link, setLink] = useState('');
  const [videoId, setVideoId] = useState<string | null>(null);
  const [error, setError] = useState('');

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const parsed = extractYouTubeVideoId(link);
    if (!parsed) {
      setVideoId(null);
      setError(so.invalidYouTubeLink);
      return;
    }
    setError('');
    setVideoId(parsed);
  }

  return (
    <section aria-labelledby="yt-title" className="youtube-flow">
      <h2 id="yt-title">{so.youtubeTitle}</h2>
      <p className="muted">{so.youtubeIntro}</p>
      <form onSubmit={submit} className="link-form">
        <label htmlFor="youtube-link">{so.youtubeLinkLabel}</label>
        <input
          id="youtube-link"
          type="url"
          inputMode="url"
          autoComplete="url"
          placeholder="https://www.youtube.com/watch?v=..."
          value={link}
          onChange={(event) => setLink(event.target.value)}
          aria-invalid={Boolean(error)}
          aria-describedby={error ? 'youtube-link-error' : undefined}
        />
        {error && <p id="youtube-link-error" role="alert" className="error">{error}</p>}
        <button type="submit">{so.playVideo}</button>
      </form>

      {videoId && (
        <section className="player-section" aria-label={so.youtubePlayerLabel}>
          <div className="player-frame">
            <iframe
              key={videoId}
              src={`https://www.youtube-nocookie.com/embed/${videoId}?enablejsapi=1&playsinline=1&rel=0`}
              title={so.youtubePlayerTitle}
              allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
              referrerPolicy="strict-origin-when-cross-origin"
              allowFullScreen
            />
          </div>
          <p className="muted player-note">{so.youtubePlayerNote}</p>
          <p className="caption-status" role="status">{so.captionPipelinePending}</p>
        </section>
      )}
    </section>
  );
}
