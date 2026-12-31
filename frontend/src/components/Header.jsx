import './Header.css'
import SearchFormHeader from './SearchFormHeader'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useNavigate } from 'react-router-dom'
import InvitationInbox from './InvitationInbox'
import InviteCouple from './InviteCouple'
function Header() {
  const { user, loading, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/')
  }
  return (<header className="main-header">
    <h1 className="header-title">Em<span className="highlight">Films</span></h1>
    <SearchFormHeader />
    {user && (
      user.coupleNickName
        ? <button className='btn-primary'>WATCH LATER</button>
        : <InviteCouple />
    )}
    {!loading && (
      user ? (
        <>
          <InvitationInbox />
          <button className='btn-primary' onClick={handleLogout}>LOGOUT</button>
        </>
      ) : (
        <Link to="/login">
          <button className='btn-primary'>SIGN IN</button>
        </Link>
      )
    )}
  </header>
  )
}
export default Header
