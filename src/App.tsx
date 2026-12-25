import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import Login from './pages/Login/Login';
import Dashboard from './pages/Dashboard/Dashboard';
import KycForm from './pages/KycForm/KycForm';
import ProtectedRoute from './components/ProtectedRoute';
import { signedOut } from './store/authSlice';
import type { RootState } from './store/store';

function App() {
  const session = useSelector((state: RootState) => state.auth.session);
  const dispatch = useDispatch();
  useEffect(() => {
    if (!session) return;
    const timer = window.setTimeout(() => dispatch(signedOut()), Math.max(0, session.expiresAt - Date.now()));
    return () => window.clearTimeout(timer);
  }, [session, dispatch]);
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={session ? <Navigate to="/dashboard" replace /> : <Login />} />
        <Route element={<ProtectedRoute />}>
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/dashboard-preview" element={<Navigate to="/dashboard" replace />} />
          <Route path="/kyc/new" element={<KycForm />} />
          <Route path="/kyc/:id" element={<KycForm />} />
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
export default App;
