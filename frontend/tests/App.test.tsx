import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, describe, expect, it } from 'vitest';
import App from '../src/app/App.tsx';
import { extractYouTubeVideoId } from '../src/modes/youtube/YouTubeMode.tsx';

describe('TubeSomali YouTube flow', () => {
  afterEach(cleanup);

  it('accepts common YouTube URL forms', () => {
    expect(extractYouTubeVideoId('https://www.youtube.com/watch?v=abcdefghijk')).toBe('abcdefghijk');
    expect(extractYouTubeVideoId('https://youtu.be/abcdefghijk?t=20')).toBe('abcdefghijk');
    expect(extractYouTubeVideoId('https://youtube.com/shorts/abcdefghijk')).toBe('abcdefghijk');
    expect(extractYouTubeVideoId('https://youtube.com/live/abcdefghijk')).toBe('abcdefghijk');
    expect(extractYouTubeVideoId('https://youtube.com/embed/abcdefghijk')).toBe('abcdefghijk');
  });

  it('rejects non-YouTube and malformed links', () => {
    expect(extractYouTubeVideoId('https://example.com/watch?v=abcdefghijk')).toBeNull();
    expect(extractYouTubeVideoId('https://youtube.com/watch?v=short')).toBeNull();
    expect(extractYouTubeVideoId('not a link')).toBeNull();
  });

  it('shows one YouTube link input and embeds the official player after submit', () => {
    const { container } = render(<App />);
    fireEvent.change(screen.getByLabelText('Link-ga YouTube'), {
      target: { value: 'https://youtu.be/abcdefghijk' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Fur muuqaalka' }));
    const frame = container.querySelector('iframe');
    expect(frame).toBeTruthy();
    expect(frame?.getAttribute('src')).toContain('/embed/abcdefghijk');
  });

  it('shows an error for an invalid link', () => {
    render(<App />);
    fireEvent.change(screen.getByLabelText('Link-ga YouTube'), {
      target: { value: 'https://example.com/video' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Fur muuqaalka' }));
    expect(screen.getByRole('alert').textContent).toContain('link YouTube');
  });
});
