
import api from "./api";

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
