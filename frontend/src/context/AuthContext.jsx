import { createContext, useContext, useEffect, useState } from "react";
import { getMe } from '../services/authService';
const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  async function refreshUser() {
    const response = await getMe()
    setUser(response.data)
  }
  useEffect(() => {
    const token = localStorage.getItem('jwt_token')
    if (!token) { setLoading(false); return }
    getMe()
      .then(res => setUser(res.data))
      .catch(() => localStorage.removeItem('jwt_token'))
      .finally(() => setLoading(false))
  }, [])

  async function login(data) {
    localStorage.setItem('jwt_token', data.token)
    await refreshUser()
    setUser({ nickName: data.nickName, email: data.email })
  }
  function logout() {
    localStorage.removeItem('jwt_token')
    setUser(null)
  }
  return (
    <AuthContext.Provider value={{ user, loading, login, logout, refreshUser }}>
      {children}
    </AuthContext.Provider>
  )
}
export const useAuth = () => useContext(AuthContext)
