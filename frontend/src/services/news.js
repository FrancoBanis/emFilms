import axios from 'axios'
const newsApi = axios.create({
  baseURL: 'https://newsapi.org/v2',
  params: { apiKey: import.meta.env.VITE_NEWS_API_KEY }
})
export async function fetchNews() {
  try {
    const response = await newsApi.get('/everything', { params: { q: 'movie series', language: 'en', pageSize: 5, sortBy: 'relevancy' } })
    return response.data.articles
  } catch (error) {
    console.log('Error fetching news:', error);
    return [];
  }
}
