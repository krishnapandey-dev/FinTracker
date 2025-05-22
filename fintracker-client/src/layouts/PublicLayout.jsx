import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function PublicLayout() {
  const { isAuthenticated } = useAuth()

  // Redirect authenticated users away from login/register
  // But allow them to visit landing page
  return <Outlet />
}
