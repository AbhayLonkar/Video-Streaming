
import api from "./api";
import axios from "axios";

const API_URL = "http://localhost:8080/api";


export const getVideos = async (page = 0, size = 12) => {
    const response = await api.get("/videos", {
        params: {
            page,
            size,
            sort: "createdAt,desc",
        },
    });

    return response.data;
};

export const getVideoById = async (id) => {
    const response = await api.get(`/videos/${id}`);
    return response.data;
};

export async function getVideoPlayback(id) {
    const response = await axios.get(
        `${API_URL}/videos/${id}/playback`
    );

    return response.data;
}
