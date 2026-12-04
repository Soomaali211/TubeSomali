from __future__ import annotations

import pytest

from app.contracts import Segment
from app.subtitles.pipeline import (
    get_source_segments,
    translate_segments_to_somali,
)
from app.subtitles.youtube_api import CaptionApiError, CaptionTrack


class FakeClient:
    def __init__(self, tracks, responses):
        self.tracks = tracks
        self.responses = responses
        self.calls = []

    def list_tracks(self, video_id, access_token):
        self.calls.append(("list", video_id))
        return self.tracks

    def download_track(self, track_id, access_token, *, language=None):
        self.calls.append(("download", track_id, language))
        return self.responses[language]


def test_get_source_segments_detects_language_and_parses_cues() -> None:
    client = FakeClient(
        [CaptionTrack("en-track", "en", "English", "ASR", False)],
        {None: "WEBVTT\n\n00:01.000 --> 00:02.000\nHello"},
    )
    language, segments = get_source_segments(
        client, "abcdefghijk", "en-track", "token"
    )
    assert language == "en"
    assert segments[0].source_text == "Hello"
    assert segments[0].source_start == 1.0


def test_translation_attaches_somali_without_changing_timestamps() -> None:
    source = [Segment("cue-1", 1.0, 2.0, "Hello")]
    client = FakeClient(
        [],
        {"so": "WEBVTT\n\n00:01.000 --> 00:02.000\nSalaan"},
    )
    result = translate_segments_to_somali(
        client, "track", "token", source, source_language="en"
    )
    assert result[0].source_text == "Hello"
    assert result[0].translated_text == "Salaan"
    assert (result[0].source_start, result[0].source_end) == (1.0, 2.0)


def test_somali_source_does_not_call_translation_endpoint() -> None:
    source = [Segment("cue-1", 1.0, 2.0, "Salaan")]
    client = FakeClient([], {})
    result = translate_segments_to_somali(
        client, "track", "token", source, source_language="so"
    )
    assert result[0].translated_text == "Salaan"
    assert client.calls == []


def test_translation_with_different_timing_is_rejected() -> None:
    source = [Segment("cue-1", 1.0, 2.0, "Hello")]
    client = FakeClient(
        [],
        {"so": "WEBVTT\n\n00:01.100 --> 00:02.000\nSalaan"},
    )
    with pytest.raises(CaptionApiError, match="TRANSLATION_ALIGNMENT_FAILED"):
        translate_segments_to_somali(
            client, "track", "token", source, source_language="en"
        )


def test_missing_and_draft_tracks_are_reported_distinctly() -> None:
    with pytest.raises(CaptionApiError, match="NO_CAPTIONS"):
        get_source_segments(FakeClient([], {}), "abcdefghijk", "x", "token")
    with pytest.raises(CaptionApiError, match="CAPTION_TRACK_NOT_SERVABLE"):
        get_source_segments(
            FakeClient(
                [CaptionTrack("draft", "en", "", "standard", True)],
                {},
            ),
            "abcdefghijk",
            "draft",
            "token",
        )
