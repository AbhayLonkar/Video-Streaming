
import { Play } from "lucide-react";
import { useNavigate } from "react-router-dom";

function formatDuration(seconds) {
    if (seconds == null) return "--:--";

    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    const remainingSeconds = seconds % 60;

    if (hours > 0) {
        return `${hours}:${String(minutes).padStart(2, "0")}:${String(remainingSeconds).padStart(2, "0")}`;
    }

    return `${minutes}:${String(remainingSeconds).padStart(2, "0")}`;
}

function VideoCard({ video }) {
    const navigate = useNavigate();

    return (
        <article
            className="video-card"
            onClick={() => navigate(`/watch/${video.id}`)}
        >
            <div className="video-thumbnail">
                {video.thumbnailUrl ? (
                    <img src={video.thumbnailUrl} alt={video.title} />
                ) : (
                    <div className="thumbnail-placeholder">
                        <Play size={38} />
                    </div>
                )}

                <span className="video-duration">
                    {formatDuration(video.duration)}
                </span>
            </div>

            <div className="video-card-info">
                <h3>{video.title}</h3>
                <p>{video.description || "No description available"}</p>
            </div>
        </article>
    );
}

export default VideoCard;
