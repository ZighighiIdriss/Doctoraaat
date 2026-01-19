import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';

export default function Parcours() {
  const navigate = useNavigate();
  const [candidat, setCandidat] = useState(null);
  const [diplomes, setDiplomes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);

  const [form, setForm] = useState({
    intitule: '',
    type: '',
    dateCommission: '',
    mention: '',
    pays: '',
    etablissement: '',
    specialite: '',
    ville: '',
    province: '',
    moyenGenerale: ''
  });

  const userId = localStorage.getItem('userId');

  useEffect(() => {
    const fetchData = async () => {
      if (!userId) {
        navigate('/login');
        return;
      }
      try {
        // 1. Get Candidate info
        const candRes = await api.get(`/candidats/by-user/${userId}`);
        const candData = candRes.data;
        setCandidat(candData);

        // 2. Get Diplomes for this candidate
        const diplRes = await api.get(`/candidats/${candData.id}/diplomes`);
        setDiplomes(diplRes.data);
      } catch (err) {
        console.error("Erreur chargement parcours:", err);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, [userId, navigate]);

  const submitDiplome = async (e) => {
    e.preventDefault();
    if (!candidat) return;

    try {
      const payload = {
        ...form,
        moyenGenerale: parseFloat(form.moyenGenerale)
      };
      const res = await api.post(`/candidats/${candidat.id}/diplomes`, payload);
      setDiplomes([...diplomes, res.data]);
      setShowForm(false);
      setForm({
        intitule: '',
        type: '',
        dateCommission: '',
        mention: '',
        pays: '',
        etablissement: '',
        specialite: '',
        ville: '',
        province: '',
        moyenGenerale: ''
      });
      alert("Diplôme ajouté !");
    } catch (err) {
      console.error("Erreur ajout diplôme:", err);
      alert("Erreur lors de l'ajout du diplôme");
    }
  };

  if (loading) return <div className="p-8 text-center">Chargement...</div>;

  if (!candidat) {
    return (
      <div className="p-8 text-center">
        <h1 className="text-xl font-bold text-red-600">Profil incomplet</h1>
        <p className="mt-2">Veuillez d'abord compléter vos informations personnelles dans l'onglet Profil.</p>
        <button 
          onClick={() => navigate('/profile')}
          className="mt-4 bg-blue-600 text-white px-4 py-2 rounded"
        >
          Aller au Profil
        </button>
      </div>
    );
  }

  return (
    <div className="min-h-screen flex bg-gray-50">
      {/* Sidebar - Same as Profile */}
      <div className="w-64 bg-white shadow-md p-4 flex flex-col items-center">
        <div className="w-32 h-32 bg-gray-200 rounded-full overflow-hidden mb-4">
          <div className="w-full h-full flex items-center justify-center text-gray-400">Photo</div>
        </div>
        <h2 className="font-bold text-lg">{candidat.user?.firstName} {candidat.user?.lastName}</h2>
        <div className="w-full mt-6">
          <button onClick={() => navigate('/profile')} className="w-full text-left px-4 py-2 mb-2 hover:bg-gray-200 rounded">Informations Personnelles</button>
          <button onClick={() => navigate('/parcours')} className="w-full text-left px-4 py-2 mb-2 bg-blue-600 text-white rounded">Parcours</button>
          <button onClick={() => navigate('/postuler')} className="w-full text-left px-4 py-2 mb-2 hover:bg-gray-200 rounded">Postuler</button>
          <button onClick={() => navigate('/notifications')} className="w-full text-left px-4 py-2 hover:bg-gray-200 rounded">Notifications</button>
        </div>
      </div>

      <div className="flex-1 p-8">
        <div className="flex justify-between items-center mb-6">
          <h1 className="text-2xl font-bold text-gray-800">Mon Parcours Académique</h1>
          <button 
            onClick={() => setShowForm(!showForm)}
            className="bg-green-600 text-white px-4 py-2 rounded-lg font-semibold hover:bg-green-700"
          >
            {showForm ? "Fermer" : "+ Ajouter un Diplôme"}
          </button>
        </div>

        {showForm && (
          <form onSubmit={submitDiplome} className="bg-white p-6 rounded-xl shadow-md mb-8 grid grid-cols-2 gap-4">
            <div className="col-span-2">
              <label className="block text-sm font-semibold text-gray-600">Intitulé du diplôme</label>
              <input 
                type="text" 
                value={form.intitule} 
                onChange={e => setForm({...form, intitule: e.target.value})} 
                className="w-full p-2 border rounded mt-1" 
                required 
              />
            </div>
            
            <div>
              <label className="block text-sm font-semibold text-gray-600">Type (Bac, Licence, Master...)</label>
              <input 
                type="text" 
                value={form.type} 
                onChange={e => setForm({...form, type: e.target.value})} 
                className="w-full p-2 border rounded mt-1" 
                required 
              />
            </div>

            <div>
              <label className="block text-sm font-semibold text-gray-600">Date d'obtention</label>
              <input 
                type="date" 
                value={form.dateCommission} 
                onChange={e => setForm({...form, dateCommission: e.target.value})} 
                className="w-full p-2 border rounded mt-1" 
                required 
              />
            </div>

            <div>
              <label className="block text-sm font-semibold text-gray-600">Mention</label>
              <select 
                value={form.mention} 
                onChange={e => setForm({...form, mention: e.target.value})} 
                className="w-full p-2 border rounded mt-1" 
                required
              >
                <option value="">Sélectionnez</option>
                <option value="Très Bien">Très Bien</option>
                <option value="Bien">Bien</option>
                <option value="Assez Bien">Assez Bien</option>
                <option value="Passable">Passable</option>
              </select>
            </div>

            <div>
              <label className="block text-sm font-semibold text-gray-600">Moyenne Générale</label>
              <input 
                type="number" 
                step="0.01" 
                value={form.moyenGenerale} 
                onChange={e => setForm({...form, moyenGenerale: e.target.value})} 
                className="w-full p-2 border rounded mt-1" 
                required 
              />
            </div>

            <div>
              <label className="block text-sm font-semibold text-gray-600">Spécialité</label>
              <input 
                type="text" 
                value={form.specialite} 
                onChange={e => setForm({...form, specialite: e.target.value})} 
                className="w-full p-2 border rounded mt-1" 
                required 
              />
            </div>

            <div>
              <label className="block text-sm font-semibold text-gray-600">Établissement</label>
              <input 
                type="text" 
                value={form.etablissement} 
                onChange={e => setForm({...form, etablissement: e.target.value})} 
                className="w-full p-2 border rounded mt-1" 
                required 
              />
            </div>

            <div>
              <label className="block text-sm font-semibold text-gray-600">Pays</label>
              <input 
                type="text" 
                value={form.pays} 
                onChange={e => setForm({...form, pays: e.target.value})} 
                className="w-full p-2 border rounded mt-1" 
                required 
              />
            </div>

            <div>
              <label className="block text-sm font-semibold text-gray-600">Ville</label>
              <input 
                type="text" 
                value={form.ville} 
                onChange={e => setForm({...form, ville: e.target.value})} 
                className="w-full p-2 border rounded mt-1" 
                required 
              />
            </div>

            <div className="col-span-2">
              <button type="submit" className="w-full bg-blue-600 text-white py-2 rounded-lg font-bold hover:bg-blue-700">
                Enregistrer le diplôme
              </button>
            </div>
          </form>
        )}

        <div className="grid gap-4">
          {diplomes.length === 0 ? (
            <div className="bg-white p-6 rounded-xl shadow text-center text-gray-500">
              Aucun diplôme enregistré pour le moment.
            </div>
          ) : (
            diplomes.map((d) => (
              <div key={d.id} className="bg-white p-4 rounded-xl shadow-sm border-l-4 border-blue-600 flex justify-between items-center">
                <div>
                  <h3 className="font-bold text-blue-900">{d.intitule} ({d.type})</h3>
                  <p className="text-sm text-gray-600">{d.etablissement}, {d.ville} - {d.pays}</p>
                  <p className="text-xs text-gray-500">Obtenu le : {d.dateCommission} | Mention : {d.mention} | Moyenne : {d.moyenGenerale}</p>
                </div>
                <div className="text-right">
                   <span className="bg-blue-100 text-blue-800 text-xs font-semibold px-2.5 py-0.5 rounded uppercase">{d.specialite}</span>
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
}
