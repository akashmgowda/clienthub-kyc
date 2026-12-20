import { useState } from 'react';
import './Login.css';
import axios from 'axios';
import { useDispatch } from 'react-redux';
import { api } from '../../api/client';
import { signedIn } from '../../store/authSlice';

import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { loginSchema, type LoginValues } from '../../validation/forms';

function Login() {
  const {register,handleSubmit,resetField,formState:{errors,isSubmitting:loading}}=useForm<LoginValues>({resolver:zodResolver(loginSchema),defaultValues:{email:'',password:''}});
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');

  const dispatch = useDispatch();
  const handleLogin = async ({email,password}:LoginValues) => {
    setError('');
    try {
      const { data } = await api.post<{accessToken: string; expiresIn: number; role: string}>('/auth/login', { email: email.trim(), password });
      dispatch(signedIn({ accessToken: data.accessToken, email: email.trim().toLowerCase(), role: data.role, expiresAt: Date.now() + data.expiresIn * 1000 }));
      resetField('password');
    } catch (err) {
      setError(axios.isAxiosError(err) && err.response?.status === 401 ? 'Invalid email or password.' : 'Unable to sign in. Check that the backend is running and try again.');
    }
  };

  return (
    <main className="login-page">
      <section className="login-intro" aria-label="About ClientHub">
        <div className="brand"><span className="brand-mark">C</span> ClientHub</div>
        <div className="intro-copy">
          <span className="eyebrow">CLIENT ONBOARDING PLATFORM</span>
          <h1>Manage client onboarding with confidence.</h1>
          <p>One secure workspace for client records, KYC applications, and review workflows.</p>
          <div className="intro-tags"><span>Client management</span><span>KYC workflows</span><span>Review & approval</span></div>
        </div>
        <small>ClientHub · Internal workspace</small>
      </section>
      <section className="login-panel" aria-labelledby="login-heading">
        <div className="login-card">
          <span className="eyebrow">WELCOME BACK</span>
          <h2 id="login-heading">Sign in to ClientHub</h2>
          <p className="login-subtitle">Enter your work credentials to continue.</p>
          <form onSubmit={event=>void handleSubmit(handleLogin)(event)} noValidate>
            <label htmlFor="email">Work email</label>
            <input id="email" type="email" autoComplete="username" placeholder="name@company.com" {...register('email',{onChange:()=>setError('')})} aria-invalid={!!errors.email} required />
            <label htmlFor="password">Password</label>
            <div className="password-field">
              <input id="password" type={showPassword ? 'text' : 'password'} autoComplete="current-password" placeholder="Enter your password" {...register('password',{onChange:()=>setError('')})} aria-invalid={!!errors.password} required minLength={8} />
              <button type="button" className="password-toggle" onClick={() => setShowPassword(value => !value)} aria-label={showPassword ? 'Hide password' : 'Show password'}>{showPassword ? 'Hide' : 'Show'}</button>
            </div>
            {(errors.email?.message || errors.password?.message || error) && <p className="form-message" role="alert">{errors.email?.message || errors.password?.message || error}</p>}
            <button className="submit-button" type="submit" disabled={loading}>{loading ? "Signing in…" : "Sign in"}</button>
          </form>
          <p className="security-note">Local demonstration only. Use your demo account, not real client credentials.</p>
        </div>
      </section>
    </main>
  );
}

export default Login;

