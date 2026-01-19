// src/pages/candidat/Dashboard.jsx
import { Link } from 'react-router-dom';

export default function Dashboard() {
  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <h1 className="text-3xl font-bold mb-6">Bienvenue sur le Dashboard Candidat</h1>
      
      <p className="mb-4 text-gray-700">
        Depuis ici, vous pouvez accéder à toutes vos fonctionnalités :
      </p>

      <ul className="space-y-3">
        <li>
          <Link
            to="/profile"
            className="text-blue-600 font-semibold hover:underline"
          >
            Compléter votre profil
          </Link>
        </li>
        <li>
          <Link
            to="/parcours"
            className="text-blue-600 font-semibold hover:underline"
          >
            Ajouter votre parcours académique
          </Link>
        </li>
        <li>
          <Link
            to="/postuler"
            className="text-blue-600 font-semibold hover:underline"
          >
            Postuler à des sujets
          </Link>
        </li>
        <li>
          <Link
            to="/notifications"
            className="text-blue-600 font-semibold hover:underline"
          >
            Voir vos notifications
          </Link>
        </li>
      </ul>
    </div>
  );
}
