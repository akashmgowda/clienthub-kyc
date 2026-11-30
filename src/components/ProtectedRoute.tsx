import { useSelector } from 'react-redux';
import { Navigate, Outlet } from 'react-router-dom';
import type { RootState } from '../store/store';
export default function ProtectedRoute() {
  const session = useSelector((state: RootState) => state.auth.session);
  return session && Date.now() < session.expiresAt ? <Outlet /> : <Navigate to="/" replace />;
}
