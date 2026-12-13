
import { useEffect, useRef, useState } from "react";
import {
    Play, Pause, Volume2, VolumeX,
    Maximize, LoaderCircle
} from "lucide-react";

function formatTime(time) {
    if (!Number.isFinite(time)) return "0:00";

    const minutes = Math.floor(time / 60);
    const seconds = Math.floor(time % 60);

    return `${minutes}:${String(seconds).padStart(2, "0")}`;
}

function VideoPlayer({ src }) {
    const videoRef = useRef(null);
    const containerRef = useRef(null);

    const [playing, setPlaying] = useState(false);
    const [muted, setMuted] = useState(false);
    const [volume, setVolume] = useState(1);
    const [currentTime, setCurrentTime] = useState(0);
    const [duration, setDuration] = useState(0);
    const [speed, setSpeed] = useState(1);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(false);

    useEffect(() => {
        const video = videoRef.current;
        if (!video) return;

        const updateTime = () => setCurrentTime(video.currentTime);
        const updateDuration = () => {
            setDuration(video.duration);
            setLoading(false);
        };

        const onPlay = () => setPlaying(true);
        const onPause = () => setPlaying(false);
        const onWaiting = () => setLoading(true);
        const onCanPlay = () => setLoading(false);
        const onError = () => {
            setLoading(false);
            setError(true);
        };

        video.addEventListener("timeupdate", updateTime);
        video.addEventListener("loadedmetadata", updateDuration);
        video.addEventListener("play", onPlay);
        video.addEventListener("pause", onPause);
        video.addEventListener("waiting", onWaiting);
        video.addEventListener("canplay", onCanPlay);
        video.addEventListener("error", onError);

        return () => {
            video.removeEventListener("timeupdate", updateTime);
            video.removeEventListener("loadedmetadata", updateDuration);
            video.removeEventListener("play", onPlay);
            video.removeEventListener("pause", onPause);
            video.removeEventListener("waiting", onWaiting);
            video.removeEventListener("canplay", onCanPlay);
            video.removeEventListener("error", onError);
        };
    }, [src]);

    async function togglePlay() {
        const video = videoRef.current;
        if (!video) return;

        if (video.paused) {
            try {
                await video.play();
            } catch {
                setError(true);
            }
        } else {
            video.pause();
        }
    }

    function changeVolume(value) {
        const video = videoRef.current;
        video.volume = Number(value);
        setVolume(Number(value));
        video.muted = Number(value) === 0;
        setMuted(Number(value) === 0);
    }

    function toggleMute() {
        const video = videoRef.current;
        video.muted = !video.muted;
        setMuted(video.muted);
    }

    function changeSpeed(value) {
        const nextSpeed = Number(value);
        videoRef.current.playbackRate = nextSpeed;
        setSpeed(nextSpeed);
    }

    async function toggleFullscreen() {
        const container = containerRef.current;

        if (!document.fullscreenElement) {
            await container.requestFullscreen();
        } else {
            await document.exitFullscreen();
        }
    }

    function seek(value) {
        videoRef.current.currentTime = Number(value);
        setCurrentTime(Number(value));
    }

    return (
        <div className="video-player" ref={containerRef}>
            <video
                ref={videoRef}
                src={src}
                playsInline
                preload="metadata"
                onClick={togglePlay}
            />

            {loading && !error && (
                <div className="player-overlay">
                    <LoaderCircle className="spinner" size={42} />
                </div>
            )}

            {error && (
                <div className="player-overlay">
                    <p>Unable to play this video.</p>
                    <button onClick={() => {
                        setError(false);
                        setLoading(true);
                        videoRef.current.load();
                    }}>
                        Retry
                    </button>
                </div>
            )}

            <div className="player-controls">
                <button onClick={togglePlay} aria-label="Play or pause">
                    {playing ? <Pause /> : <Play />}
                </button>

                <span>{formatTime(currentTime)}</span>

                <input
                    type="range"
                    min="0"
                    max={duration || 0}
                    step="0.1"
                    value={currentTime}
                    onChange={(e) => seek(e.target.value)}
                    className="seek-bar"
                />

                <span>{formatTime(duration)}</span>

                <button onClick={toggleMute} aria-label="Mute">
                    {muted ? <VolumeX /> : <Volume2 />}
                </button>

                <input
                    type="range"
                    min="0"
                    max="1"
                    step="0.05"
                    value={muted ? 0 : volume}
                    onChange={(e) => changeVolume(e.target.value)}
                    className="volume-bar"
                />

                <select
                    value={speed}
                    onChange={(e) => changeSpeed(e.target.value)}
                    aria-label="Playback speed"
                >
                    {[0.5, 0.75, 1, 1.25, 1.5, 1.75, 2].map((rate) => (
                        <option key={rate} value={rate}>
                            {rate}x
                        </option>
                    ))}
                </select>

                <button onClick={toggleFullscreen} aria-label="Fullscreen">
                    <Maximize />
                </button>
            </div>
        </div>
    );
}

export default VideoPlayer;
