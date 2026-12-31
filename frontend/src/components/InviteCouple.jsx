import { invite } from '../services/invitationService.js'
import { useState } from 'react'
import Modal from './Modal.jsx'
import toast from 'react-hot-toast';
function InviteCouple() {
  const [open, setOpen] = useState(false)
  const [formData, setFormData] = useState({
    email: ''
  });
  async function handleSubmit(e) {
    e.preventDefault()
    try {
      const response = await invite(formData)
      toast.success(response.data.message)
      setFormData({ email: '' })
      setOpen(false)
    } catch (err) {
      toast.error(err.response?.data?.message ?? 'Something went wrong')
    }
  }
  function handleChange(e) {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    })
  }
  return (
    <>
      <button className='btn-primary' onClick={() => setOpen(true)}>INVITE COUPLE</button>
      {open && (
        <Modal title='Invite your couple' onClose={() => setOpen(false)}>
          <form onSubmit={handleSubmit}>
            <label>Email</label>
            <input name='email' type='email' required value={formData.email} onChange={handleChange} />
            <button className='btn-primary' type='submit'>INVITE</button>
          </form>
        </Modal>
      )
      }
    </>
  )
}
export default InviteCouple
