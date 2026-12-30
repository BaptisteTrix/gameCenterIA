/* Paires de mots modernes, courtes et faciles à deviner (même pour Mister White). Format : [mot A, mot B] */
const EXTRA_WORDS = [
  // Réseaux sociaux et téléphone
  ["Instagram","TikTok"],["Snapchat","WhatsApp"],["Facebook","LinkedIn"],["Twitter","Threads"],["Selfie","Photo"],
  ["Story","Reel"],["Like","Partage"],["Abonné","Ami"],["Hashtag","Emoji"],["Filtre","Retouche"],
  ["Influenceur","Youtubeur"],["Streamer","Podcasteur"],["Mème","GIF"],["Sticker","Emoji"],["Buzz","Rumeur"],
  ["Texto","Vocal"],["Appel","Visio"],["Sonnerie","Vibreur"],["Chargeur","Câble"],["Batterie","Pile"],
  ["Coque","Housse"],["Forfait","Recharge"],["Wi-Fi","Bluetooth"],["Appli","Widget"],["iPhone","Samsung"],
  ["Android","iOS"],["Smartphone","Tablette"],["Montre","Bracelet"],["Écouteurs","Casque"],["AirPods","Enceinte"],
  ["Notif","Alerte"],["Swipe","Scroll"],["Pseudo","Avatar"],["Profil","Compte"],["Clic","Tap"],

  // Streaming et écrans
  ["Netflix","Disney+"],["YouTube","Twitch"],["Spotify","Deezer"],["Série","Film"],["Saison","Épisode"],
  ["Spoiler","Teaser"],["Anime","Manga"],["Podcast","Radio"],["Playlist","Album"],["Clip","Concert"],
  ["Replay","Direct"],["Vlog","Tuto"],["Volume","Son"],["Écran","Projecteur"],["Télé","Ordinateur"],
  ["Sitcom","Feuilleton"],["Reportage","Interview"],["Téléréalité","Jeu télé"],["Abonnement","Location"],["Générique","Intro"],

  // Jeux vidéo
  ["PlayStation","Xbox"],["Switch","Wii"],["Fortnite","Minecraft"],["Roblox","Minecraft"],["Mario","Sonic"],
  ["Pokémon","Zelda"],["Tetris","Pac-Man"],["FIFA","PES"],["Console","PC"],["Manette","Joystick"],
  ["Skin","Costume"],["Niveau","Mission"],["Boss","Monstre"],["Bug","Panne"],["Lag","Retard"],
  ["Noob","Débutant"],["Esport","Tournoi"],["Sauvegarde","Checkpoint"],["Arcade","Flipper"],["Casque VR","Lunettes 3D"],
  ["Sims","Lego"],["Uno","Belote"],["Monopoly","Cluedo"],["Échecs","Dames"],["Puzzle","Casse-tête"],

  // Internet et tech
  ["Google","Wikipédia"],["ChatGPT","Siri"],["Alexa","Siri"],["Robot","Androïde"],["Code","Badge"],
  ["Fibre","ADSL"],["Navigateur","Moteur"],["Cookie","Pop-up"],["Pub","Spam"],["Virus","Piratage"],
  ["Hacker","Pirate"],["Arnaque","Escroquerie"],["Site","Appli"],["Laptop","Tablette"],["Mac","PC"],
  ["Clé USB","Disque dur"],["Imprimante","Scanner"],["Webcam","Micro"],["Clavier","Souris"],["Écran","Moniteur"],
  ["Lien","QR code"],["Mail","SMS"],["Zoom","Teams"],["PDF","Image"],["Cloud","Serveur"],
  ["Drone","Hélico"],["Hologramme","Laser"],["Puce","Processeur"],["Logiciel","Appli"],["Code","Programme"],

  // Achats et argent
  ["Amazon","Cdiscount"],["Vinted","Leboncoin"],["Shein","Zara"],["Colis","Lettre"],["Livraison","Retrait"],
  ["Carte","Espèces"],["PayPal","Lydia"],["Promo","Soldes"],["Panier","Caddie"],["Bitcoin","Euro"],
  ["Crédit","Prêt"],["Ticket","Facture"],["Drive","Supermarché"],["Retour","Échange"],["Occasion","Neuf"],

  // Applis et services
  ["Uber","Taxi"],["Deliveroo","Uber Eats"],["Airbnb","Hôtel"],["BlaBlaCar","Covoiturage"],["Waze","GPS"],
  ["Tinder","Meetic"],["Doctolib","Agenda"],["Météo","Calendrier"],["Podomètre","Chrono"],["Réveil","Minuteur"],

  // Transports
  ["Trottinette","Vélo"],["Hoverboard","Skate"],["Tesla","Voiture"],["Scooter","Moto"],["Tram","Métro"],
  ["TGV","TER"],["Bus","Car"],["Avion","Fusée"],["Taxi","VTC"],["Van","Camping-car"],
  ["Péage","Radar"],["Parking","Garage"],["Rollers","Patins"],["Gyroroue","Monoroue"],["Ferry","Paquebot"],

  // Nourriture tendance
  ["Poke","Sushi"],["Bubble tea","Smoothie"],["Burger","Kebab"],["Tacos","Burrito"],["Ramen","Pho"],
  ["Bagel","Wrap"],["Brunch","Goûter"],["Matcha","Café"],["Kombucha","Soda"],["Granola","Muesli"],
  ["Donut","Cookie"],["Cupcake","Muffin"],["Cheesecake","Tiramisu"],["Tofu","Seitan"],["Food truck","Fast-food"],
  ["Mochi","Glace"],["Churros","Beignet"],["Nuggets","Tenders"],["Frites","Chips"],["Red Bull","Monster"],
  ["Pizza","Calzone"],["Crêpe","Pancake"],["Gaufre","Crêpe"],["Nutella","Confiture"],["Ketchup","Mayo"],
  ["Coca","Pepsi"],["Avocat","Houmous"],["Nachos","Chips"],["Brownie","Cookie"],["Croissant","Brioche"],
  ["Latte","Cappuccino"],["Mojito","Spritz"],["Bière","Cidre"],["Expresso","Ristretto"],["Milkshake","Frappé"],
  ["Vegan","Végétarien"],["Bio","Local"],["Air fryer","Friteuse"],["Thermomix","Mixeur"],["Nespresso","Cafetière"],
  ["Sushi","Maki"],["Dim sum","Gyoza"],["Falafel","Houmous"],["Hot-dog","Sandwich"],["Panini","Croque"],

  // Mode et beauté
  ["Sneakers","Baskets"],["Hoodie","Sweat"],["Jogging","Legging"],["Crop top","Débardeur"],["Casquette","Bob"],
  ["Doudoune","Parka"],["Banane","Sacoche"],["Tote bag","Cabas"],["Jean","Short"],["Lunettes","Lentilles"],
  ["Tatouage","Piercing"],["Coloration","Mèches"],["Barbe","Moustache"],["Faux ongles","Vernis"],["Mascara","Eye-liner"],
  ["Sérum","Crème"],["Masque","Gommage"],["Parfum","Déodorant"],["Friperie","Brocante"],["Luxe","Streetwear"],
  ["Tongs","Claquettes"],["Chaussettes","Collants"],["Pyjama","Peignoir"],["Bonnet","Cagoule"],["Écharpe","Foulard"],

  // Sport et bien-être
  ["Padel","Tennis"],["Crossfit","Musculation"],["Yoga","Pilates"],["Running","Marathon"],["Trail","Randonnée"],
  ["Spinning","Vélo"],["Escalade","Grimpe"],["Paddle","Kayak"],["Surf","Skate"],["Zumba","Fitness"],
  ["Méditation","Sieste"],["Protéine","Vitamine"],["Foot","Futsal"],["Basket","Volley"],["MMA","Boxe"],
  ["Ping-pong","Badminton"],["Sauna","Hammam"],["Massage","Spa"],["Gourde","Bouteille"],["Coach","Arbitre"],
  ["Ski","Snowboard"],["Golf","Mini-golf"],["Natation","Plongée"],["Judo","Karaté"],["Rugby","Hockey"],

  // Travail et école
  ["Télétravail","Bureau"],["Coworking","Open space"],["Réunion","Visio"],["Freelance","Salarié"],["Start-up","Entreprise"],
  ["Stage","Alternance"],["CDD","CDI"],["Entretien","Examen"],["CV","Lettre"],["Patron","Manager"],
  ["Exposé","Oral"],["Partiel","Contrôle"],["Licence","Master"],["Cartable","Trousse"],["Prof","Élève"],
  ["Afterwork","Apéro"],["Séminaire","Formation"],["Burn-out","Fatigue"],["Développeur","Graphiste"],["Livreur","Facteur"],

  // Maison
  ["Enceinte","Radio"],["Robot","Aspirateur"],["Ampoule","Lampe"],["Thermostat","Radiateur"],["Interphone","Sonnette"],
  ["Digicode","Clé"],["Alarme","Caméra"],["Box","Routeur"],["Frigo","Congélateur"],["Micro-ondes","Four"],
  ["Solaire","Éolien"],["Compost","Poubelle"],["Coloc","Studio"],["Plaid","Couette"],["Canapé","Fauteuil"],
  ["Bougie","Diffuseur"],["Vaisselle","Évier"],["Douche","Bain"],["Balcon","Terrasse"],["Ascenseur","Escalier"],

  // Société et écologie
  ["Recyclage","Compost"],["Vrac","Emballage"],["Grève","Manif"],["Pétition","Vote"],["Cagnotte","Tirelire"],
  ["Masque","Gel"],["Confinement","Couvre-feu"],["Vaccin","Test"],["Canicule","Sécheresse"],["Tempête","Orage"],
  ["Climat","Météo"],["Écolo","Bio"],["Plastique","Carton"],["Potager","Jardin"],["Pollution","Smog"],

  // Sorties et fêtes
  ["Festival","Concert"],["Escape game","Laser game"],["Karaoké","Blind test"],["Bowling","Billard"],["Rooftop","Terrasse"],
  ["Apéro","Dîner"],["Barbecue","Pique-nique"],["EVJF","Mariage"],["Fête","Soirée"],["Halloween","Carnaval"],
  ["Noël","Nouvel An"],["Cupidon","Rendez-vous"],["Boîte","Bar"],["Trampoline","Toboggan"],["Stand-up","Spectacle"],
  ["Cinéma","Théâtre"],["Cosplay","Déguisement"],["Pétard","Fumigène"],["Kermesse","Manège"],["Quiz","Devinette"],

  // Musique
  ["Rap","Trap"],["Pop","Électro"],["Reggaeton","Salsa"],["K-pop","J-pop"],["DJ","Rappeur"],
  ["Remix","Reprise"],["Single","Album"],["Vinyle","CD"],["Freestyle","Battle"],["Autotune","Micro"],
  ["Chanteur","Rappeur"],["Tube","Hit"],["Choré","Danse"],["Guitare","Basse"],["Piano","Synthé"],

  // Voyages
  ["Road trip","Croisière"],["Valise","Sac"],["Auberge","Hôtel"],["Glamping","Camping"],["Passeport","Visa"],
  ["Escale","Transit"],["Plage","Piscine"],["Montagne","Mer"],["Île","Presqu'île"],["Souvenir","Cadeau"],
  ["Week-end","Vacances"],["Bronzage","Soleil"],["Tente","Cabane"],["Aéroport","Gare"],["Selfie","Panorama"],

  // Vie quotidienne et relations
  ["Crush","Flirt"],["Date","Rencard"],["Ex","Crush"],["Pote","Collègue"],["Bestie","Confident"],
  ["Embrouille","Dispute"],["Ghosting","Silence"],["Flemme","Fatigue"],["Mood","Humeur"],["Stress","Panique"],
  ["Permis","Code"],["Coloc","Voisin"],["Bébé","Enfant"],["Mamie","Papi"],["Chat","Chien"],
  ["Hamster","Lapin"],["Perroquet","Perruche"],["Poisson","Tortue"],["Cheval","Poney"],["Licorne","Pégase"],

  // Fiction et personnages
  ["Batman","Iron Man"],["Spider-Man","Superman"],["Hulk","Thor"],["Avengers","X-Men"],["Star Wars","Star Trek"],
  ["Jedi","Sith"],["Dark Vador","Voldemort"],["Poudlard","Narnia"],["Dragon","Dinosaure"],["Zombie","Vampire"],
  ["Pikachu","Mickey"],["Naruto","One Piece"],["Shrek","Ogre"],["Minions","Schtroumpfs"],["Elsa","Raiponce"],
  ["Sorcier","Magicien"],["Pirate","Viking"],["Ninja","Samouraï"],["Alien","Martien"],["Fantôme","Squelette"],

  // Futur et espace
  ["Métavers","Jeu vidéo"],["Robot","Cyborg"],["Fusée","Satellite"],["Mars","Lune"],["Astronaute","Pilote"],
  ["Télescope","Jumelles"],["Planète","Étoile"],["Comète","Météorite"],["Galaxie","Univers"],["Navette","Station"],

  // Cuisine du quotidien
  ["Pizza","Quiche"],["Pâtes","Riz"],["Soupe","Purée"],["Salade","Crudités"],["Omelette","Crêpe"],["Steak","Escalope"],["Poulet","Dinde"],["Saucisse","Merguez"],["Jambon","Bacon"],["Fromage","Yaourt"],
  ["Beurre","Margarine"],["Lait","Crème"],["Pain","Baguette"],["Biscotte","Toast"],["Céréales","Porridge"],["Miel","Sirop"],["Sucre","Sel"],["Poivre","Piment"],["Huile","Vinaigre"],["Moutarde","Mayo"],
  ["Chocolat","Caramel"],["Bonbon","Sucette"],["Chewing-gum","Bonbon"],["Glace","Sorbet"],["Gâteau","Tarte"],["Flan","Crème"],["Mousse","Flan"],["Biscuit","Gaufrette"],["Madeleine","Financier"],["Éclair","Chou"],
  ["Raclette","Fondue"],["Tartiflette","Gratin"],["Lasagnes","Gratin"],["Couscous","Tajine"],["Paella","Risotto"],["Kebab","Shawarma"],["Sandwich","Wrap"],["Hamburger","Cheeseburger"],["Frites","Potatoes"],["Hot-dog","Croque"],
  ["Sushi","Sashimi"],["Nems","Samoussa"],["Curry","Chili"],["Fajitas","Tacos"],["Ravioli","Gnocchi"],["Spaghetti","Tagliatelle"],["Pesto","Bolognaise"],["Quinoa","Boulgour"],["Lentilles","Pois chiches"],["Haricots","Petits pois"],

  // Fruits et légumes
  ["Pomme","Poire"],["Banane","Mangue"],["Orange","Clémentine"],["Citron","Pamplemousse"],["Fraise","Framboise"],["Cerise","Prune"],["Pêche","Abricot"],["Raisin","Groseille"],["Kiwi","Litchi"],["Ananas","Coco"],
  ["Melon","Pastèque"],["Myrtille","Mûre"],["Figue","Datte"],["Grenade","Papaye"],["Tomate","Poivron"],["Carotte","Navet"],["Courgette","Concombre"],["Aubergine","Courge"],["Brocoli","Chou-fleur"],["Épinard","Salade"],
  ["Patate","Topinambour"],["Oignon","Échalote"],["Ail","Gingembre"],["Champignon","Truffe"],["Maïs","Blé"],["Potiron","Citrouille"],["Radis","Betterave"],["Poireau","Céleri"],["Asperge","Endive"],["Persil","Basilic"],
  ["Noisette","Amande"],["Noix","Cacahuète"],["Pistache","Cajou"],["Olive","Câpre"],["Menthe","Basilic"],["Cannelle","Vanille"],["Thym","Romarin"],["Riz","Semoule"],["Fève","Lentille"],["Châtaigne","Marron"],

  // Boissons
  ["Café","Thé"],["Eau","Soda"],["Jus","Sirop"],["Limonade","Orangina"],["Vin","Champagne"],["Whisky","Rhum"],["Vodka","Gin"],["Bière","Panaché"],["Cocktail","Punch"],["Chocolat","Lait"],
  ["Tisane","Infusion"],["Sangria","Kir"],["Pastis","Ricard"],["Smoothie","Jus"],["Eau gazeuse","Perrier"],["Thé glacé","Ice tea"],["Grenadine","Menthe"],["Cidre","Poiré"],["Saké","Soju"],["Tequila","Mezcal"],

  // Animaux
  ["Lion","Tigre"],["Loup","Renard"],["Ours","Panda"],["Girafe","Zèbre"],["Éléphant","Rhinocéros"],["Singe","Gorille"],["Kangourou","Koala"],["Dauphin","Baleine"],["Requin","Orque"],["Pingouin","Manchot"],
  ["Hibou","Chouette"],["Aigle","Faucon"],["Corbeau","Pie"],["Pigeon","Mouette"],["Poule","Canard"],["Coq","Dinde"],["Cochon","Sanglier"],["Vache","Taureau"],["Mouton","Chèvre"],["Âne","Mule"],
  ["Serpent","Lézard"],["Crocodile","Alligator"],["Grenouille","Crapaud"],["Tortue","Escargot"],["Abeille","Guêpe"],["Papillon","Libellule"],["Fourmi","Termite"],["Araignée","Scorpion"],["Mouche","Moustique"],["Coccinelle","Scarabée"],
  ["Souris","Rat"],["Écureuil","Hamster"],["Lapin","Lièvre"],["Hérisson","Taupe"],["Cerf","Biche"],["Castor","Loutre"],["Phoque","Morse"],["Méduse","Pieuvre"],["Crabe","Homard"],["Crevette","Langouste"],
  ["Chat","Lynx"],["Chien","Loup"],["Jaguar","Panthère"],["Guépard","Léopard"],["Hyène","Chacal"],["Chameau","Dromadaire"],["Lama","Alpaga"],["Flamant","Cigogne"],["Paon","Faisan"],["Perroquet","Toucan"],

  // Maison
  ["Lit","Canapé"],["Table","Bureau"],["Chaise","Tabouret"],["Armoire","Commode"],["Étagère","Bibliothèque"],["Lampe","Lustre"],["Rideau","Store"],["Tapis","Moquette"],["Coussin","Oreiller"],["Couverture","Drap"],
  ["Porte","Fenêtre"],["Mur","Plafond"],["Cuisine","Salon"],["Chambre","Bureau"],["Garage","Cave"],["Grenier","Cave"],["Jardin","Cour"],["Toit","Cheminée"],["Volet","Persienne"],["Clé","Serrure"],
  ["Miroir","Vitre"],["Horloge","Pendule"],["Radiateur","Poêle"],["Ventilateur","Clim"],["Aspirateur","Balai"],["Serpillière","Éponge"],["Poubelle","Seau"],["Robinet","Douche"],["Baignoire","Jacuzzi"],["Toilettes","Lavabo"],
  ["Frigo","Glacière"],["Four","Barbecue"],["Plaque","Gazinière"],["Grille-pain","Gaufrier"],["Bouilloire","Théière"],["Cafetière","Moka"],["Lave-linge","Séchoir"],["Fer","Défroisseur"],["Sèche-cheveux","Lisseur"],["Rasoir","Tondeuse"],

  // Ustensiles
  ["Fourchette","Cuillère"],["Couteau","Ciseaux"],["Assiette","Bol"],["Verre","Tasse"],["Casserole","Poêle"],["Saladier","Plat"],["Louche","Spatule"],["Fouet","Batteur"],["Râpe","Éplucheur"],["Planche","Plateau"],
  ["Bouteille","Carafe"],["Thermos","Gourde"],["Paille","Cuillère"],["Serviette","Nappe"],["Tire-bouchon","Décapsuleur"],["Passoire","Tamis"],["Rouleau","Moule"],["Mixeur","Blender"],["Balance","Verre doseur"],["Couvercle","Bouchon"],

  // Vêtements
  ["T-shirt","Polo"],["Chemise","Blouse"],["Pull","Gilet"],["Manteau","Veste"],["Pantalon","Jean"],["Short","Bermuda"],["Jupe","Robe"],["Costume","Smoking"],["Cravate","Nœud papillon"],["Ceinture","Bretelles"],
  ["Chaussures","Bottes"],["Sandales","Tongs"],["Escarpins","Ballerines"],["Pantoufles","Chaussons"],["Gants","Moufles"],["Chapeau","Casquette"],["Écharpe","Châle"],["Maillot","Bikini"],["Sac","Pochette"],["Montre","Bague"],
  ["Collier","Bracelet"],["Boucles","Piercing"],["Lunettes","Monocle"],["Parapluie","Imperméable"],["Uniforme","Tenue"],["Kimono","Peignoir"],["Combinaison","Salopette"],["Tablier","Blouse"],["Cape","Poncho"],["Perruque","Postiche"],

  // Métiers
  ["Médecin","Infirmier"],["Dentiste","Orthodontiste"],["Pompier","Policier"],["Gendarme","Militaire"],["Prof","Directeur"],["Avocat","Juge"],["Boulanger","Pâtissier"],["Boucher","Charcutier"],["Cuisinier","Serveur"],["Coiffeur","Barbier"],
  ["Plombier","Électricien"],["Maçon","Menuisier"],["Peintre","Sculpteur"],["Pilote","Hôtesse"],["Chauffeur","Conducteur"],["Fermier","Jardinier"],["Vétérinaire","Pharmacien"],["Architecte","Ingénieur"],["Journaliste","Présentateur"],
  ["Acteur","Comédien"],["Chanteur","Musicien"],["Danseur","Acrobate"],["Magicien","Clown"],["Photographe","Caméraman"],["Banquier","Comptable"],["Vendeur","Caissier"],["Secrétaire","Assistant"],["Mécanicien","Garagiste"],["Pêcheur","Marin"],
  ["Astronaute","Cosmonaute"],["Détective","Espion"],["Gardien","Vigile"],["Moine","Prêtre"],["Roi","Président"],["Prince","Duc"],["Chevalier","Soldat"],["Écrivain","Poète"],["Styliste","Couturier"],["Nounou","Baby-sitter"],

  // Lieux
  ["École","Collège"],["Lycée","Fac"],["Hôpital","Clinique"],["Mairie","Préfecture"],["Église","Cathédrale"],["Musée","Galerie"],["Bibliothèque","Librairie"],["Boulangerie","Pâtisserie"],["Pharmacie","Parapharmacie"],["Banque","Poste"],
  ["Supermarché","Épicerie"],["Marché","Halle"],["Restaurant","Cantine"],["Bar","Café"],["Hôtel","Motel"],["Camping","Gîte"],["Zoo","Aquarium"],["Cirque","Théâtre"],["Stade","Gymnase"],["Piscine","Patinoire"],
  ["Parc","Square"],["Forêt","Bois"],["Plage","Crique"],["Port","Quai"],["Gare","Station"],["Aéroport","Héliport"],["Prison","Commissariat"],["Château","Palais"],["Ferme","Grange"],["Usine","Atelier"],
  ["Village","Ville"],["Rue","Avenue"],["Pont","Tunnel"],["Rond-point","Carrefour"],["Autoroute","Nationale"],["Phare","Tour"],["Moulin","Éolienne"],["Grotte","Mine"],["Désert","Savane"],["Jungle","Forêt"],

  // Nature et météo
  ["Soleil","Lune"],["Nuage","Brouillard"],["Pluie","Averse"],["Neige","Grêle"],["Orage","Tonnerre"],["Éclair","Foudre"],["Vent","Tornade"],["Arc-en-ciel","Aurore"],["Volcan","Geyser"],
  ["Montagne","Colline"],["Rivière","Fleuve"],["Lac","Étang"],["Mer","Océan"],["Île","Atoll"],["Cascade","Fontaine"],["Glacier","Iceberg"],["Sable","Gravier"],["Rocher","Caillou"],["Falaise","Dune"],
  ["Arbre","Buisson"],["Fleur","Plante"],["Rose","Tulipe"],["Marguerite","Pâquerette"],["Sapin","Pin"],["Chêne","Hêtre"],["Palmier","Cocotier"],["Cactus","Aloe vera"],["Herbe","Mousse"],["Feuille","Branche"],
  ["Printemps","Été"],["Automne","Hiver"],["Matin","Soir"],["Midi","Minuit"],["Jour","Nuit"],["Aube","Crépuscule"],["Chaleur","Froid"],["Séisme","Tsunami"],["Inondation","Crue"],["Éclipse","Pleine lune"],

  // Corps et santé
  ["Main","Pied"],["Bras","Jambe"],["Genou","Coude"],["Épaule","Hanche"],["Œil","Oreille"],["Nez","Bouche"],["Dent","Langue"],["Cheveux","Poils"],["Ongle","Doigt"],["Cœur","Poumon"],
  ["Rhume","Grippe"],["Fièvre","Toux"],["Plâtre","Attelle"],["Pansement","Bandage"],["Piqûre","Vaccin"],["Pilule","Sirop"],["Ambulance","Pompiers"],["Lunettes","Loupe"],["Béquille","Fauteuil"],["Sieste","Nuit"],

  // Sports
  ["Football","Rugby"],["Tennis","Badminton"],["Basket","Handball"],["Volley","Beach-volley"],["Natation","Water-polo"],["Boxe","Catch"],["Escrime","Kendo"],["Équitation","Polo"],["Cyclisme","VTT"],
  ["Ski","Luge"],["Patin","Hockey"],["Surf","Kitesurf"],["Voile","Planche"],["Golf","Croquet"],["Pétanque","Bowling"],["Danse","Gym"],["Course","Sprint"],["Saut","Lancer"],["Plongée","Snorkeling"],
  ["Marathon","Triathlon"],["Arbitre","Entraîneur"],["Ballon","Balle"],["Raquette","Batte"],["But","Panier"],["Médaille","Coupe"],["Podium","Finale"],["Penalty","Corner"],["Carton","Sifflet"],["Maillot","Short"],

  // Musique et arts
  ["Guitare","Violon"],["Piano","Orgue"],["Batterie","Tambour"],["Trompette","Saxophone"],["Flûte","Clarinette"],["Harpe","Lyre"],["Accordéon","Harmonica"],["Micro","Enceinte"],["Rock","Métal"],["Jazz","Blues"],
  ["Opéra","Ballet"],["Chorale","Orchestre"],["Peinture","Dessin"],["Sculpture","Poterie"],["Photo","Vidéo"],["BD","Manga"],["Roman","Poème"],["Conte","Fable"],["Cirque","Spectacle"],["Marionnette","Guignol"],

  // Transports
  ["Voiture","Camion"],["Moto","Mobylette"],["Vélo","Tricycle"],["Train","Métro"],["Bus","Tramway"],["Avion","Planeur"],["Hélicoptère","Drone"],["Bateau","Voilier"],["Sous-marin","Paquebot"],["Fusée","Navette"],
  ["Taxi","Limousine"],["Ambulance","Corbillard"],["Tracteur","Moissonneuse"],["Kayak","Canoë"],["Pédalo","Barque"],["Montgolfière","Dirigeable"],["Parachute","Parapente"],["Téléphérique","Télésiège"],["Calèche","Charrette"],["Jet-ski","Zodiac"],

  // École et bureau
  ["Stylo","Crayon"],["Gomme","Correcteur"],["Règle","Équerre"],["Cahier","Classeur"],["Livre","Dictionnaire"],["Tableau","Craie"],["Agrafeuse","Trombone"],["Colle","Scotch"],["Feutre","Surligneur"],["Compas","Rapporteur"],
  ["Maths","Physique"],["Histoire","Géo"],["Français","Anglais"],["Sport","Récré"],["Cantine","Self"],["Devoirs","Leçons"],["Bulletin","Carnet"],["Diplôme","Certificat"],["Examen","Concours"],

  // Jouets et enfance
  ["Poupée","Peluche"],["Doudou","Tétine"],["Lego","Playmobil"],["Toupie","Yoyo"],["Ballon","Bulle"],["Cerf-volant","Frisbee"],["Trottinette","Draisienne"],["Toboggan","Balançoire"],["Billes","Osselets"],["Dînette","Marchande"],
  ["Cache-cache","Chat perché"],["Marelle","Élastique"],["Slime","Argile"],["Coloriage","Dessin"],["Gommettes","Stickers"],["Coquillage","Galet"],["Maquette","Circuit"],["Déguisement","Masque"],["Pelle","Seau"],["Biberon","Tétine"],

  // Fêtes
  ["Noël","Pâques"],["Mariage","Fiançailles"],["Baptême","Communion"],["Halloween","Toussaint"],["Réveillon","Nouvel An"],["Carnaval","Mardi gras"],["Galette","Brioche"],["Sapin","Guirlande"],["Cadeau","Surprise"],["Bougie","Gâteau"],
  ["Père Noël","Lutin"],["Œuf","Poussin"],["Confettis","Serpentins"],["Ballons","Guirlandes"],["Brasero","Barbecue"],["Bal","Boum"],["Kermesse","Brocante"],["Défilé","Parade"],["Feux","Lampions"],["Cotillons","Chapeaux"],

  // Objets du quotidien
  ["Téléphone","Talkie"],["Ordinateur","Tablette"],["Télévision","Radio"],["Polaroid","Caméra"],["Réveil","Montre"],["Lampe","Torche"],["Bougie","Briquet"],["Allumette","Briquet"],["Câble","Rallonge"],
  ["Portefeuille","Porte-monnaie"],["Clé","Badge"],["Carte","Billet"],["Pièce","Monnaie"],["Enveloppe","Timbre"],["Journal","Magazine"],["Agenda","Calendrier"],["Carnet","Bloc-notes"],["Stylo","Feutre"],
  ["Brosse","Peigne"],["Dentifrice","Fil dentaire"],["Savon","Gel douche"],["Shampoing","Mousse"],["Parfum","Cologne"],["Crème","Lotion"],["Serviette","Peignoir"],["Mouchoir","Lingette"],["Coton","Coton-tige"],["Pince","Barrette"],

  // Bricolage et jardin
  ["Marteau","Maillet"],["Tournevis","Clé"],["Vis","Clou"],["Scie","Hache"],["Perceuse","Visseuse"],["Pince","Tenaille"],["Échelle","Escabeau"],["Pinceau","Rouleau"],["Pelle","Pioche"],["Râteau","Balai"],
  ["Arrosoir","Tuyau"],["Tondeuse","Sécateur"],["Brouette","Chariot"],["Graines","Bulbes"],["Pot","Jardinière"],["Serre","Véranda"],["Haie","Clôture"],["Cabane","Abri"],["Gnome","Statue"],["Ruche","Nichoir"],

  // Personnages et créatures
  ["Fée","Sorcière"],["Princesse","Reine"],["Dragon","Licorne"],["Ogre","Géant"],["Lutin","Elfe"],["Sirène","Triton"],["Vampire","Loup-garou"],["Momie","Zombie"],["Génie","Fée"],
  ["Pirate","Corsaire"],["Cowboy","Indien"],["Chevalier","Mousquetaire"],["Super-héros","Justicier"],["Clown","Mime"],["Magicien","Illusionniste"],["Fantôme","Esprit"],["Ange","Démon"],["Yéti","Bigfoot"],

  // Pays et villes
  ["Paris","Londres"],["Rome","Venise"],["Madrid","Barcelone"],["Berlin","Vienne"],["New York","Los Angeles"],["Tokyo","Pékin"],["Marseille","Nice"],["Lyon","Bordeaux"],["Lille","Bruxelles"],["Genève","Zurich"],
  ["France","Belgique"],["Espagne","Portugal"],["Italie","Grèce"],["Japon","Chine"],["Brésil","Argentine"],["Canada","États-Unis"],["Maroc","Tunisie"],["Égypte","Turquie"],["Inde","Thaïlande"],["Australie","Hawaï"],
  ["Tour Eiffel","Big Ben"],["Louvre","Orsay"],["Pyramide","Sphinx"],["Colisée","Panthéon"],["Big Ben","Tower Bridge"],["Hollywood","Broadway"],["Mont Blanc","Everest"],["Seine","Loire"],["Disneyland","Parc Astérix"],["Versailles","Chambord"],

  // Sentiments et notions
  ["Amour","Amitié"],["Joie","Bonheur"],["Peur","Angoisse"],["Colère","Rage"],["Tristesse","Chagrin"],["Surprise","Étonnement"],["Honte","Gêne"],["Jalousie","Envie"],["Fierté","Orgueil"],["Ennui","Fatigue"],
  ["Rêve","Cauchemar"],["Secret","Mensonge"],["Chance","Hasard"],["Courage","Audace"],["Paix","Calme"],["Guerre","Bataille"],["Liberté","Égalité"],["Vérité","Mensonge"],["Silence","Bruit"],["Temps","Heure"],

  // Couleurs et formes
  ["Rouge","Rose"],["Bleu","Violet"],["Vert","Turquoise"],["Jaune","Orange"],["Noir","Gris"],["Blanc","Beige"],["Or","Argent"],["Cercle","Ovale"],["Carré","Rectangle"],["Triangle","Pyramide"],

  // Actions
  ["Courir","Marcher"],["Sauter","Grimper"],["Nager","Plonger"],["Danser","Chanter"],["Rire","Sourire"],["Pleurer","Crier"],["Dormir","Rêver"],["Manger","Boire"],["Lire","Écrire"],["Dessiner","Peindre"],
  ["Cuisiner","Pâtisser"],["Conduire","Piloter"],["Voler","Planer"],["Jouer","Gagner"],["Chercher","Trouver"],["Ouvrir","Fermer"],["Acheter","Vendre"],["Parler","Chuchoter"],["Embrasser","Câliner"],["Applaudir","Siffler"],

  // Argent et commerce
  ["Euro","Dollar"],["Billet","Pièce"],["Salaire","Prime"],["Loyer","Facture"],["Impôt","Taxe"],["Épargne","Livret"],["Prix","Tarif"],["Riche","Millionnaire"],["Loto","Grattage"],

  // Bonbons et snacks
  ["Fraise Tagada","Dragibus"],["Carambar","Malabar"],["Chamallow","Guimauve"],["Réglisse","Rouleau"],["Pop-corn","Nougat"],["Chips","Cacahuètes"],["Kinder","Twix"],["Mars","Snickers"],["M&M's","Smarties"],["Oreo","Prince"],

  // Famille
  ["Père","Mère"],["Frère","Sœur"],["Oncle","Tante"],["Cousin","Neveu"],["Grand-père","Grand-mère"],["Mari","Femme"],["Fils","Fille"],["Parrain","Marraine"],["Jumeaux","Triplés"],["Voisin","Concierge"],

  // Marques
  ["Nike","Adidas"],["Apple","Samsung"],["McDonald's","Burger King"],["KFC","Quick"],["Starbucks","Columbo"],["Ikea","Conforama"],["Renault","Peugeot"],["Ferrari","Lamborghini"],["Disney","Pixar"],
  ["Coca-Cola","Fanta"],["Haribo","Lutti"],["Nutella","Ovomaltine"],["Gucci","Chanel"],["Zara","H&M"],["Decathlon","Intersport"],["Carrefour","Leclerc"],["Lidl","Aldi"],["Michelin","Goodyear"],["Rolex","Swatch"],

  // Divers
  ["Couronne","Diadème"],["Trésor","Coffre"],["Carte","Boussole"],["Loupe","Microscope"],["Aimant","Boussole"],["Ballon","Montgolfière"],["Tampon","Cachet"],["Médaille","Trophée"],["Coupe","Trophée"],
  ["Sirène","Klaxon"],["Cloche","Gong"],["Sifflet","Trompette"],["Flèche","Lance"],["Épée","Sabre"],["Bouclier","Armure"],["Canon","Fusil"],["Bombe","Grenade"],["Laser","Lampe"],["Cible","Fléchettes"],
  ["Prison","Cage"],["Menottes","Chaînes"],["Corde","Ficelle"],["Nœud","Lacet"],["Fil","Aiguille"],["Bouton","Fermeture"],["Zip","Velcro"],["Scotch","Ruban"],["Ruban","Nœud"],["Papier","Carton"]
];
