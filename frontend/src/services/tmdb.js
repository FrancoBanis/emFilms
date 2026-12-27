
import axios from 'axios'

const tmdb = axios.create(
  {
    baseURL: 'https://api.themoviedb.org/3',
    params: { api_key: import.meta.env.VITE_TMDB_API_KEY }
  }
)
export async function fetchMovies() {
  try {
    const response = await tmdb.get('/movie/popular')
    return response.data.results;
  } catch (error) {
    console.error('Error fetching movies:', error);
    return [];
  }
}
export async function searchMovies(query, type) {
  try {
    const response = await tmdb.get(`/search/${type}`, { params: { query } });
    return response.data.results;
  } catch (error) {
    console.error('Error searching movies:', error);
    return [];
  }
}
