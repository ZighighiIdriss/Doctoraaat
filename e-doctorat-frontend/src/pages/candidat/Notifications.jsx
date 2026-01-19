// src/pages/candidat/Notifications.jsx
import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Notifications() {
  const [notifications, setNotifications] = useState([]);

  useEffect(() => {
    // Fonction pour récupérer les notifications depuis le backend
    const fetchNotifications = async () => {
      try {
        const res = await api.get('/candidat/notifications'); // endpoint API
        setNotifications(res.data);
      } catch (err) {
        console.error('Erreur lors du chargement des notifications', err);
      }
    };

    fetchNotifications();
  }, []);

  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <h1 className="text-3xl font-bold mb-6">Vos Notifications</h1>

      {notifications.length === 0 ? (
        <p className="text-gray-700">Vous n’avez aucune notification pour le moment.</p>
      ) : (
        <ul className="space-y-4">
          {notifications.map((notif) => (
            <li key={notif.id} className="p-4 bg-white rounded-xl shadow hover:shadow-md transition">
              <p className="font-semibold text-gray-900">{notif.type.toUpperCase()}</p>
              <p className="text-gray-700">{notif.message}</p>
              <p className="text-gray-400 text-sm">{new Date(notif.date).toLocaleString()}</p>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
