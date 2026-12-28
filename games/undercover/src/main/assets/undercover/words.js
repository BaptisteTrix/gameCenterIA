/* Paires de mots modernes, regroupées par thème. Format : [mot A, mot B] */
const EXTRA_WORDS = [
  // Réseaux sociaux
  ["Instagram","TikTok"],["Snapchat","WhatsApp"],["Facebook","LinkedIn"],["X (Twitter)","Threads"],["Pinterest","Tumblr"],
  ["BeReal","Story Instagram"],["Reel","Short"],["Story","Live"],["Like","Partage"],["Abonné","Ami"],
  ["Hashtag","Mention"],["Filtre","Retouche"],["Selfie","Photo de groupe"],["Influenceur","YouTubeur"],["Streamer","Podcasteur"],
  ["Bad buzz","Polémique"],["Trend","Challenge"],["Mème","GIF"],["Emoji","Sticker"],["Commentaire","Message privé"],
  ["Compte privé","Compte public"],["Bloquer","Masquer"],["Vue","Like"],["Algorithme","Fil d'actualité"],["Placement de produit","Collaboration"],
  ["Haters","Trolls"],["Fake news","Rumeur"],["Viral","Buzz"],["Swipe","Scroll"],["Notification","Alerte"],

  // Messagerie et téléphone
  ["Texto","Message vocal"],["Appel vidéo","Visio"],["Groupe WhatsApp","Conversation Messenger"],["Vu","Lu"],["Ghoster","Ignorer"],
  ["Emoji cœur","Emoji pouce"],["Capture d'écran","Enregistrement d'écran"],["Sonnerie","Vibreur"],["Mode avion","Mode silencieux"],["Batterie faible","Écran cassé"],
  ["Chargeur","Batterie externe"],["Câble USB","Chargeur sans fil"],["Coque","Protection d'écran"],["Forfait","Recharge"],["5G","Wi-Fi"],
  ["Bluetooth","AirDrop"],["Code PIN","Empreinte digitale"],["Reconnaissance faciale","Schéma de déverrouillage"],["Fond d'écran","Sonnerie personnalisée"],["Appli","Widget"],
  ["iPhone","Samsung"],["Android","iOS"],["Smartphone","Tablette"],["Montre connectée","Bracelet connecté"],["Écouteurs sans fil","Casque audio"],
  ["AirPods","Casque Bluetooth"],["Téléphone pliable","Phablette"],["Mise à jour","Redémarrage"],["Stockage plein","Mémoire saturée"],["Cloud","Clé USB"],

  // Streaming, séries et vidéo
  ["Netflix","Disney+"],["Prime Video","Canal+"],["YouTube","Twitch"],["Spotify","Deezer"],["Apple Music","SoundCloud"],
  ["Série","Mini-série"],["Saison","Épisode"],["Binge-watching","Marathon de films"],["Spoiler","Bande-annonce"],["Générique","Résumé de l'épisode précédent"],
  ["Documentaire","Téléréalité"],["Anime","Manga"],["Sitcom","Série policière"],["Film d'horreur","Thriller"],["Film de super-héros","Film d'action"],
  ["Dessin animé","Film d'animation"],["Plateforme de streaming","Chaîne de télé"],["Replay","Direct"],["Sous-titres","Doublage"],["Playlist","Album"],
  ["Podcast","Livre audio"],["Abonnement","Essai gratuit"],["Clip","Concert filmé"],["Vlog","Tuto"],["Unboxing","Test produit"],
  ["Réaction vidéo","Commentaire en direct"],["Télécommande","Manette"],["Smart TV","Vidéoprojecteur"],["Chromecast","Box internet"],["Écran 4K","Écran OLED"],

  // Jeux vidéo
  ["PlayStation","Xbox"],["Nintendo Switch","Steam Deck"],["Fortnite","Minecraft"],["Among Us","Fall Guys"],["Roblox","Minecraft"],
  ["League of Legends","Valorant"],["Call of Duty","Battlefield"],["FIFA","Rocket League"],["Mario Kart","Smash Bros"],["Pokémon","Zelda"],
  ["Animal Crossing","Les Sims"],["GTA","Red Dead Redemption"],["Tetris","Candy Crush"],["Clash Royale","Brawl Stars"],["Jeu mobile","Jeu en ligne"],
  ["Battle royale","Jeu de survie"],["Casque de réalité virtuelle","Lunettes connectées"],["Manette","Clavier gamer"],["Skin","Emote"],["Speedrun","Let's play"],
  ["Esport","Tournoi en ligne"],["Microtransaction","Passe de combat"],["Partie classée","Partie rapide"],["Lag","Bug"],["Sauvegarde","Checkpoint"],
  ["Niveau","Boss final"],["Coop","Multijoueur"],["Pseudo","Avatar"],["Rage quit","Abandon"],["Noob","Débutant"],

  // Internet et informatique
  ["Google","Wikipédia"],["ChatGPT","Assistant vocal"],["Siri","Alexa"],["Intelligence artificielle","Robot"],["Mot de passe","Code de vérification"],
  ["Wi-Fi","Fibre"],["Navigateur","Moteur de recherche"],["Cookie","Pop-up"],["Pub","Spam"],["Virus","Piratage"],
  ["Hacker","Arnaqueur"],["Phishing","Arnaque par SMS"],["VPN","Antivirus"],["Site web","Appli mobile"],["Ordinateur portable","Tablette"],
  ["Mac","PC"],["Clé USB","Disque dur externe"],["Imprimante","Scanner"],["Webcam","Micro"],["Écran","Moniteur"],
  ["Captcha","Code de sécurité"],["Lien","QR code"],["Téléchargement","Streaming"],["Mail","Newsletter"],["Pièce jointe","Lien de partage"],
  ["Réunion Zoom","Réunion Teams"],["Visio","Conférence téléphonique"],["Tableur","Traitement de texte"],["PDF","Capture d'écran"],["Bug","Écran bleu"],
  ["Mode sombre","Mode clair"],["Raccourci clavier","Copier-coller"],["Onglet","Fenêtre"],["Avis en ligne","Note sur 5 étoiles"],["Profil","Compte"],

  // Achats et argent modernes
  ["Amazon","Cdiscount"],["Vinted","Leboncoin"],["Shein","Zara"],["Colis","Point relais"],["Livraison","Click and collect"],
  ["Paiement sans contact","Apple Pay"],["Lydia","Virement"],["PayPal","Carte bancaire"],["Code promo","Cashback"],["Black Friday","Soldes"],
  ["Panier","Liste d'envies"],["Abonnement","Achat unique"],["Cryptomonnaie","Bitcoin"],["NFT","Œuvre numérique"],["Banque en ligne","Néobanque"],
  ["Paiement en trois fois","Crédit"],["Ticket de caisse","Facture"],["Caisse automatique","Drive"],["Retour gratuit","Remboursement"],["Seconde main","Reconditionné"],

  // Livraison et appli du quotidien
  ["Uber","Taxi"],["Uber Eats","Deliveroo"],["Livreur à vélo","Coursier"],["Airbnb","Booking"],["BlaBlaCar","Covoiturage"],
  ["Waze","Google Maps"],["Doctolib","Rendez-vous en ligne"],["Too Good To Go","Panier anti-gaspi"],["Appli de rencontre","Speed dating"],["Tinder","Bumble"],
  ["Match","Like"],["Appli météo","Appli trafic"],["Appli de sport","Podomètre"],["Agenda partagé","Rappel"],["Liste de courses","Note sur le téléphone"],

  // Transports modernes
  ["Trottinette électrique","Vélo électrique"],["Gyroroue","Hoverboard"],["Voiture électrique","Voiture hybride"],["Tesla","Voiture autonome"],["Borne de recharge","Station-service"],
  ["Vélo en libre-service","Trottinette en libre-service"],["TGV","Ouigo"],["Tramway","Bus électrique"],["Covoiturage","Autostop"],["Drone","Hélicoptère"],
  ["Monoroue","Skateboard électrique"],["Péage","Radar"],["GPS","Carte routière"],["Parking","Garage"],["Vol low-cost","Vol direct"],
  ["Navette autonome","Métro automatique"],["Scooter électrique","Moto"],["Camping-car","Van aménagé"],["Train de nuit","Avion"],["Taxi volant","Fusée"],

  // Nourriture tendance
  ["Poke bowl","Buddha bowl"],["Bubble tea","Smoothie"],["Avocado toast","Tartine"],["Burger","Smash burger"],["Tacos","Kebab"],
  ["Sushi","California roll"],["Ramen","Pho"],["Bagel","Wrap"],["Brunch","Petit-déjeuner"],["Matcha latte","Chaï latte"],
  ["Kombucha","Kéfir"],["Granola","Muesli"],["Donut","Cookie"],["Cupcake","Muffin"],["Cheesecake","Tiramisu"],
  ["Burger végétarien","Steak végétal"],["Lait d'avoine","Lait d'amande"],["Tofu","Seitan"],["Food truck","Fast-food"],["Dark kitchen","Livraison de repas"],
  ["Mochi glacé","Glace"],["Churros","Beignets"],["Nuggets","Tenders"],["Frites de patate douce","Frites"],["Boisson énergisante","Café"],
  ["Barre protéinée","Barre de céréales"],["Healthy","Détox"],["Végan","Végétarien"],["Sans gluten","Sans lactose"],["Batch cooking","Plat préparé"],
  ["Air fryer","Friteuse"],["Robot cuiseur","Mixeur"],["Machine à capsules","Cafetière"],["Pizza napolitaine","Pizza à la pelle"],["Cookie géant","Brownie"],

  // Mode et style
  ["Sneakers","Baskets"],["Hoodie","Sweat"],["Jogging","Legging"],["Crop top","Débardeur"],["Casquette","Bob"],
  ["Doudoune","Parka"],["Banane","Sacoche"],["Tote bag","Sac à dos"],["Jean large","Jean slim"],["Lunettes de soleil","Lunettes de vue"],
  ["Tatouage","Piercing"],["Coloration","Mèches"],["Barbe","Moustache"],["Faux ongles","Vernis semi-permanent"],["Extensions de cils","Mascara"],
  ["Skincare","Maquillage"],["Sérum","Crème hydratante"],["Masque en tissu","Patch pour les yeux"],["Parfum","Brume corporelle"],["Friperie","Dépôt-vente"],
  ["Marque de luxe","Marque de streetwear"],["Collab","Édition limitée"],["Drop","Précommande"],["Look du jour","Tenue de soirée"],["Fast fashion","Seconde main"],

  // Sport et bien-être
  ["Padel","Tennis"],["Crossfit","Musculation"],["Yoga","Pilates"],["Salle de sport","Coach sportif"],["Running","Marathon"],
  ["Trail","Randonnée"],["Spinning","Vélo d'appartement"],["Escalade en salle","Accrobranche"],["Paddle","Kayak"],["Surf","Skate"],
  ["Fitness","Zumba"],["Méditation","Sophrologie"],["Montre de sport","Cardiofréquencemètre"],["Protéine","Complément alimentaire"],["Étirements","Échauffement"],
  ["Foot à cinq","Futsal"],["Basket","Volley"],["MMA","Boxe"],["Wakeboard","Ski nautique"],["Pickleball","Ping-pong"],
  ["Tapis de course","Rameur"],["Bain froid","Sauna"],["Massage","Spa"],["10 000 pas","Footing"],["Gourde","Shaker"],

  // Travail et études aujourd'hui
  ["Télétravail","Bureau"],["Open space","Coworking"],["Visio","Réunion"],["Freelance","Auto-entrepreneur"],["Start-up","Entreprise"],
  ["Stage","Alternance"],["CDD","CDI"],["Entretien d'embauche","Entretien annuel"],["CV","Lettre de motivation"],["LinkedIn","Site d'offres d'emploi"],
  ["Parcoursup","Inscription en fac"],["Cours en ligne","Tuto vidéo"],["Exposé","Présentation PowerPoint"],["Partiel","Contrôle continu"],["Bachelor","Master"],
  ["Ordinateur portable","Tablette avec clavier"],["Agenda partagé","Calendrier"],["Afterwork","Pot de départ"],["Team building","Séminaire"],["Burn-out","Fatigue"],
  ["Développeur","Graphiste"],["Community manager","Chargé de communication"],["Créateur de contenu","Vidéaste"],["Livreur","Chauffeur VTC"],["Data scientist","Informaticien"],

  // Maison connectée et quotidien
  ["Enceinte connectée","Assistant vocal"],["Robot aspirateur","Aspirateur balai"],["Ampoule connectée","Lampe à détecteur"],["Thermostat connecté","Radiateur"],["Sonnette vidéo","Interphone"],
  ["Serrure connectée","Digicode"],["Caméra de surveillance","Alarme"],["Box internet","Répéteur Wi-Fi"],["Frigo connecté","Cave à vin"],["Panneau solaire","Éolienne"],
  ["Poubelle de tri","Composteur"],["Gourde réutilisable","Bouteille en plastique"],["Sac en tissu","Sac plastique"],["Coloc","Studio"],["Tiny house","Mobil-home"],
  ["Plaid","Couette"],["Canapé d'angle","Pouf"],["Bureau assis-debout","Fauteuil gamer"],["Ring light","Lampe de bureau"],["Diffuseur d'huiles","Bougie parfumée"],

  // Écologie et société
  ["Écologie","Développement durable"],["Recyclage","Compost"],["Zéro déchet","Vrac"],["Circuit court","Producteur local"],["Bio","Local"],
  ["Réchauffement climatique","Canicule"],["Voiture électrique","Vélo"],["Covoiturage","Transports en commun"],["Grève","Manifestation"],["Pétition en ligne","Cagnotte en ligne"],
  ["Pass Navigo","Ticket de métro"],["Masque","Gel hydroalcoolique"],["Confinement","Couvre-feu"],["Vaccin","Test PCR"],["Attestation","QR code"],
  ["Fête des voisins","Vide-grenier"],["Repair café","Atelier de réparation"],["Friperie","Vinted"],["Potager urbain","Jardin partagé"],["Ressourcerie","Brocante"],

  // Fêtes et sorties
  ["Festival","Concert"],["Soirée à thème","Soirée déguisée"],["Escape game","Laser game"],["Karaoké","Blind test"],["Bowling","Billard"],
  ["Bar à cocktails","Bar à bières"],["Rooftop","Terrasse"],["Apéro","Afterwork"],["Barbecue","Pique-nique"],["EVJF","EVG"],
  ["Gender reveal","Baby shower"],["Anniversaire surprise","Fête d'anniversaire"],["Nouvel An","Réveillon"],["Halloween","Carnaval"],["Saint-Valentin","Fête des mères"],
  ["Black Friday","Cyber Monday"],["Quiz en ligne","Jeu de société"],["Soirée jeux","Soirée film"],["Boîte de nuit","Bar dansant"],["Trampoline park","Parc d'attractions"],
  ["Spectacle d'humour","Stand-up"],["Avant-première","Séance de cinéma"],["Salon du jeu vidéo","Convention de manga"],["Cosplay","Déguisement"],["Feu d'artifice","Spectacle de drones"],

  // Musique d'aujourd'hui
  ["Rap","Trap"],["Pop","Électro"],["Reggaeton","Afrobeat"],["K-pop","J-pop"],["DJ","Producteur"],
  ["Featuring","Remix"],["Single","Album"],["Clip","Lyrics"],["Concert","Showcase"],["Tournée","Festival"],
  ["Playlist","Radio"],["Casque","Enceinte Bluetooth"],["Vinyle","Streaming"],["Freestyle","Battle"],["Autotune","Vocoder"],
  ["Chanteur","Rappeur"],["Tube de l'été","Musique de pub"],["Danse TikTok","Chorégraphie"],["Karaoké","Chant en live"],["Disque d'or","Million de vues"],

  // Voyages
  ["Road trip","Voyage organisé"],["Sac à dos","Valise cabine"],["Auberge de jeunesse","Airbnb"],["Glamping","Camping"],["Van","Camping-car"],
  ["Billet électronique","Carte d'embarquement"],["Escale","Correspondance"],["Vol low-cost","Train"],["Visa","Passeport"],["Selfie devant un monument","Carte postale"],
  ["Guide touristique","Blog de voyage"],["Séjour all inclusive","Club de vacances"],["Croisière","Ferry"],["Surf trip","Séjour au ski"],["Staycation","Week-end"],

  // Expressions et vie d'ados
  ["Crush","Coup de cœur"],["Date","Rencard"],["Ex","Ancien crush"],["Meilleur ami","Pote"],["Bestie","Confident"],
  ["Prise de tête","Embrouille"],["Ghosting","Silence radio"],["FOMO","Ennui"],["Procrastination","Flemme"],["Mood","Humeur"],
  ["Stress","Pression"],["Selfie","Autoportrait"],["Story","Photo de profil"],["Pyjama party","Soirée entre amis"],["Gaming","Série"],
  ["Trottinette","Skateboard"],["Écouteurs","Casque"],["Écran","Livre"],["Argent de poche","Petit boulot"],["Permis","Code de la route"],

  // Super-héros, fiction et personnages
  ["Super-héros","Super-vilain"],["Batman","Iron Man"],["Spider-Man","Black Panther"],["Wonder Woman","Captain Marvel"],["Superman","Thor"],
  ["Hulk","La Chose"],["Avengers","X-Men"],["Star Wars","Star Trek"],["Jedi","Sith"],["Dark Vador","Voldemort"],
  ["Harry Potter","Percy Jackson"],["Hunger Games","Divergente"],["Le Seigneur des anneaux","Game of Thrones"],["Dragon","Wyverne"],["Zombie","Vampire"],
  ["Robot","Androïde"],["Extraterrestre","Mutant"],["Pokémon","Digimon"],["Pikachu","Évoli"],["Naruto","One Piece"],
  ["Dragon Ball","My Hero Academia"],["Shrek","Le Chat Potté"],["Toy Story","Cars"],["La Reine des neiges","Vaiana"],["Minions","Les Lapins crétins"],

  // Technologies du futur
  ["Métavers","Réalité virtuelle"],["Réalité augmentée","Hologramme"],["Voiture volante","Drone taxi"],["Robot humanoïde","Intelligence artificielle"],["Impression 3D","Découpe laser"],
  ["Puce électronique","Implant"],["Fusée réutilisable","Navette spatiale"],["Tourisme spatial","Station spatiale"],["Mars","Lune"],["Satellite","Télescope"],
  ["Ordinateur quantique","Superordinateur"],["Exosquelette","Prothèse"],["Lunettes connectées","Lentilles connectées"],["Assistant IA","Chatbot"],["Deepfake","Montage photo"],
  ["Livraison par drone","Livraison par robot"],["Voiture autonome","Métro sans conducteur"],["Énergie solaire","Énergie éolienne"],["Batterie","Pile à hydrogène"],["Cryptomonnaie","Monnaie numérique"]
];
