import { createContext,useContext, useEffect, useState } from "react";
import { me } from '../services/authService';
const AuthContext =  createContext(null)

export function AuthProvider({ children }) {
    const [user,setUser] = useState(null)
    const [loading, setLoading] =  useState(true)

    useEffect( () => {
        const token = localStorage.getItem('jwt_token')
        if (!token) { setLoading(false) ; return }
        me()
        .then(res => setUser(res.data))
        .catch(() => localStorage.removeItem('jwt_token'))
        .finally( () => setLoading(false))
    }, [])

    function login(data) {
        localStorage.setItem('jwt_token',data.token)
        setUser({nickName: data.nickName, email: data.email})
    }
    function logout() {
        localStorage.removeItem('jwt_token')
        setUser(null)
    }
    return (
        <AuthContext.Provider value={{user,loading,login,logout}}>
            {children}
        </AuthContext.Provider>
    )
}
export const useAuth = () => useContext(AuthContext)