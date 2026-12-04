from __future__ import annotations

import io
import json
from urllib.error import HTTPError

import pytest

from app.subtitles.youtube_api import (
    CaptionApiError,
    YouTubeCaptionsClient,
)


def _response(body: bytes) -> io.BytesIO:
    return io.BytesIO(body)


def test_list_tracks_returns_language_metadata_and_uses_bearer_token(monkeypatch) -> None:
    captured = {}

    def fake_urlopen(request, timeout):
        captured["url"] = request.full_url
        captured["authorization"] = request.get_header("Authorization")
        captured["timeout"] = timeout
        return _response(
            json.dumps(
                {
                    "items": [
                        {
                            "id": "track-1",
                            "snippet": {
                                "language": "en",
                                "name": "English",
                                "trackKind": "ASR",
                                "isDraft": False,
                            },
                        }
                    ]
                }
            ).encode()
        )

    monkeypatch.setattr("app.subtitles.youtube_api.urlopen", fake_urlopen)
    tracks = YouTubeCaptionsClient(timeout=9).list_tracks(
        "abcdefghijk", "access-token"
    )

    assert tracks[0].id == "track-1"
    assert tracks[0].language == "en"
    assert tracks[0].track_kind == "ASR"
    assert captured["authorization"] == "Bearer access-token"
    assert "videoId=abcdefghijk" in captured["url"]
    assert captured["timeout"] == 9


def test_empty_items_means_no_visible_caption_tracks(monkeypatch) -> None:
    monkeypatch.setattr(
        "app.subtitles.youtube_api.urlopen",
        lambda request, timeout: _response(b'{"items":[]}'),
    )
    assert YouTubeCaptionsClient().list_tracks("abcdefghijk", "token") == []


def test_download_returns_vtt_text_in_memory_and_can_request_somali(monkeypatch) -> None:
    captured = {}

    def fake_urlopen(request, timeout):
        captured["url"] = request.full_url
        return _response(b"\xef\xbb\xbfWEBVTT\\n\\n00:00.000 --> 00:01.000\\nHello")

    monkeypatch.setattr("app.subtitles.youtube_api.urlopen", fake_urlopen)
    text = YouTubeCaptionsClient().download_track(
        "track-1", "token", language="so"
    )

    assert text.startswith("WEBVTT")
    assert "tlang=so" in captured["url"]
    assert "tfmt=vtt" in captured["url"]


@pytest.mark.parametrize(
    ("status", "expected"),
    [
        (401, "OAUTH_REQUIRED"),
        (403, "CAPTIONS_PERMISSION_DENIED"),
        (404, "CAPTIONS_NOT_FOUND"),
        (429, "RATE_LIMITED"),
        (503, "YOUTUBE_TEMPORARILY_UNAVAILABLE"),
    ],
)
def test_http_errors_map_to_safe_categories(monkeypatch, status, expected) -> None:
    def fail(request, timeout):
        raise HTTPError(request.full_url, status, "private details", {}, None)

    monkeypatch.setattr("app.subtitles.youtube_api.urlopen", fail)
    with pytest.raises(CaptionApiError) as error:
        YouTubeCaptionsClient().list_tracks("abcdefghijk", "token")
    assert error.value.code == expected


def test_invalid_video_id_and_missing_oauth_are_rejected_before_network() -> None:
    client = YouTubeCaptionsClient()
    with pytest.raises(CaptionApiError, match="INVALID_VIDEO_ID"):
        client.list_tracks("not-a-video", "token")
    with pytest.raises(CaptionApiError, match="OAUTH_REQUIRED"):
        client.list_tracks("abcdefghijk", "")
