// src/pages/candidat/Postuler.jsx
import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Postuler() {
  const [sujets, setSujets] = useState([]);
  const [selection, setSelection] = useState([]);

  useEffect(() => {
    // Récupérer la liste des sujets depuis l'API
    const fetchSujets = async () => {
      try {
        const res = await api.get('/candidat/sujets'); // endpoint API
        setSujets(res.data);
      } catch (err) {
        console.error('Erreur lors du chargement des sujets', err);
      }
    };

    fetchSujets();
  }, []);

  const handleSelect = (sujetId) => {
    if (selection.includes(sujetId)) {
      setSelection(selection.filter(id => id !== sujetId));
    } else {
      if (selection.length < 3) {
        setSelection([...selection, sujetId]);
      } else {
        alert('Vous pouvez choisir au maximum 3 sujets.');
      }
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await api.post('/candidat/postuler', { sujets: selection });
      alert('Votre candidature a été envoyée !');
    } catch (err) {
      console.error(err);
      alert('Erreur lors de l’envoi de la candidature');
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 p-8">
      <h1 className="text-3xl font-bold mb-6">Postuler à des sujets</h1>

      {sujets.length === 0 ? (
        <p className="text-gray-700">Aucun sujet disponible pour le moment.</p>
      ) : (
        <form onSubmit={handleSubmit} className="space-y-4">
          <ul className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {sujets.map((sujet) => (
              <li key={sujet.id} className="p-4 border rounded-xl bg-white cursor-pointer hover:shadow-md transition"
                  onClick={() => handleSelect(sujet.id)}
                  style={{ backgroundColor: selection.includes(sujet.id) ? '#dbeafe' : 'white' }}
              >
                <h2 className="font-semibold">{sujet.titre}</h2>
                <p className="text-gray-600">{sujet.description}</p>
              </li>
            ))}
          </ul>

          <button
            type="submit"
            className="w-full bg-green-600 text-white py-3 rounded-xl font-bold hover:bg-green-700"
          >
            Envoyer ma candidature
          </button>
        </form>
      )}
    </div>
  );
}
