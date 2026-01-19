import { Link } from 'react-router-dom';
// 1. IMPORT DE L'IMAGE (Vérifiez bien le nom de votre fichier !)
import bgImage from '../assets/home-bg.webp';

export default function Home() {
  return (
    // CONTENEUR PRINCIPAL : Relatif pour contenir les éléments absolus
    <div className="relative min-h-[90vh] flex items-center justify-center p-6 overflow-hidden mt-[-2rem]">

      {/* COUCHE 1 : L'image de fond */}
      {/* 'absolute inset-0' la force à prendre toute la place */}
      {/* z-0 la met tout au fond */}
      <div
        className="absolute inset-0 z-0 bg-cover bg-center bg-no-repeat transform scale-105 blur-sm"
        style={{ backgroundImage: `url(${bgImage})` }}
      ></div>

      {/* COUCHE 2 : Le filtre sombre (Overlay) */}
      {/* bg-black/60 signifie fond noir avec 60% d'opacité */}
      {/* z-10 la place au-dessus de l'image */}
      <div className="absolute inset-0 bg-black/60 z-10"></div>

      {/* COUCHE 3 : Le contenu (Texte et boutons) */}
      {/* z-20 et relative pour le placer au-dessus du filtre */}
      {/* Notez qu'on change les textes en blanc pour le contraste */}
      <div className="relative z-20 flex flex-col items-center text-center text-white max-w-4xl mx-auto">
        <h1 className="text-5xl md:text-7xl font-black mb-6 leading-tight">
          E-Doctorat <span className="text-blue-400">EST Fès</span>
        </h1>
        <p className="text-xl md:text-2xl text-gray-200 mb-10 max-w-2xl">
          La plateforme officielle de gestion des doctorats. Gérez votre parcours académique vers l'excellence en toute simplicité.
        </p>
        <div className="flex flex-col sm:flex-row gap-4 w-full sm:w-auto">
          <Link to="/register" className="bg-blue-600 text-white px-10 py-4 rounded-xl font-bold text-lg shadow-lg hover:bg-blue-700 hover:scale-105 transition transform text-center">
            Commencer maintenant
          </Link>
          <Link to="/login" className="bg-transparent border-2 border-white text-white px-10 py-4 rounded-xl font-bold text-lg hover:bg-white/10 hover:scale-105 transition transform text-center">
            Se connecter
          </Link>
        </div>
      </div>
    </div>
  );
}