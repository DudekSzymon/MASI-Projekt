import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import './index.css'
import App from './App.tsx'
import UzytkownikProvider from './uzytkownik/UzytkownikProvider.tsx'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <UzytkownikProvider>
        <App />
      </UzytkownikProvider>
    </BrowserRouter>
  </StrictMode>,
)
