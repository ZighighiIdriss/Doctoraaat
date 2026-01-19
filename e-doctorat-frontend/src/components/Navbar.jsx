import { GraduationCap, LogIn, UserPlus } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';

export default function Navbar({ isLoggedIn, setIsLoggedIn }) {
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    setIsLoggedIn(false);
    navigate('/');
  };

  return (
    <nav className="bg-white shadow-md py-4 px-8 flex justify-between items-center sticky top-0 z-50">
      <Link to="/" className="flex items-center gap-2 text-blue-900 font-black text-2xl">
        <GraduationCap size={32} className="text-blue-600" />
        <span>E-Doctorat</span>
      </Link>

      <div className="flex gap-6 items-center">
        {!isLoggedIn ? (
          <>
            <Link to="/login" className="flex items-center gap-1 text-gray-600 font-semibold hover:text-blue-600 transition">
              <LogIn size={20} />
              Connexion
            </Link>
            <Link to="/register" className="bg-blue-600 text-white px-5 py-2 rounded-full font-bold hover:bg-blue-700 transition flex items-center gap-1">
              <UserPlus size={20} />
              S'inscrire
            </Link>
          </>
        ) : (
          <>
            <Link to="/dashboard" className="text-gray-700 font-semibold hover:text-blue-600 transition">
              Dashboard
            </Link>
            <button
              onClick={handleLogout}
              className="text-red-600 font-semibold hover:text-red-700 transition"
            >
              Déconnexion
            </button>
          </>
        )}
      </div>
    </nav>
  );
}
