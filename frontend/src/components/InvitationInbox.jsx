import { useEffect, useState } from "react"
import { accept, received, reject } from "../services/invitationService"
import toast from 'react-hot-toast'
function InvitationInbox() {
  const [invitations, setInvitations] = useState([])
  const [open, setOpen] = useState(false)
  useEffect(() => {
    async function loadInvitations() {
      try {
        const response = await received();
        setInvitations(response)
      } catch (err) {
        console.error(err)
      }
    }
    loadInvitations()
  }, [])
  async function handleAccept(id) {
    setError('')
    try {
      await accept(id)
      setInvitations([])
      toast.success('Invitation accepted')
    } catch (err) {
      toast.error(err.response?.data?.message ?? 'Something went wrong')
    }
  }

  async function handleReject(id) {
    setError('')
    try {
      await reject(id)
      setInvitations(invitations.filter(inv => inv.id != id))
    } catch {
      toast.error(err.response?.data?.message ?? 'Something went wrong')
    }
  }
  return (
    <div className='inbox'>
      <button className='inbox-button' aria-label='Invitations' onClick={() => setOpen(!open)}>
        <MdEmail />
        {invitations.length > 0 && <span className='inbox-badge'>{invitations.length}</span>}
      </button>
      {open && (
        <div className='inbox-panel'>
          <h3>Invitations</h3>
          {invitations.length === 0 ? (<p>No pending invitations</p>)
            : (
              <ul>
                {invitations.map(inv => (
                  <li key={inv.id}>
                    <p>{inv.senderNickName} wants to be your couple</p>
                    <button onClick={() => handleAccept(inv.id)}>Accept</button>
                    <button onClick={() => handleReject(inv.id)}>Reject</button>
                  </li>
                ))}
              </ul>
            )}
        </div>
      )}
    </div>
  )
}
export default InvitationInbox
