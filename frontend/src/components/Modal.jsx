import './Modal.css'

function Modal({ title, onClose, children }) {
  return (
    <div className='modal-overlay' onClick={onClose}>
      <div className='modal-content'
        role='dialog'
        aria-modal='true'
        aria-label={title}
        onClick={(e) => e.stopPropagation()}
      >
        <button className='modal-close' aria-label='Close' onClick={onClose}>×</button>
        <h2>{title}</h2>
        {children}
      </div>
    </div>
  )
}

export default Modal
