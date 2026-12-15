import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import { Provider } from 'react-redux'
import { store } from './store/store'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
const queryClient = new QueryClient({defaultOptions:{queries:{retry:false},mutations:{retry:false}}})
let previousSession = store.getState().auth.session
store.subscribe(() => {
  const current = store.getState().auth.session
  if(current !== previousSession) { previousSession = current; queryClient.clear() }
})
import App from './App.tsx'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <Provider store={store}><QueryClientProvider client={queryClient}><App /></QueryClientProvider></Provider>
  </StrictMode>,
)
