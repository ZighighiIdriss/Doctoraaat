import { useState } from 'react';
import { BrowserRouter, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar';

// Auth
import Login from './pages/auth/Login';
import Register from './pages/auth/Register';

// Candidat
import DashboardCandidat from './pages/candidat/Dashboard';
import Notifications from './pages/candidat/Notifications';
import Parcours from './pages/candidat/Parcours';
import Postuler from './pages/candidat/Postuler';
import Profile from './pages/candidat/Profile';

// Home
import Home from './pages/Home';

export default function App() {
  const [isLoggedIn, setIsLoggedIn] = useState(!!localStorage.getItem('token'));

  return (
    <BrowserRouter>
      <div className="min-h-screen bg-gray-50 text-gray-900">
        <Navbar isLoggedIn={isLoggedIn} setIsLoggedIn={setIsLoggedIn} />

        <Routes>
          {/* Home pleine largeur */}
          <Route path="/" element={<Home />} />

          {/* Auth */}
          <Route path="/login" element={<Login setIsLoggedIn={setIsLoggedIn} />} />
          <Route path="/register" element={<Register />} />

          {/* Candidat */}
          <Route path="/dashboard" element={<DashboardCandidat />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="/parcours" element={<Parcours />} />
          <Route path="/postuler" element={<Postuler />} />
          <Route path="/notifications" element={<Notifications />} />
        </Routes>
      </div>
    </BrowserRouter>
  );
}
