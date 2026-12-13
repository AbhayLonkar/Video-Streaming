
import { useParams } from "react-router-dom";

function Watch() {
    const { id } = useParams();

    return (
        <main className="watch-page">
            <h2>Video player</h2>
            <p>Selected video ID: {id}</p>
            <p>Playback implementation is coming next.</p>
        </main>
    );
}

export default Watch;
