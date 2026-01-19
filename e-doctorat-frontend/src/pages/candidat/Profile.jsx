import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';

export default function Profile() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    cne: '',
    cin: '',
    nom: '',
    prenom: '',
    nomCandidatAr: '',
    prenomCandidatAr: '',
    dateDeNaissance: '',
    sexe: '',
    adresse: '',
    adresseAr: '',
    ville: '',
    villeDeNaissance: '',
    villeDeNaissanceAr: '',
    telCandidat: '',
    paysId: '',
    fonctionaire: false,
    typeDeHandiCape: 'Aucun',
    academie: '',
    situationFamiliale: '',
    photo: null
  });

  const [countries, setCountries] = useState([]);

  useEffect(() => {
    const fetchData = async () => {
      try {
        // 1. Fetch countries list for the dropdown
        const countriesRes = await api.get('/candidats/pays');
        setCountries(countriesRes.data);

        // 2. Fetch user data using userId from localStorage
        const userId = localStorage.getItem('userId');
        if (userId) {
          const res = await api.get(`/candidats/by-user/${userId}`);
          const data = res.data;

          setForm(prev => ({
            ...prev,
            cne: data.cne || '',
            cin: data.cin || '',
            nom: data.user?.firstName || '',
            prenom: data.user?.lastName || '',
            nomCandidatAr: data.nomCandidatAr || '',
            prenomCandidatAr: data.prenomCandidatAr || '',
            dateDeNaissance: data.dateDeNaissance || '',
            sexe: data.sexe || '',
            adresse: data.adresse || '',
            adresseAr: data.adresseAr || '',
            ville: data.ville || '',
            villeDeNaissance: data.villeDeNaissance || '',
            villeDeNaissanceAr: data.villeDeNaissanceAr || '',
            telCandidat: data.telCandidat || '',
            paysId: data.pays?.id || '',
            fonctionaire: data.fonctionaire || false,
            typeDeHandiCape: data.typeDeHandiCape || 'Aucun',
            academie: data.academie || '',
            situationFamiliale: data.situationFamiliale || '',
          }));
        }
      } catch (err) {
        console.error("Erreur de chargement :", err);
      }
    };

    fetchData();
  }, []);

  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (!file) return;
    if (file.size > 1024 * 1024) {
      alert("La photo doit être ≤ 1MB");
      return;
    }
    setForm({ ...form, photo: file });
  };

  const submit = async (e) => {
    e.preventDefault();

    const userId = localStorage.getItem('userId');
    if (!userId) {
      alert("Session expirée, veuillez vous reconnecter");
      return;
    }

    // Validation: only check mandatory fields
    const mandatoryFields = ['cne', 'cin', 'nomCandidatAr', 'prenomCandidatAr', 'dateDeNaissance', 'sexe', 'adresse', 'adresseAr', 'ville', 'telCandidat', 'paysId', 'situationFamiliale', 'academie'];
    for (let field of mandatoryFields) {
      if (!form[field]) {
        alert(`Le champ ${field} est obligatoire`);
        return;
      }
    }

    // Prepare JSON payload (Backend expects JSON @RequestBody)
    const payload = {
      cne: form.cne,
      cin: form.cin,
      nomCandidatAr: form.nomCandidatAr,
      prenomCandidatAr: form.prenomCandidatAr,
      dateDeNaissance: form.dateDeNaissance,
      sexe: form.sexe,
      villeDeNaissance: form.villeDeNaissance,
      villeDeNaissanceAr: form.villeDeNaissanceAr,
      ville: form.ville || form.villeDeNaissance,
      adresse: form.adresse,
      adresseAr: form.adresseAr,
      telCandidat: form.telCandidat,
      fonctionaire: form.fonctionaire,
      paysId: parseInt(form.paysId),
      situationFamiliale: form.situationFamiliale,
      academie: form.academie,
      typeDeHandiCape: form.typeDeHandiCape,
      etatDossier: 0,
      pathCv: '',
      pathPhoto: ''
    };

    try {
      const res = await api.post(`/candidats/${userId}/profile`, payload);
      alert(res.data.message || "Profil mis à jour !");
      navigate('/dashboard');
    } catch (err) {
      console.error("Erreur complète :", err);
      const errorMsg = err.response?.data?.message || err.response?.data || "Erreur lors de la mise à jour du profil";
      alert(typeof errorMsg === 'string' ? errorMsg : JSON.stringify(errorMsg));
    }
  };

  return (
    <div className="min-h-screen flex bg-gray-50">
      {/* Sidebar */}
      <div className="w-64 bg-white shadow-md p-4 flex flex-col items-center">
        <div className="w-32 h-32 bg-gray-200 rounded-full overflow-hidden mb-4">
          {form.photo ? (
            <img src={URL.createObjectURL(form.photo)} alt="Photo Profil" className="w-full h-full object-cover" />
          ) : (
            <div className="w-full h-full flex items-center justify-center text-gray-400">Photo</div>
          )}
        </div>
        <h2 className="font-bold text-lg">{form.prenom} {form.nom}</h2>
        <p className="text-gray-500 text-sm mb-6">{form.email}</p>

        <div className="w-full">
          <button className="w-full text-left px-4 py-2 mb-2 bg-blue-600 text-white rounded">Informations Personnelles</button>
          <button className="w-full text-left px-4 py-2 mb-2 hover:bg-gray-200 rounded">Parcours</button>
          <button className="w-full text-left px-4 py-2 mb-2 hover:bg-gray-200 rounded">Postuler</button>
          <button className="w-full text-left px-4 py-2 hover:bg-gray-200 rounded">Notifications</button>
        </div>
      </div>

      {/* Formulaire */}
      <div className="flex-1 p-8">
        <h1 className="text-2xl font-bold mb-6">Informations Personnelles</h1>
        <form onSubmit={submit} className="grid grid-cols-4 gap-6">

          {/* Nom */}
          <div className="col-span-2">
            <label className="block mb-1 font-semibold text-blue-800">Nom</label>
            <input type="text" value={form.nom} onChange={e => setForm({...form, nom: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Prénom */}
          <div className="col-span-2">
            <label className="block mb-1 font-semibold text-blue-800">Prénom</label>
            <input type="text" value={form.prenom} onChange={e => setForm({...form, prenom: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* CIN */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">CIN</label>
            <input type="text" value={form.cin} onChange={e => setForm({...form, cin: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* CNE */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">CNE</label>
            <input type="text" value={form.cne} onChange={e => setForm({...form, cne: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Nom en arabe */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Nom en arabe</label>
            <input type="text" value={form.nomCandidatAr} onChange={e => setForm({...form, nomCandidatAr: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Prénom en arabe */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Prénom en arabe</label>
            <input type="text" value={form.prenomCandidatAr} onChange={e => setForm({...form, prenomCandidatAr: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Date de naissance */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Date de naissance</label>
            <input type="date" value={form.dateDeNaissance} onChange={e => setForm({...form, dateDeNaissance: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Sexe */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Sexe</label>
            <select value={form.sexe} onChange={e => setForm({...form, sexe: e.target.value})} className="w-full p-3 border rounded-lg" required>
              <option value="">Sélectionnez</option>
              <option value="Homme">Homme</option>
              <option value="Femme">Femme</option>
            </select>
          </div>

          {/* Situation Familiale */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Situation Familiale</label>
            <select value={form.situationFamiliale} onChange={e => setForm({...form, situationFamiliale: e.target.value})} className="w-full p-3 border rounded-lg" required>
              <option value="">Sélectionnez</option>
              <option value="Célibataire">Célibataire</option>
              <option value="Marié(e)">Marié(e)</option>
              <option value="Divorcé(e)">Divorcé(e)</option>
              <option value="Veuf(ve)">Veuf(ve)</option>
            </select>
          </div>

          {/* Adresse */}
          <div className="col-span-2">
            <label className="block mb-1 font-semibold text-blue-800">Adresse</label>
            <input type="text" value={form.adresse} onChange={e => setForm({...form, adresse: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Adresse Arabe */}
          <div className="col-span-2">
            <label className="block mb-1 font-semibold text-blue-800">Adresse (Arabe)</label>
            <input type="text" value={form.adresseAr} onChange={e => setForm({...form, adresseAr: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Ville actuelle */}
          <div className="col-span-2">
            <label className="block mb-1 font-semibold text-blue-800">Ville actuelle</label>
            <input type="text" value={form.ville} onChange={e => setForm({...form, ville: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Académie */}
          <div className="col-span-2">
            <label className="block mb-1 font-semibold text-blue-800">Académie</label>
            <input type="text" value={form.academie} onChange={e => setForm({...form, academie: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Ville de naissance FR */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Ville de naissance (Français)</label>
            <input type="text" value={form.villeDeNaissance} onChange={e => setForm({...form, villeDeNaissance: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Ville de naissance AR */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Ville de naissance (Arabe)</label>
            <input type="text" value={form.villeDeNaissanceAr} onChange={e => setForm({...form, villeDeNaissanceAr: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Téléphone */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Téléphone</label>
            <input type="tel" value={form.telCandidat} onChange={e => setForm({...form, telCandidat: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Pays */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Pays</label>
            <select
              value={form.paysId}
              onChange={e => setForm({ ...form, paysId: e.target.value })}
              className="w-full p-3 border rounded-lg"
              required
            >
              <option value="">Sélectionnez un pays</option>
              {countries.map(country => (
                <option key={country.id} value={country.id}>{country.nom}</option>
              ))}
            </select>
          </div>


          {/* Fonctionnaire */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Fonctionnaire</label>
            <select
  value={form.fonctionaire === true ? "Oui" : form.fonctionaire === false ? "Non" : ""}
  onChange={e =>
    setForm({
      ...form,
      fonctionaire: e.target.value === "Oui"
    })
} className="w-full p-3 border rounded-lg" required>
              <option value="">Sélectionnez</option>
              <option value="Oui">Oui</option>
              <option value="Non">Non</option>
            </select>
          </div>

          {/* Type de Handicap */}
          <div>
            <label className="block mb-1 font-semibold text-blue-800">Type de Handicap</label>
            <input type="text" value={form.typeDeHandiCape} onChange={e => setForm({...form, typeDeHandiCape: e.target.value})} className="w-full p-3 border rounded-lg" required />
          </div>

          {/* Photo */}
          <div className="col-span-2">
            <label className="block mb-1 font-semibold text-blue-800">Photo (≤1MB)</label>
            <div className="flex items-center border border-gray-300 rounded-xl p-4 space-x-4">
              <button
                type="button"
                onClick={() => document.getElementById("photoInput").click()}
                className="px-4 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600 transition"
              >
                Choisir une photo
              </button>
              <input
                type="file"
                id="photoInput"
                accept="image/*"
                onChange={handleFileChange}
                className="hidden"
              />
              {form.photo && (
                <span className="text-gray-600 text-sm">{form.photo.name}</span>
              )}
            </div>
          </div>

          {/* Confirmer */}
          <div className="col-span-4">
            <button type="submit" className="w-full py-3 bg-blue-600 text-white font-semibold rounded-lg hover:bg-blue-700 transition">
              Confirmer
            </button>
          </div>

        </form>
      </div>
    </div>
  );
}
