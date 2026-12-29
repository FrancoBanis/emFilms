import { ENDPOINTS_INVITATIONS } from "../constants/config";
import { api } from './api'
export const invite = (data) => api.post(ENDPOINTS_INVITATIONS.INVITE, data)
export const received = () => api.get(ENDPOINTS_INVITATIONS.RECEIVED)
export const accept = (id) => api.patch(ENDPOINTS_INVITATIONS.ACCEPT(id))
export const reject = (id) => api.patch(ENDPOINTS_INVITATIONS.REJECT(id))
