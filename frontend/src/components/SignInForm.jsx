import { useState } from 'react'
import './AuthForm.css'
import { login as loginRequest} from '../services/authService'
import { useAuth } from '../context/AuthContext'
import { useNavigate } from 'react-router-dom'
function SignInForm () {

    const navigate = useNavigate()
    const { login } = useAuth()
    const [formData,  setFormData] = useState ( { 
        email:'',
        password: ''
    })
    const [error,setError] = useState('')
    function handleChange(e) {
        setFormData({...formData , [e.target.name]: e.target.value})
    }
    async function handleSubmit(e) {
        e.preventDefault()
        setError('')
        try {
            const response = await loginRequest(formData)
            console.log('response',response.data)
            login(response.data)
            navigate('/')
        } catch (error) {
            setError(error?.response?.data?.message ?? 'Something went wrong')
        }
    }
    return (
    <form className='auth-form' onSubmit={handleSubmit}>
    <h1 className='auth-title'>Sign in</h1>
        <label>Username</label>
        <input name='email' type='email' value={formData.email} onChange={handleChange}></input>
        <label>Password</label>
        <input name='password' type='password' value={formData.password} onChange={handleChange}></input>
        {error && <p className='auth-error'>{error}</p>}
        <button className="btn-auth" type='submit'>Log in</button>
    </form>    
    )
}
export default SignInForm