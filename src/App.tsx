import { lazy, Suspense, useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import Loader from './components/common/Loader';
import ErrorBoundary from './components/ErrorBoundary';
const Login = lazy(() => import('./pages/Login/Login'));
const Dashboard = lazy(() => import('./pages/Dashboard/Dashboard'));
const KycForm = lazy(() => import('./pages/KycForm/KycForm'));
const Review = lazy(() => import('./pages/Review/Review'));
const Audit = lazy(() => import('./pages/Audit/Audit'));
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
    <ErrorBoundary><BrowserRouter><Suspense fallback={<Loader label="Loading workspace…" />}>
      <Routes>
        <Route path="/" element={session ? <Navigate to="/dashboard" replace /> : <Login />} />
        <Route element={<ProtectedRoute />}>
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/dashboard-preview" element={<Navigate to="/dashboard" replace />} />
          <Route path="/kyc/new" element={<KycForm />} />
          <Route path="/kyc/:id" element={<KycForm />} />
          <Route path="/reviews" element={session?.role === "ADMIN" ? <Review /> : <Navigate to="/dashboard" replace />} />
          <Route path="/audit" element={session?.role === "ADMIN" ? <Audit /> : <Navigate to="/dashboard" replace />} />
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Suspense></BrowserRouter></ErrorBoundary>
  );
}
export default App;

