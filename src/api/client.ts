import axios from 'axios';
import { store } from '../store/store';
import { signedOut } from '../store/authSlice';

export const api = axios.create({ baseURL: '/api', timeout: 10000 });
api.interceptors.request.use(config => {
  const session = store.getState().auth.session;
  if (session && config.url !== '/auth/login') {
    if (Date.now() >= session.expiresAt) {
      store.dispatch(signedOut());
      throw new axios.CanceledError('Session expired');
    }
    config.headers.set('Authorization', 'Bearer ' + session.accessToken);
  }
  return config;
});
api.interceptors.response.use(response => response, error => {
  if (axios.isAxiosError(error) && error.response?.status === 401 && error.config?.url !== '/auth/login') {
    const session = store.getState().auth.session;
    if (session && error.config?.headers?.get('Authorization') === 'Bearer ' + session.accessToken)
      store.dispatch(signedOut());
  }
  return Promise.reject(error);
});
