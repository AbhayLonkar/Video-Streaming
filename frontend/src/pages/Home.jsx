
import { useEffect, useState } from "react";
import { Search, Play, LoaderCircle } from "lucide-react";
import { getVideos } from "../services/videoService";
import VideoCard from "../components/VideoCard";

function Home() {
    const [videos, setVideos] = useState([]);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [search, setSearch] = useState("");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        let active = true;

        async function loadVideos() {
            try {
                setLoading(true);
                setError("");

                const data = await getVideos(0, 12);

                if (!active) return;

                setVideos(data.content || []);
                setPage(data.number ?? 0);
                setTotalPages(data.totalPages ?? 0);
            } catch (err) {
                if (!active) return;

                setError(
                    err.response?.data?.message ||
                    "Unable to load videos. Please try again."
                );
            } finally {
                if (active) setLoading(false);
            }
        }

        loadVideos();

        return () => {
            active = false;
        };
    }, []);

    async function loadMore() {
        try {
            setLoading(true);
            setError("");

            const data = await getVideos(page + 1, 12);

            setVideos((previous) => [...previous, ...(data.content || [])]);
            setPage(data.number ?? page + 1);
            setTotalPages(data.totalPages ?? totalPages);
        } catch {
            setError("Unable to load more videos.");
        } finally {
            setLoading(false);
        }
    }

    const filteredVideos = videos.filter((video) =>
        video.title?.toLowerCase().includes(search.toLowerCase())
    );

    return (
        <main className="home-page">
            <header className="topbar">
                <div className="brand">
                    <div className="brand-icon">
                        <Play size={20} fill="currentColor" />
                    </div>
                    <span>StreamBox</span>
                </div>

                <div className="search-box">
                    <Search size={19} />
                    <input
                        type="text"
                        placeholder="Search videos..."
                        value={search}
                        onChange={(e) => setSearch(e.target.value)}
                    />
                </div>
            </header>

            <section className="hero-section">
                <div className="hero-content">
                    <span className="hero-label">YOUR PRIVATE VIDEO LIBRARY</span>
                    <h1>Stories worth watching.</h1>
                    <p>
                        Your exclusive collection of videos, all in one place.
                    </p>
                </div>
            </section>

            <section className="videos-section">
                <div className="section-heading">
                    <div>
                        <span className="section-label">EXPLORE</span>
                        <h2>Latest videos</h2>
                    </div>
                    <span className="video-count">
                        {videos.length} videos loaded
                    </span>
                </div>

                {loading && videos.length === 0 ? (
                    <div className="loading-state">
                        <LoaderCircle className="spinner" size={30} />
                        <p>Loading your videos...</p>
                    </div>
                ) : error && videos.length === 0 ? (
                    <div className="empty-state">
                        <p>{error}</p>
                        <button onClick={() => window.location.reload()}>
                            Try again
                        </button>
                    </div>
                ) : filteredVideos.length === 0 ? (
                    <div className="empty-state">
                        <Play size={38} />
                        <h3>{search ? "No matching videos" : "No videos yet"}</h3>
                        <p>
                            {search
                                ? "Try searching with another title."
                                : "Your uploaded videos will appear here."}
                        </p>
                    </div>
                ) : (
                    <div className="video-grid">
                        {filteredVideos.map((video) => (
                            <VideoCard key={video.id} video={video} />
                        ))}
                    </div>
                )}

                {page + 1 < totalPages && (
                    <div className="load-more-container">
                        <button
                            className="load-more-button"
                            onClick={loadMore}
                            disabled={loading}
                        >
                            {loading ? "Loading..." : "Load more videos"}
                        </button>
                    </div>
                )}
            </section>

            <footer className="footer">
                <p>StreamBox · Your personal streaming destination.</p>
            </footer>
        </main>
    );
}

export default Home;
