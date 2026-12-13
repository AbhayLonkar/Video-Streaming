
import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { ArrowLeft, LoaderCircle } from "lucide-react";
import axios from "axios";
import VideoPlayer from "../components/VideoPlayer";
import { getVideoPlayback } from "../services/videoService";

const API_URL = "http://localhost:8080/api";

function Watch() {
    const { id } = useParams();

    const [video, setVideo] = useState(null);
    const [playbackUrl, setPlaybackUrl] = useState("");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        let active = true;

        async function loadVideo() {
            try {
                setLoading(true);
                setError("");

                const [videoResponse, playbackResponse] = await Promise.all([
                    axios.get(`${API_URL}/videos/${id}`),
                    getVideoPlayback(id)
                ]);

                if (!active) return;

                setVideo(videoResponse.data);
                setPlaybackUrl(playbackResponse.playbackUrl);
            } catch (err) {
                console.error("Video loading failed:", err);

                console.error("API response:", err.response?.data);
                console.error("HTTP status:", err.response?.status);

                if (active) {
                    setError(
                        err.response?.data?.message ||
                        `Unable to load video (${err.response?.status || "Network Error"})`
                    );
                }
            } finally {
                if (active) setLoading(false);
            }
        }

        loadVideo();

        return () => {
            active = false;
        };
    }, [id]);

    if (loading) {
        return (
            <div className="watch-loading">
                <LoaderCircle className="spinner" size={35} />
                <p>Loading video...</p>
            </div>
        );
    }

    if (error) {
        return <div className="watch-loading">{error}</div>;
    }


    return (
        <main className="watch-page">
            <Link to="/" className="back-link">
                <ArrowLeft size={18} /> Back to library
            </Link>

            <div className="watch-layout">
                <div className="watch-main">
                    <VideoPlayer src={playbackUrl} />

                    <div className="watch-info">
                        <h1>{video.title}</h1>
                        <p>{video.description}</p>
                    </div>
                </div>
            </div>
        </main>
    );
}

export default Watch;
