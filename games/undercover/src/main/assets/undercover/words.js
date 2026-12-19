/* Paires supplémentaires, regroupées par thème. Format : [mot A, mot B] */
const EXTRA_WORDS = [
  // Cuisine française
  ["Raclette","Fondue"],["Tartiflette","Gratin dauphinois"],["Quiche","Flan"],["Cassoulet","Choucroute"],["Bœuf bourguignon","Pot-au-feu"],
  ["Ratatouille","Piperade"],["Bouillabaisse","Paella"],["Croque-monsieur","Panini"],["Galette des rois","Brioche"],["Macaron","Meringue"],
  ["Éclair","Religieuse"],["Mille-feuille","Paris-Brest"],["Madeleine","Financier"],["Canelé","Kouign-amann"],["Baguette","Pain de mie"],
  ["Camembert","Brie"],["Roquefort","Comté"],["Rillettes","Pâté"],["Saucisson","Jambon"],["Escargot","Cuisses de grenouille"],
  ["Foie gras","Saumon fumé"],["Huître","Moule"],["Crème brûlée","Mousse au chocolat"],["Tarte Tatin","Crumble"],["Profiteroles","Chouquettes"],
  ["Bûche de Noël","Charlotte"],["Vinaigrette","Sauce béarnaise"],["Hachis parmentier","Moussaka"],["Blanquette","Coq au vin"],["Aligot","Truffade"],

  // Cuisine du monde
  ["Tacos","Burrito"],["Nems","Rouleaux de printemps"],["Couscous","Tajine"],["Paella","Risotto"],["Lasagnes","Cannellonis"],
  ["Pad thaï","Nouilles sautées"],["Dim sum","Gyoza"],["Falafel","Houmous"],["Guacamole","Salsa"],["Fish and chips","Nuggets"],
  ["Hot-dog","Sandwich"],["Bagel","Donut"],["Muffin","Cupcake"],["Cheesecake","Tiramisu"],["Pancake","Blini"],
  ["Shawarma","Gyros"],["Poke bowl","Salade César"],["Curry","Chili con carne"],["Fajitas","Quesadilla"],["Ramen","Pho"],
  ["Bibimbap","Riz cantonais"],["Samoussa","Empanada"],["Pizza","Calzone"],["Spaghetti","Tagliatelles"],["Gnocchi","Ravioli"],
  ["Mochi","Marshmallow"],["Baklava","Loukoum"],["Burger végétarien","Wrap"],["Tapas","Antipasti"],["Goulash","Bortsch"],

  // Boissons
  ["Coca-Cola","Pepsi"],["Limonade","Diabolo"],["Jus d'orange","Smoothie"],["Mojito","Caïpirinha"],["Pastis","Anisette"],
  ["Whisky","Rhum"],["Vodka","Gin"],["Cidre","Poiré"],["Sangria","Punch"],["Chocolat chaud","Cappuccino"],
  ["Expresso","Latte"],["Thé glacé","Citronnade"],["Kombucha","Kéfir"],["Eau gazeuse","Eau plate"],["Red Bull","Monster"],
  ["Milkshake","Frappé"],["Spritz","Martini"],["Champagne","Crémant"],["Sirop de menthe","Sirop de grenadine"],["Bubble tea","Thé au lait"],
  ["Lait d'amande","Lait de soja"],["Tisane","Infusion de verveine"],["Saké","Soju"],["Tequila","Mezcal"],["Vin chaud","Grog"],

  // Fruits, légumes et graines
  ["Pastèque","Melon"],["Cerise","Prune"],["Abricot","Pêche"],["Kiwi","Fruit de la passion"],["Ananas","Noix de coco"],
  ["Myrtille","Groseille"],["Raisin","Olive"],["Clémentine","Mandarine"],["Pamplemousse","Citron vert"],["Figue","Datte"],
  ["Grenade","Litchi"],["Avocat","Artichaut"],["Courgette","Concombre"],["Aubergine","Courge"],["Brocoli","Chou-fleur"],
  ["Épinard","Salade"],["Poireau","Céleri"],["Pomme de terre","Patate douce"],["Champignon","Truffe"],["Petit pois","Haricot vert"],
  ["Maïs","Blé"],["Potiron","Butternut"],["Asperge","Endive"],["Betterave","Navet"],["Lentille","Pois chiche"],
  ["Cacahuète","Noisette"],["Amande","Noix"],["Châtaigne","Gland"],["Mûre","Cassis"],["Kaki","Papaye"],
  ["Rhubarbe","Fenouil"],["Persil","Coriandre"],["Basilic","Menthe"],["Gingembre","Curcuma"],["Cannelle","Vanille"],

  // Animaux
  ["Koala","Paresseux"],["Panda","Ours polaire"],["Girafe","Zèbre"],["Éléphant","Rhinocéros"],["Hippopotame","Crocodile"],
  ["Kangourou","Lièvre"],["Singe","Gorille"],["Chimpanzé","Orang-outan"],["Pingouin","Manchot"],["Hibou","Chouette"],
  ["Aigle","Faucon"],["Perroquet","Toucan"],["Flamant rose","Cigogne"],["Pigeon","Mouette"],["Corbeau","Pie"],
  ["Moustique","Mouche"],["Fourmi","Termite"],["Araignée","Scorpion"],["Coccinelle","Scarabée"],["Escargot","Limace"],
  ["Ver de terre","Chenille"],["Grenouille","Crapaud"],["Tortue","Tatou"],["Écureuil","Hamster"],["Lapin","Cochon d'Inde"],
  ["Souris","Rat"],["Hérisson","Porc-épic"],["Taupe","Blaireau"],["Chauve-souris","Papillon de nuit"],["Baleine","Orque"],
  ["Pieuvre","Calmar"],["Méduse","Étoile de mer"],["Crabe","Homard"],["Crevette","Langoustine"],["Phoque","Otarie"],
  ["Loutre","Castor"],["Cerf","Élan"],["Mouton","Chèvre"],["Vache","Taureau"],["Cochon","Sanglier"],
  ["Dinde","Oie"],["Paon","Faisan"],["Chameau","Dromadaire"],["Lama","Alpaga"],["Guépard","Léopard"],
  ["Hyène","Chacal"],["Poisson rouge","Carpe koï"],["Lynx","Puma"],["T-rex","Vélociraptor"],["Mammouth","Tigre à dents de sabre"],
  ["Hippocampe","Poisson-clown"],["Raie","Espadon"],["Moineau","Mésange"],["Colibri","Martin-pêcheur"],["Autruche","Émeu"],
  ["Vautour","Condor"],["Caméléon","Iguane"],["Cobra","Python"],["Fourmilier","Tamanoir"],["Suricate","Mangouste"],

  // Maison
  ["Tabouret","Chaise"],["Fauteuil","Pouf"],["Armoire","Commode"],["Étagère","Bibliothèque"],["Bureau","Table basse"],
  ["Rideau","Store"],["Tapis","Paillasson"],["Radiateur","Cheminée"],["Ventilateur","Climatiseur"],["Lustre","Lampadaire"],
  ["Interrupteur","Prise électrique"],["Ampoule","Néon"],["Robinet","Pommeau de douche"],["Lavabo","Évier"],["Toilettes","Bidet"],
  ["Serviette","Peignoir"],["Savon","Gel hydroalcoolique"],["Dentifrice","Bain de bouche"],["Coton-tige","Cure-dent"],["Poubelle","Composteur"],
  ["Serpillière","Éponge"],["Fer à repasser","Défroisseur"],["Cintre","Portemanteau"],["Tiroir","Placard"],["Cave","Grenier"],
  ["Garage","Abri de jardin"],["Balcon","Terrasse"],["Jardin","Potager"],["Piscine","Jacuzzi"],["Sonnette","Interphone"],
  ["Boîte aux lettres","Colis"],["Clé","Badge"],["Cadenas","Serrure"],["Volet","Persienne"],["Parquet","Carrelage"],
  ["Papier peint","Peinture"],["Tableau","Poster"],["Pendule","Sablier"],["Thermomètre","Baromètre"],["Extincteur","Détecteur de fumée"],
  ["Coussin","Plaid"],["Matelas","Sommier"],["Lit superposé","Mezzanine"],["Berceau","Couffin"],["Hamac","Transat"],

  // Ustensiles de cuisine
  ["Casserole","Poêle"],["Cocotte-minute","Mijoteuse"],["Passoire","Tamis"],["Fouet","Spatule"],["Louche","Écumoire"],
  ["Rouleau à pâtisserie","Emporte-pièce"],["Planche à découper","Mandoline"],["Râpe","Économe"],["Blender","Robot pâtissier"],["Mixeur plongeant","Batteur"],
  ["Cafetière","Théière"],["Nespresso","Senseo"],["Tire-bouchon","Décapsuleur"],["Ouvre-boîte","Casse-noix"],["Saladier","Bol"],
  ["Assiette","Plateau"],["Nappe","Set de table"],["Serviette en papier","Essuie-tout"],["Papier aluminium","Film plastique"],["Tupperware","Bocal"],
  ["Gaufrier","Appareil à croque"],["Friteuse","Air fryer"],["Barbecue","Plancha"],["Baguettes chinoises","Pique à brochette"],["Mug","Gobelet"],
  ["Carafe","Pichet"],["Minuteur","Chronomètre"],["Balance de cuisine","Verre doseur"],["Moule à gâteau","Plaque de four"],["Hotte","Plaque à induction"],

  // Vêtements et accessoires
  ["Pull","Sweat"],["T-shirt","Débardeur"],["Chemise","Polo"],["Veste","Blazer"],["Manteau","Doudoune"],
  ["Parka","K-way"],["Robe","Jupe"],["Short","Bermuda"],["Legging","Collant"],["Pyjama","Robe de chambre"],
  ["Caleçon","Slip"],["Soutien-gorge","Brassière"],["Maillot de bain","Combinaison de plongée"],["Bottes","Bottines"],["Escarpins","Sandales"],
  ["Chaussons","Crocs"],["Mocassins","Derbies"],["Ceinture","Bretelles"],["Nœud papillon","Cravate"],["Chapeau","Béret"],
  ["Bob","Bandana"],["Cagoule","Masque de ski"],["Gants","Moufles"],["Lunettes de soleil","Masque de plongée"],["Boucles d'oreilles","Broche"],
  ["Montre connectée","Podomètre"],["Portefeuille","Porte-monnaie"],["Sac à main","Pochette"],["Banane","Sacoche"],["Cartable","Trousse"],
  ["Malle","Coffre"],["Éventail","Ombrelle"],["Perruque","Extensions"],["Uniforme","Costume"],["Tablier","Blouse"],
  ["Kimono","Toge"],["Kilt","Paréo"],["Tutu","Jupon"],["Cape","Poncho"],["Salopette","Combinaison"],
  ["Chouchou","Barrette"],["Bijou","Médaille"],["Couronne","Diadème"],["Talons","Compensées"],["Bonnet de bain","Lunettes de piscine"],

  // Métiers
  ["Boucher","Charcutier"],["Poissonnier","Fromager"],["Pharmacien","Herboriste"],["Vétérinaire","Dresseur"],["Kiné","Ostéopathe"],
  ["Psychologue","Coach"],["Architecte","Ingénieur"],["Maçon","Charpentier"],["Menuisier","Ébéniste"],["Peintre en bâtiment","Carreleur"],
  ["Mécanicien","Carrossier"],["Garagiste","Dépanneur"],["Chauffeur de bus","Conducteur de train"],["Contrôleur","Agent de sécurité"],["Douanier","Gendarme"],
  ["Militaire","Mercenaire"],["Détective","Espion"],["Journaliste","Photographe"],["Présentateur","Animateur radio"],["Youtubeur","Streamer"],
  ["Influenceur","Mannequin"],["Acteur","Doubleur"],["Réalisateur","Producteur"],["Écrivain","Poète"],["Traducteur","Interprète"],
  ["Bibliothécaire","Libraire"],["Comptable","Banquier"],["Notaire","Huissier"],["Secrétaire","Assistant"],["Hôtesse de l'air","Contrôleur aérien"],
  ["Maître-nageur","Moniteur de ski"],["Caissier","Vendeur"],["Barman","Sommelier"],["Pâtissier","Chocolatier"],["Fleuriste","Paysagiste"],
  ["Apiculteur","Viticulteur"],["Pêcheur","Chasseur"],["Bûcheron","Garde forestier"],["Astronome","Astrologue"],["Archéologue","Paléontologue"],
  ["Chirurgien","Anesthésiste"],["Sage-femme","Pédiatre"],["Arbitre","Entraîneur"],["DJ","Ingénieur du son"],["Tatoueur","Graffeur"],
  ["Facteur de piano","Luthier"],["Prof de yoga","Prof de sport"],["Nounou","Baby-sitter"],["Femme de ménage","Concierge"],["Éboueur","Balayeur"],

  // Sports
  ["Basket","Handball"],["Volley","Beach-volley"],["Golf","Mini-golf"],["Billard","Bowling"],["Pétanque","Curling"],
  ["Escrime","Kendo"],["Karaté","Taekwondo"],["Lutte","Sumo"],["MMA","Catch"],["Équitation","Rodéo"],
  ["Surf","Bodyboard"],["Kitesurf","Planche à voile"],["Canoë","Kayak"],["Aviron","Paddle"],["Escalade","Accrobranche"],
  ["Parachute","Parapente"],["Saut à l'élastique","Saut en parachute"],["Patinage","Roller"],["Skateboard","Longboard"],["BMX","VTT"],
  ["Formule 1","Rallye"],["Motocross","Quad"],["Hockey sur glace","Hockey sur gazon"],["Baseball","Cricket"],["Football américain","Rugby"],
  ["Ping-pong","Padel"],["Squash","Pelote basque"],["Gymnastique","Trampoline"],["Danse classique","Danse contemporaine"],["Zumba","Aérobic"],
  ["Musculation","CrossFit"],["Pilates","Stretching"],["Course à pied","Marche nordique"],["Triathlon","Décathlon"],["Javelot","Lancer de poids"],
  ["Saut en hauteur","Saut à la perche"],["Haltérophilie","Bras de fer"],["Biathlon","Ski de fond"],["Luge","Bobsleigh"],["Water-polo","Natation synchronisée"],
  ["Fléchettes","Tir à l'arc"],["Paintball","Laser game"],["Jeux olympiques","Coupe du monde"],["Ballon d'or","Médaille d'or"],["Tour de France","Paris-Roubaix"],
  ["Penalty","Coup franc"],["Carton jaune","Carton rouge"],["Gardien de but","Défenseur"],["Supporter","Ultra"],["Vestiaire","Banc de touche"],

  // Musique
  ["Saxophone","Trompette"],["Flûte","Clarinette"],["Harpe","Lyre"],["Contrebasse","Violoncelle"],["Ukulélé","Banjo"],
  ["Harmonica","Kazoo"],["Synthétiseur","Orgue"],["Xylophone","Triangle"],["Cornemuse","Biniou"],["Maracas","Castagnettes"],
  ["Micro","Enceinte"],["Casque audio","Écouteurs"],["Vinyle","CD"],["Cassette","MP3"],["Spotify","Deezer"],
  ["Opéra","Comédie musicale"],["Chorale","Orchestre"],["Fanfare","Batucada"],["Karaoké","Blind test"],["Jazz","Blues"],
  ["Reggae","Ska"],["Électro","Techno"],["Métal","Punk"],["Rap","Slam"],["Pop","Variété française"],
  ["Funk","Disco"],["Classique","Baroque"],["Chef d'orchestre","Soliste"],["Clip","Live"],["Tube","Hymne"],
  ["Berceuse","Comptine"],["Platine","Table de mixage"],["Partition","Solfège"],["Refrain","Couplet"],["Rappeur","Beatmaker"],

  // Cinéma, séries, télé
  ["Star Wars","Star Trek"],["Marvel","DC Comics"],["Iron Man","Captain America"],["Superman","Thor"],["Wonder Woman","Catwoman"],
  ["Dark Vador","Voldemort"],["Gandalf","Dumbledore"],["Shrek","Hulk"],["Le Roi Lion","Le Livre de la jungle"],["La Reine des neiges","Raiponce"],
  ["Cendrillon","Blanche-Neige"],["Aladdin","Mulan"],["Toy Story","Monstres et Cie"],["Les Minions","Les Schtroumpfs"],["Pikachu","Rondoudou"],
  ["Pokémon","Digimon"],["Naruto","One Piece"],["Dragon Ball","Saint Seiya"],["Astérix","Obélix"],["Tintin","Spirou"],
  ["Lucky Luke","Gaston Lagaffe"],["Bob l'éponge","Patrick l'étoile de mer"],["Les Simpson","Les Griffin"],["Scooby-Doo","Snoopy"],["Mickey","Donald"],
  ["Tom","Jerry"],["Titeuf","Le Petit Nicolas"],["Garfield","Le Chat potté"],["Game of Thrones","Vikings"],["Stranger Things","Mercredi"],
  ["La Casa de Papel","Lupin"],["Friends","How I Met Your Mother"],["Squid Game","Hunger Games"],["Titanic","Avatar"],["Le Parrain","Scarface"],
  ["James Bond","Mission impossible"],["Indiana Jones","Pirates des Caraïbes"],["Jurassic Park","King Kong"],["Les Visiteurs","Bienvenue chez les Ch'tis"],["Intouchables","Le Dîner de cons"],
  ["Koh-Lanta","Fort Boyard"],["Questions pour un champion","Qui veut gagner des millions"],["The Voice","Star Academy"],["Top Chef","Cauchemar en cuisine"],["Le Bachelor","L'amour est dans le pré"],
  ["Oscar","César"],["Cannes","Hollywood"],["Disney","Pixar"],["Disney+","Canal+"],["Sitcom","Téléfilm"],
  ["Dessin animé","Manga"],["Bande dessinée","Roman graphique"],["Film d'horreur","Thriller"],["Comédie","Drame"],["Western","Film de cape et d'épée"],
  ["Documentaire","Reportage"],["Bande-annonce","Générique"],["Zorro","Robin des bois"],["Peter Pan","Pinocchio"],["Le Petit Prince","Le Petit Chaperon rouge"],
  ["Barbie","Polly Pocket"],["Ken","Action Man"],["Spider-Man","Deadpool"],["Les Avengers","Les X-Men"],["Matrix","Inception"],
  ["Retour vers le futur","Terminator"],["E.T.","Gremlins"],["Rocky","Karaté Kid"],["Le Seigneur des anneaux","Le Hobbit"],["Twilight","Vampire Diaries"],
  ["Breaking Bad","Narcos"],["The Office","Kaamelott"],["Plus belle la vie","Demain nous appartient"],["Les Totally Spies","Winx"],["Caillou","Peppa Pig"],

  // Jeux vidéo et jeux de société
  ["PlayStation","Xbox"],["Nintendo Switch","Game Boy"],["Zelda","Final Fantasy"],["Pac-Man","Space Invaders"],["Tetris","Candy Crush"],
  ["Call of Duty","Battlefield"],["GTA","Red Dead Redemption"],["FIFA","Rocket League"],["Mario Kart","Crash Bandicoot"],["Among Us","Loup-garou"],
  ["Roblox","Minecraft"],["League of Legends","Valorant"],["Clash Royale","Brawl Stars"],["Animal Crossing","Les Sims"],["Pokémon Go","Géocaching"],
  ["Manette","Joystick"],["Console","PC gamer"],["Twitch","Kick"],["Scrabble","Boggle"],["Trivial Pursuit","Time's Up"],
  ["Cluedo","Escape game"],["Jungle Speed","Dobble"],["Mille Bornes","Skyjo"],["Belote","Tarot"],["Poker","Blackjack"],
  ["Roulette","Machine à sous"],["Loto","Bingo"],["Dés","Dominos"],["Jenga","Mikado"],["Twister","Chaises musicales"],
  ["Cache-cache","Chat perché"],["Marelle","Corde à sauter"],["Billes","Osselets"],["Yoyo","Toupie"],["Cerf-volant","Frisbee"],
  ["Rubik's Cube","Casse-tête"],["Mots croisés","Sudoku"],["Pierre-feuille-ciseaux","Pile ou face"],["Action ou vérité","Je n'ai jamais"],["Bataille navale","Puissance 4"],
  ["Pictionary","Mime"],["Qui est-ce ?","Devine tête"],["Monopoly","Les Colons de Catane"],["Kirby","Yoshi"],["Sonic","Crash"],

  // Transports
  ["Bus","Tramway"],["Car","Minibus"],["Camion","Camionnette"],["Tracteur","Moissonneuse"],["Ambulance","Camion de pompiers"],
  ["Voiture de police","Fourgon"],["Limousine","Décapotable"],["Jeep","Buggy"],["Camping-car","Caravane"],["Scooter","Mobylette"],
  ["Monocycle","Gyroroue"],["Rollers","Patins à glace"],["Téléphérique","Télésiège"],["Funiculaire","Monorail"],["TGV","Eurostar"],
  ["Paquebot","Ferry"],["Voilier","Catamaran"],["Yacht","Jet-ski"],["Pirogue","Radeau"],["Péniche","Bateau-mouche"],
  ["Montgolfière","Dirigeable"],["Planeur","ULM"],["Jet privé","Avion de chasse"],["Drone","Avion télécommandé"],["Navette spatiale","Station spatiale"],
  ["Calèche","Carrosse"],["Charrette","Brouette"],["Pousse-pousse","Tuk-tuk"],["Traîneau","Motoneige"],["Autoroute","Nationale"],
  ["Péage","Parking"],["Rond-point","Carrefour"],["Feu rouge","Stop"],["Station-service","Borne de recharge"],["Permis de conduire","Code de la route"],
  ["GPS","Carte routière"],["Ceinture de sécurité","Airbag"],["Volant","Guidon"],["Pneu","Jante"],["Essuie-glace","Rétroviseur"],

  // Lieux
  ["Mairie","Préfecture"],["École","Collège"],["Lycée","Université"],["Crèche","Maternelle"],["Musée","Galerie d'art"],
  ["Bibliothèque","Médiathèque"],["Stade","Gymnase"],["Patinoire","Bowling"],["Salle de sport","Dojo"],["Parc","Square"],
  ["Forêt","Jungle"],["Prairie","Champ"],["Plage","Crique"],["Falaise","Dune"],["Grotte","Mine"],
  ["Cascade","Rivière"],["Marais","Étang"],["Île","Presqu'île"],["Phare","Port"],["Aéroport","Gare"],
  ["Station de ski","Station balnéaire"],["Fête foraine","Parc d'attractions"],["Disneyland","Parc Astérix"],["Safari","Réserve naturelle"],["Cimetière","Crypte"],
  ["Restaurant","Fast-food"],["Brasserie","Bistrot"],["Pizzeria","Crêperie"],["Pub","Bar à vin"],["Laverie","Pressing"],
  ["Pharmacie","Parapharmacie"],["Bureau de tabac","Kiosque"],["Station de métro","Arrêt de bus"],["Hôtel","Auberge de jeunesse"],["Gîte","Chambre d'hôtes"],
  ["Ferme","Ranch"],["Moulin","Éolienne"],["Usine","Entrepôt"],["Chantier","Carrière"],["Commissariat","Tribunal"],
  ["Ambassade","Consulat"],["Château fort","Forteresse"],["Pyramide","Temple"],["Igloo","Tipi"],["Cabane","Tente"],
  ["Bunker","Abri antiatomique"],["Laboratoire","Atelier"],["Centre commercial","Galerie marchande"],["Salle de concert","Zénith"],["Planétarium","Observatoire"],

  // Villes, pays, monuments
  ["Marseille","Lyon"],["Bordeaux","Toulouse"],["Nice","Cannes"],["Lille","Strasbourg"],["Nantes","Rennes"],
  ["Montpellier","Perpignan"],["Bretagne","Normandie"],["Corse","Sardaigne"],["Alpes","Pyrénées"],["Provence","Côte d'Azur"],
  ["Belgique","Suisse"],["Espagne","Portugal"],["Italie","Grèce"],["Allemagne","Autriche"],["Angleterre","Irlande"],
  ["Écosse","Pays de Galles"],["Suède","Norvège"],["Danemark","Pays-Bas"],["Pologne","Hongrie"],["Japon","Corée du Sud"],
  ["Thaïlande","Vietnam"],["Maroc","Tunisie"],["Égypte","Turquie"],["Sénégal","Côte d'Ivoire"],["Brésil","Argentine"],
  ["Mexique","Colombie"],["Canada","Québec"],["Australie","Nouvelle-Zélande"],["New York","Los Angeles"],["Las Vegas","Miami"],
  ["Rome","Venise"],["Barcelone","Madrid"],["Berlin","Amsterdam"],["Tokyo","Séoul"],["Dubaï","Singapour"],
  ["Hawaï","Tahiti"],["Maldives","Seychelles"],["Martinique","Guadeloupe"],["La Réunion","Île Maurice"],["Antarctique","Groenland"],
  ["Everest","Mont Blanc"],["Nil","Amazone"],["Statue de la Liberté","Big Ben"],["Colisée","Acropole"],["Taj Mahal","Grande Muraille"],
  ["Mont-Saint-Michel","Château de Versailles"],["Louvre","Musée d'Orsay"],["Champs-Élysées","Montmartre"],["Tour de Pise","Sagrada Família"],["Machu Picchu","Angkor"],

  // Nature, météo, espace
  ["Arc-en-ciel","Aurore boréale"],["Brouillard","Brume"],["Pluie","Bruine"],["Verglas","Givre"],["Canicule","Sécheresse"],
  ["Tornade","Ouragan"],["Tsunami","Tremblement de terre"],["Avalanche","Glissement de terrain"],["Éclair","Tonnerre"],["Nuage","Fumée"],
  ["Vent","Brise"],["Coucher de soleil","Lever de soleil"],["Étoile","Planète"],["Comète","Météorite"],["Galaxie","Voie lactée"],
  ["Mars","Jupiter"],["Saturne","Neptune"],["Trou noir","Big Bang"],["Éclipse","Pleine lune"],["Constellation","Horoscope"],
  ["Printemps","Automne"],["Été","Hiver"],["Matin","Soir"],["Minuit","Midi"],["Marée","Vague"],
  ["Corail","Algue"],["Coquillage","Galet"],["Sable","Gravier"],["Rocher","Caillou"],["Diamant","Rubis"],
  ["Or","Argent"],["Cuivre","Bronze"],["Fer","Acier"],["Pétrole","Charbon"],["Bois","Bambou"],
  ["Feuille","Pétale"],["Racine","Tronc"],["Chêne","Bouleau"],["Cactus","Aloe vera"],["Tournesol","Marguerite"],
  ["Lavande","Romarin"],["Muguet","Jonquille"],["Orchidée","Bonsaï"],["Coquelicot","Bleuet"],["Trèfle","Pissenlit"],
  ["Mousse","Lichen"],["Saule pleureur","Peuplier"],["Pomme de pin","Châtaigne"],["Lierre","Vigne"],["Émeraude","Saphir"],

  // Corps et santé
  ["Coude","Genou"],["Épaule","Hanche"],["Cheville","Poignet"],["Doigt","Orteil"],["Ongle","Cheveu"],
  ["Sourcil","Cil"],["Nez","Oreille"],["Lèvre","Langue"],["Dent","Gencive"],["Cœur","Poumon"],
  ["Foie","Rein"],["Cerveau","Neurone"],["Crâne","Mâchoire"],["Muscle","Tendon"],["Sang","Sueur"],
  ["Larme","Salive"],["Rhume","Grippe"],["Toux","Éternuement"],["Fièvre","Frissons"],["Hoquet","Bâillement"],
  ["Migraine","Mal de dents"],["Bouton","Grain de beauté"],["Cicatrice","Bleu"],["Pansement","Plâtre"],["Béquilles","Fauteuil roulant"],
  ["Seringue","Stéthoscope"],["Vaccin","Antibiotique"],["Pastille","Comprimé"],["Loupe","Microscope"],["Radiographie","Échographie"],
  ["Massage","Sauna"],["Hammam","Spa"],["Sieste","Grasse matinée"],["Rêve","Cauchemar"],["Ronflement","Somnambulisme"],
  ["Régime","Jeûne"],["Vegan","Végétarien"],["Barbe","Moustache"],["Frange","Chignon"],["Tresse","Queue de cheval"],

  // Émotions et notions
  ["Colère","Jalousie"],["Peur","Stress"],["Timidité","Honte"],["Fierté","Orgueil"],["Ennui","Fatigue"],
  ["Amour","Amitié"],["Rire","Sourire"],["Pleurer","Bouder"],["Câlin","Bisou"],["Mensonge","Secret"],
  ["Promesse","Pari"],["Rumeur","Fake news"],["Chance","Destin"],["Magie","Miracle"],["Vengeance","Trahison"],
  ["Patience","Sagesse"],["Nostalgie","Mélancolie"],["Surprise","Cadeau"],["Victoire","Record"],["Défaite","Échec"],
  ["Justice","Loi"],["Paix","Trêve"],["Guerre","Bataille"],["Richesse","Luxe"],["Célébrité","Popularité"],
  ["Talent","Génie"],["Coup de foudre","Premier rendez-vous"],["Rupture","Divorce"],["Dispute","Malentendu"],["Fou rire","Blague"],

  // Fêtes et événements
  ["Saint-Valentin","Fête des mères"],["Pâques","Carnaval"],["Nouvel An","Réveillon"],["14 Juillet","Fête de la musique"],["Mardi gras","Chandeleur"],
  ["Poisson d'avril","Farce"],["Baptême","Communion"],["Fiançailles","Pacs"],["Enterrement de vie de garçon","Crémaillère"],["Baby shower","Gender reveal"],
  ["Soirée pyjama","Boum"],["Bal masqué","Soirée déguisée"],["Feu d'artifice","Pétard"],["Défilé","Parade"],["Brocante","Vide-grenier"],
  ["Kermesse","Fête de village"],["Salon","Foire"],["Conférence","Séminaire"],["Réunion","Entretien d'embauche"],["Examen","Contrôle"],
  ["Bac","Brevet"],["Remise des diplômes","Bal de promo"],["Rentrée scolaire","Grandes vacances"],["Week-end","Pont"],["Pot de départ","Afterwork"],
  ["Anniversaire surprise","Fête d'adieu"],["Lune de miel","Voyage de noces"],["Dîner aux chandelles","Pique-nique romantique"],["Apéro","Goûter"],["Repas de famille","Repas de Noël"],

  // École, bureau, technologie
  ["Cahier","Carnet"],["Classeur","Pochette"],["Gomme","Correcteur"],["Règle","Équerre"],["Compas","Rapporteur"],
  ["Taille-crayon","Agrafeuse"],["Scotch","Colle"],["Trombone","Punaise"],["Feutre","Surligneur"],["Craie","Tableau blanc"],
  ["Calculatrice","Boulier"],["Dictionnaire","Encyclopédie"],["Post-it","Étiquette"],["Imprimante","Scanner"],["Photocopieuse","Fax"],
  ["Enveloppe","Timbre"],["Lettre","Carte postale"],["Email","SMS"],["Clé USB","Disque dur"],["Wi-Fi","Bluetooth"],
  ["Mot de passe","Code PIN"],["Écran","Projecteur"],["Webcam","Caméra de surveillance"],["Chargeur","Batterie externe"],["Câble","Rallonge"],
  ["Télécommande","Bip de portail"],["Alexa","Siri"],["Google","Wikipédia"],["WhatsApp","Messenger"],["Snapchat","BeReal"],
  ["Facebook","Twitter"],["LinkedIn","CV"],["Emoji","Sticker"],["Hashtag","Arobase"],["Like","Partage"],
  ["Podcast","Livre audio"],["Appareil photo","Caméscope"],["Polaroid","Photomaton"],["Jumelles","Télescope"],["Boussole","Carte au trésor"],
  ["Lampe torche","Lanterne"],["Briquet","Allumette"],["Pile","Batterie"],["Mème","GIF"],["Spam","Publicité"],
  ["Bug","Plantage"],["Mise à jour","Redémarrage"],["Capture d'écran","Photo"],["Visio","Appel vidéo"],["Montre","Chronographe"],

  // Enfance et jouets
  ["Doudou","Peluche"],["Tétine","Biberon"],["Poussette","Landau"],["Toboggan","Balançoire"],["Bac à sable","Château de sable"],
  ["Pâte à modeler","Slime"],["Coloriage","Peinture à doigts"],["Château gonflable","Piscine à balles"],["Draisienne","Tricycle"],["Pistolet à eau","Bombe à eau"],
  ["Bulles de savon","Ballon de baudruche"],["Marionnette","Ventriloque"],["Petites voitures","Circuit de train"],["Playmobil","Lego"],["Maison de poupée","Cabane dans les arbres"],
  ["Kinder Surprise","Œuf de Pâques"],["Tamagotchi","Furby"],["Nerf","Pistolet laser"],["Cartes Pokémon","Images Panini"],["Bonhomme de neige","Bataille de boules de neige"],
  ["Tour de magie","Tour de cartes"],["Déguisement","Maquillage d'Halloween"],["Chasse au trésor","Chasse aux œufs"],["Colonie de vacances","Centre aéré"],["Babysitting","Garderie"],

  // Bonbons et snacks
  ["Haribo","Carambar"],["Nutella","Speculoos"],["M&M's","Smarties"],["Twix","Kit Kat"],["Mars","Snickers"],
  ["Sucette","Sucre d'orge"],["Chewing-gum","Bonbon"],["Réglisse","Fraise Tagada"],["Barbe à papa","Pomme d'amour"],["Churros","Beignet"],
  ["Popcorn","Bretzel"],["Oreo","Prince"],["BN","Petit Beurre"],["Pringles","Doritos"],["Tic Tac","Mentos"],
  ["Esquimau","Cornet de glace"],["Mister Freeze","Calippo"],["Granola","Muesli"],["Céréales","Porridge"],["Biscotte","Pain grillé"],
  ["Pain d'épices","Cake"],["Brioche","Pain au lait"],["Tarte au citron","Tarte aux fraises"],["Fondant","Moelleux"],["Nougat","Calisson"],

  // Personnages célèbres et créatures
  ["Napoléon","Jules César"],["Cléopâtre","Néfertiti"],["Jeanne d'Arc","Marie-Antoinette"],["Einstein","Newton"],["Mozart","Beethoven"],
  ["Picasso","Van Gogh"],["Léonard de Vinci","Michel-Ange"],["Shakespeare","Molière"],["Victor Hugo","Émile Zola"],["Elvis","Michael Jackson"],
  ["Beyoncé","Rihanna"],["Zidane","Mbappé"],["Messi","Ronaldo"],["Federer","Nadal"],["Usain Bolt","Teddy Riner"],
  ["Elon Musk","Bill Gates"],["Steve Jobs","Mark Zuckerberg"],["Sherlock Holmes","Hercule Poirot"],["Arsène Lupin","Robin des bois"],["Dracula","Frankenstein"],
  ["Merlin","Gandalf"],["Cupidon","Ange"],["Sirène","Ondine"],["Lutin","Elfe"],["Géant","Ogre"],
  ["Troll","Gobelin"],["Yéti","Bigfoot"],["Momie","Zombie"],["Loup-garou","Vampire"],["Chevalier","Mousquetaire"],
  ["Cow-boy","Shérif"],["Gladiateur","Spartiate"],["Pharaon","Empereur"],["Moine","Ermite"],["Hippie","Punk"],
  ["Mère Noël","Fée des dents"],["Croque-mitaine","Marchand de sable"],["Capitaine Crochet","Barbe Noire"],["Ninja","Assassin"],["Super-héros","Super-vilain"],

  // Mythologie et légendes
  ["Zeus","Poséidon"],["Hercule","Achille"],["Méduse","Hydre"],["Minotaure","Centaure"],["Pégase","Licorne"],
  ["Odin","Loki"],["Phénix","Griffon"],["Atlantide","Eldorado"],["Excalibur","Marteau de Thor"],["Graal","Trésor"],
  ["Cyclope","Titan"],["Anubis","Sphinx"],["Olympe","Valhalla"],["Kraken","Léviathan"],["Fontaine de jouvence","Élixir"],

  // Marques
  ["Nike","Adidas"],["Puma","Reebok"],["Apple","Samsung"],["McDonald's","Burger King"],["KFC","Quick"],
  ["Starbucks","Dunkin'"],["Ikea","Conforama"],["Carrefour","Leclerc"],["Lidl","Aldi"],["Amazon","AliExpress"],
  ["Zara","H&M"],["Decathlon","Intersport"],["Renault","Peugeot"],["Ferrari","Lamborghini"],["Tesla","Porsche"],
  ["BMW","Mercedes"],["Rolex","Swatch"],["Louis Vuitton","Gucci"],["Chanel","Dior"],["L'Oréal","Nivea"],
  ["Danone","Yoplait"],["Ray-Ban","Oakley"],["Converse","Vans"],["Lacoste","Ralph Lauren"],["Uber Eats","Deliveroo"],
  ["Airbnb","Booking"],["Google Maps","Waze"],["Vinted","Leboncoin"],["PayPal","Lydia"],["Visa","Mastercard"],
  ["Fnac","Darty"],["Sephora","Nocibé"],["Primark","Kiabi"],["Lego Star Wars","Lego City"],["Netflix","Amazon Prime"],

  // École et études
  ["Maths","Physique"],["Histoire","Géographie"],["Français","Philosophie"],["Anglais","Espagnol"],["Chimie","Biologie"],
  ["Musique","Arts plastiques"],["Sport","Récréation"],["Cantine","Self"],["Devoirs","Exposé"],["Bulletin","Carnet de correspondance"],
  ["Prof principal","CPE"],["Colle","Heure de retenue"],["Stage","Alternance"],["Erasmus","Année sabbatique"],["Master","Doctorat"],
  ["Partiel","Oral"],["Dissertation","Commentaire de texte"],["Tableau périodique","Table de multiplication"],["Théorème","Formule"],["Grammaire","Conjugaison"],

  // Sciences et techno
  ["Atome","Molécule"],["Électron","Proton"],["ADN","Gène"],["Virus","Bactérie"],["Robot","Androïde"],
  ["Intelligence artificielle","Chatbot"],["Laser","Rayon X"],["Aimant","Électricité"],["Bitcoin","Ethereum"],["Cryptomonnaie","Bourse"],
  ["Algorithme","Programme"],["Hacker","Geek"],["Réalité virtuelle","Hologramme"],["Panneau solaire","Barrage"],["Nucléaire","Gaz"],
  ["Dinosaure","Fossile"],["Téléportation","Machine à remonter le temps"],["Clonage","Mutation"],["Gravité","Apesanteur"],["Volt","Watt"],

  // Vacances et loisirs
  ["Croisière","Road trip"],["Sac de couchage","Duvet"],["Crème solaire","Après-soleil"],["Parasol","Chaise longue"],["Bouée","Matelas gonflable"],
  ["Tuba","Palmes"],["Glacière","Thermos"],["Feu de camp","Brasero"],["Randonnée","Trek"],["Souvenir","Porte-clés"],
  ["Passeport","Carte d'identité"],["Bronzage","Coup de soleil"],["Club Med","Village vacances"],["Office de tourisme","Guide touristique"],["Boule de cristal","Voyante"],
  ["Musée de cire","Train fantôme"],["Grande roue","Montagnes russes"],["Auto-tamponneuse","Manège"],["Pêche aux canards","Chamboule-tout"],["Escape game","Murder party"],
  ["Sortie au cinéma","Soirée Netflix"],["Bowling","Karting"],["Plongée sous-marine","Snorkeling"],["Location de vélo","Balade en bateau"],["Week-end à la mer","Week-end à la montagne"],

  // Couleurs et formes
  ["Rouge","Rose"],["Bleu","Turquoise"],["Vert","Kaki"],["Jaune","Doré"],["Violet","Mauve"],
  ["Noir","Gris"],["Blanc","Beige"],["Orange","Saumon"],["Marron","Bordeaux"],["Cercle","Ovale"],
  ["Carré","Rectangle"],["Triangle","Cône"],["Losange","Hexagone"],["Cœur","Étoile"],["Spirale","Zigzag"],

  // Argent
  ["Pourboire","Monnaie"],["Chèque","Virement"],["Salaire","Prime"],["Impôts","Amende"],["Facture","Ticket de caisse"],
  ["Soldes","Black Friday"],["Tirelire","Coffre-fort"],["Euro","Dollar"],["Pièce","Billet de banque"],["Loyer","Crédit immobilier"],

  // Cuisine du quotidien
  ["Sel","Sucre"],["Poivre","Piment"],["Ketchup","Moutarde"],["Huile","Vinaigre"],["Farine","Levure"],
  ["Beurre","Margarine"],["Crème fraîche","Fromage blanc"],["Œuf","Omelette"],["Steak","Côtelette"],["Poulet","Canard laqué"],
  ["Saucisse","Merguez"],["Lardons","Bacon"],["Thon","Saumon"],["Sardine","Anchois"],["Riz","Pâtes"],
  ["Semoule","Boulgour"],["Quinoa","Avoine"],["Soufflé","Gratin"],["Velouté","Bouillon"],["Sauce tomate","Pesto"],
  ["Parmesan","Mozzarella"],["Chèvre","Feta"],["Croquettes","Pâtée"],["Purée","Frites maison"],["Sandwich jambon-beurre","Croque-madame"],

  // Bricolage et jardin
  ["Sifflet","Mégaphone"],["Cloche","Gong"],["Sac poubelle","Sac plastique"],["Carton","Caisse"],["Échafaudage","Grue"],
  ["Pelle","Râteau"],["Tondeuse","Débroussailleuse"],["Arrosoir","Tuyau d'arrosage"],["Hache","Scie"],["Perceuse","Visseuse"],
  ["Clou","Vis"],["Ficelle","Corde"],["Ruban adhésif","Velcro"],["Fermeture éclair","Bouton pression"],["Aiguille","Épingle"],
  ["Dé à coudre","Bobine de fil"],["Pinceau","Rouleau"],["Toile","Chevalet"],["Sculpture","Statue"],["Mosaïque","Vitrail"],
  ["Origami","Avion en papier"],["Niveau à bulle","Mètre ruban"],["Pince","Clé à molette"],["Ponceuse","Lime"],["Brouette","Diable"],

  // Famille et relations
  ["Jumeaux","Triplés"],["Patron","Collègue"],["Stagiaire","Apprenti"],["Voisin","Colocataire"],["Ex","Crush"],
  ["Meilleur ami","Confident"],["Fiancé","Mari"],["Chef","Sous-chef"],["Capitaine","Matelot"],["Maire","Député"],
  ["Ministre","Sénateur"],["Grand-mère","Tante"],["Cousin","Neveu"],["Parrain","Tuteur"],["Beau-frère","Belle-sœur"],

  // Actions
  ["Courir","Marcher"],["Nager","Plonger"],["Sauter","Grimper"],["Cuisiner","Pâtisser"],["Lire","Écrire"],
  ["Dessiner","Peindre"],["Chuchoter","Crier"],["Siffler","Fredonner"],["Applaudir","Claquer des doigts"],["Bâiller","S'étirer"],
  ["Tricoter","Coudre"],["Bricoler","Jardiner"],["Ranger","Nettoyer"],["Repasser","Plier le linge"],["Voyager","Déménager"],
  ["Camper","Bivouaquer"],["Bronzer","Se baigner"],["Klaxonner","Freiner"],["Voler","Planer"],["Tricher","Mentir"],
  ["Jongler","Faire des acrobaties"],["Méditer","Respirer"],["Râler","Se plaindre"],["Danser le slow","Danser la salsa"],["Faire du stop","Prendre le bus"],

  // Divers bonus
  ["Selfie","Story"],["Tatouage éphémère","Henné"],["Bougie parfumée","Encens"],["Diffuseur","Désodorisant"],["Pot de fleurs","Jardinière"],
  ["Sapin de Noël","Couronne de l'Avent"],["Guirlande","Boule de Noël"],["Citrouille","Squelette en plastique"],["Masque","Loup vénitien"],["Confettis","Serpentins"],
  ["Ballon de foot","Ballon de rugby"],["Raquette","Batte"],["Filet","But"],["Podium","Trophée"],["Sifflet d'arbitre","Chronomètre officiel"],
  ["Lampe à lave","Boule disco"],["Tour de magie","Illusion d'optique"],["Énigme","Charade"],["Proverbe","Citation"],["Poème","Chanson"],
  ["Journal intime","Agenda secret"],["Lettre d'amour","Déclaration"],["Carte d'anniversaire","Faire-part"],["Bouquet de fleurs","Boîte de chocolats"],["Cadeau surprise","Bon d'achat"],
  ["Bagarre de polochons","Bataille d'eau"],["Feu de cheminée","Bougie"],["Couverture de survie","Couverture chauffante"],["Parachute doré","Golden ticket"],["Ticket de métro","Ticket de cinéma"],
  ["Queue au supermarché","Embouteillage"],["Panne de réveil","Retard de train"],["Coupure de courant","Panne de Wi-Fi"],["Lundi matin","Dimanche soir"],["Vendredi soir","Samedi matin"]
];
