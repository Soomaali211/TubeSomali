"""Timestamp-safe pipeline for authorized YouTube caption tracks."""

from __future__ import annotations

from dataclasses import replace

from app.contracts import Segment
from app.subtitles.parser import parse_subtitle_text
from app.subtitles.youtube_api import CaptionApiError, YouTubeCaptionsClient


def get_source_segments(
    client: YouTubeCaptionsClient,
    video_id: str,
    track_id: str,
    access_token: str,
) -> tuple[str, list[Segment]]:
    """Fetch an authorized track in memory and return its language plus timed cues."""
    tracks = client.list_tracks(video_id, access_token)
    selected = next((track for track in tracks if track.id == track_id), None)
    if selected is None:
        if not tracks:
            raise CaptionApiError("NO_CAPTIONS")
        raise CaptionApiError("CAPTION_TRACK_NOT_AVAILABLE")
    if selected.is_draft:
        raise CaptionApiError("CAPTION_TRACK_NOT_SERVABLE")

    raw = client.download_track(track_id, access_token)
    return selected.language, parse_subtitle_text(raw)


def translate_segments_to_somali(
    client: YouTubeCaptionsClient,
    track_id: str,
    access_token: str,
    source_segments: list[Segment],
    *,
    source_language: str,
) -> list[Segment]:
    """Use YouTube's documented machine translation and retain original cue times.

    Translation is attached only when the returned cues have the same count and
    exact time boundaries. If YouTube changes cue boundaries, fail closed rather
    than silently desynchronizing Somali speech from the video.
    """
    if source_language == "so":
        return [
            replace(segment, translated_text=segment.source_text) for segment in source_segments
        ]

    translated_text = client.download_track(track_id, access_token, language="so")
    translated_segments = parse_subtitle_text(translated_text)
    if len(source_segments) != len(translated_segments):
        raise CaptionApiError("TRANSLATION_ALIGNMENT_FAILED")

    result: list[Segment] = []
    for source, translated in zip(source_segments, translated_segments, strict=True):
        if (
            source.source_start != translated.source_start
            or source.source_end != translated.source_end
        ):
            raise CaptionApiError("TRANSLATION_ALIGNMENT_FAILED")
        result.append(replace(source, translated_text=translated.source_text))
    return result
