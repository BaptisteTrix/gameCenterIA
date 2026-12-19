package fr.timesup.game

data class Category(val id: String, val label: String, val emoji: String, val words: List<String>)

object Words {
    val categories = listOf(
        Category(
            "celebrites", "Célébrités", "⭐", listOf(
                "Napoléon Bonaparte", "Albert Einstein", "Marilyn Monroe", "Michael Jackson", "Zinédine Zidane",
                "Kylian Mbappé", "Charles de Gaulle", "Louis XIV", "Jules César", "Cléopâtre",
                "Léonard de Vinci", "Pablo Picasso", "Vincent van Gogh", "Mozart", "Beethoven",
                "Elvis Presley", "Madonna", "Beyoncé", "Rihanna", "Lady Gaga",
                "Céline Dion", "Johnny Hallyday", "Édith Piaf", "Serge Gainsbourg", "Stromae",
                "Angèle", "Aya Nakamura", "Orelsan", "Omar Sy", "Jean Dujardin",
                "Louis de Funès", "Brigitte Bardot", "Catherine Deneuve", "Marion Cotillard", "Audrey Hepburn",
                "Charlie Chaplin", "Leonardo DiCaprio", "Brad Pitt", "Tom Cruise", "Johnny Depp",
                "Arnold Schwarzenegger", "Sylvester Stallone", "Jackie Chan", "Bruce Lee", "Barack Obama",
                "Donald Trump", "Emmanuel Macron", "Elon Musk", "Steve Jobs", "Bill Gates",
                "Marie Curie", "Isaac Newton", "Charles Darwin", "Christophe Colomb", "Neil Armstrong",
                "Thomas Pesquet", "Jeanne d'Arc", "Marie-Antoinette", "Victor Hugo", "Molière",
                "William Shakespeare", "Jean de La Fontaine", "Freddie Mercury", "John Lennon", "Bob Marley",
                "David Bowie", "Taylor Swift", "Shakira", "Ed Sheeran", "Usain Bolt",
                "Michael Jordan", "Lionel Messi", "Cristiano Ronaldo", "Serena Williams", "Roger Federer",
                "Rafael Nadal", "Teddy Riner", "Tony Parker", "Antoine Dupont", "Léon Marchand",
                "Coluche", "Jamel Debbouze", "Florence Foresti", "Squeezie", "Gandhi",
                "Nelson Mandela", "Martin Luther King", "La reine Élisabeth II", "Dalida", "Claude François",
                "Mylène Farmer", "Gims", "Coco Chanel", "Karl Lagerfeld", "Gustave Eiffel",
                "Louis Pasteur", "Sigmund Freud", "Salvador Dalí", "Frida Kahlo", "Alfred Hitchcock",
                "Steven Spielberg", "Walt Disney", "Agatha Christie", "J.K. Rowling", "Zlatan Ibrahimović",
                "Thierry Henry", "Antoine Griezmann", "Eminem", "Snoop Dogg", "Kim Kardashian",
                "Angelina Jolie", "Keanu Reeves", "Will Smith", "Dwayne Johnson", "Jim Carrey",
                "Sophie Marceau", "Alain Delon", "Jean-Paul Belmondo", "Gad Elmaleh", "Dany Boon",
                "Christian Clavier", "Jean Reno", "Vanessa Paradis", "Mister Bean", "Mère Teresa",
            )
        ),
        Category(
            "personnages", "Personnages", "🦸", listOf(
                "Harry Potter", "Hermione Granger", "Dumbledore", "Voldemort", "Gandalf",
                "Frodon", "Gollum", "Dark Vador", "Yoda", "Luke Skywalker",
                "Chewbacca", "James Bond", "Sherlock Holmes", "Hercule Poirot", "Astérix",
                "Obélix", "Idéfix", "Tintin", "Milou", "Capitaine Haddock",
                "Lucky Luke", "Gaston Lagaffe", "Le Grand Schtroumpf", "Mickey Mouse", "Donald Duck",
                "Picsou", "Winnie l'ourson", "Bugs Bunny", "Homer Simpson", "Bart Simpson",
                "Bob l'éponge", "Pikachu", "Sangoku", "Naruto", "Luffy",
                "Mario", "Luigi", "Sonic", "Pac-Man", "Lara Croft",
                "Superman", "Batman", "Spider-Man", "Wonder Woman", "Iron Man",
                "Hulk", "Captain America", "Thor", "Wolverine", "Le Joker",
                "Catwoman", "Shrek", "Le Chat Potté", "Cendrillon", "Blanche-Neige",
                "La Belle au bois dormant", "Le Petit Chaperon rouge", "Le Grand Méchant Loup", "Pinocchio", "Peter Pan",
                "Capitaine Crochet", "La Fée Clochette", "Aladdin", "Le Génie de la lampe", "Simba",
                "La Reine des neiges", "Olaf", "Nemo", "Dory", "Buzz l'Éclair",
                "Woody", "Rémy de Ratatouille", "Wall-E", "Stitch", "Le Petit Prince",
                "Cosette", "Quasimodo", "D'Artagnan", "Robin des Bois", "Le Roi Arthur",
                "Merlin l'Enchanteur", "Zorro", "Tarzan", "Dracula", "Frankenstein",
                "King Kong", "Godzilla", "Le Père Noël", "La Petite Souris", "Jack Sparrow",
                "Indiana Jones", "Rocky Balboa", "Forrest Gump", "E.T.", "Terminator",
                "Mercredi Addams", "Hello Kitty", "Les Minions", "Garfield", "Scooby-Doo",
                "Kirikou", "Arsène Lupin", "Mowgli", "Baloo", "Bambi",
                "Dumbo", "Le Marsupilami", "Tom et Jerry", "Titi et Grosminet", "La Belle et la Bête",
            )
        ),
        Category(
            "objets", "Objets", "🧸", listOf(
                "Brosse à dents", "Parapluie", "Aspirateur", "Grille-pain", "Téléphone portable",
                "Trottinette", "Tondeuse à gazon", "Machine à laver", "Réfrigérateur", "Micro-ondes",
                "Ventilateur", "Sèche-cheveux", "Lunettes de soleil", "Montre", "Ciseaux",
                "Agrafeuse", "Tire-bouchon", "Casserole", "Fourchette", "Baguettes chinoises",
                "Fer à repasser", "Valise", "Sac à dos", "Chaussette", "Bonnet",
                "Écharpe", "Cravate", "Talons aiguilles", "Tongs", "Maillot de bain",
                "Bouée", "Masque de plongée", "Raquette de tennis", "Ballon de rugby", "Skateboard",
                "Vélo", "Trampoline", "Balançoire", "Toboggan", "Cerf-volant",
                "Boule de bowling", "Jeu de cartes", "Puzzle", "Rubik's Cube", "Guitare",
                "Piano", "Batterie", "Trompette", "Violon", "Accordéon",
                "Micro", "Appareil photo", "Télécommande", "Manette de jeu", "Casque audio",
                "Ampoule", "Bougie", "Allumette", "Extincteur", "Échelle",
                "Marteau", "Tournevis", "Perceuse", "Brouette", "Arrosoir",
                "Boussole", "Jumelles", "Télescope", "Loupe", "Sablier",
                "Réveil", "Calculatrice", "Gomme", "Taille-crayon", "Cartable",
                "Globe terrestre", "Hamac", "Tente", "Sac de couchage", "Barbecue",
                "Parachute", "Montgolfière", "Sous-marin", "Hélicoptère", "Fusée",
            )
        ),
        Category(
            "nourriture", "Nourriture", "🍕", listOf(
                "Pizza", "Croissant", "Baguette de pain", "Raclette", "Crêpe",
                "Hamburger", "Sushi", "Spaghetti bolognaise", "Glace à la vanille", "Barbe à papa",
                "Pop-corn", "Chewing-gum", "Fondue savoyarde", "Tartiflette", "Couscous",
                "Paella", "Ratatouille", "Croque-monsieur", "Escargots", "Cuisses de grenouille",
                "Camembert", "Foie gras", "Bûche de Noël", "Galette des rois", "Macaron",
                "Éclair au chocolat", "Mille-feuille", "Tarte Tatin", "Mousse au chocolat", "Banane",
                "Ananas", "Pastèque", "Fraise", "Citron", "Brocoli",
                "Carotte", "Poireau", "Champignon", "Oignon", "Ail",
                "Frites", "Ketchup", "Moutarde", "Mayonnaise", "Pâte à tartiner",
                "Kebab", "Tacos", "Sandwich", "Œuf à la coque", "Omelette",
                "Café", "Thé", "Champagne", "Chocolat chaud", "Bonbon",
                "Sucette", "Gaufre", "Hot-dog", "Soupe", "Cornichon",
            )
        ),
        Category(
            "animaux", "Animaux", "🦒", listOf(
                "Girafe", "Éléphant", "Lion", "Tigre", "Zèbre",
                "Hippopotame", "Rhinocéros", "Crocodile", "Kangourou", "Koala",
                "Panda", "Ours polaire", "Pingouin", "Phoque", "Dauphin",
                "Baleine", "Requin", "Pieuvre", "Méduse", "Crabe",
                "Homard", "Hippocampe", "Étoile de mer", "Tortue", "Serpent",
                "Caméléon", "Grenouille", "Papillon", "Abeille", "Fourmi",
                "Araignée", "Moustique", "Coccinelle", "Chauve-souris", "Hibou",
                "Aigle", "Perroquet", "Flamant rose", "Autruche", "Paon",
                "Poule", "Coq", "Canard", "Cygne", "Vache",
                "Cochon", "Mouton", "Chèvre", "Cheval", "Âne",
                "Lapin", "Hamster", "Écureuil", "Hérisson", "Renard",
                "Loup", "Castor", "Raton laveur", "Paresseux", "Gorille",
                "Lama", "Chameau", "Taupe", "Cerf", "Sanglier",
                "Ornithorynque", "Licorne", "Dragon", "Dinosaure", "Escargot",
            )
        ),
        Category(
            "metiers", "Métiers", "👩‍🚒", listOf(
                "Pompier", "Policier", "Médecin", "Dentiste", "Chirurgien",
                "Infirmier", "Vétérinaire", "Boulanger", "Boucher", "Cuisinier",
                "Serveur", "Plombier", "Électricien", "Maçon", "Jardinier",
                "Agriculteur", "Facteur", "Chauffeur de taxi", "Pilote d'avion", "Hôtesse de l'air",
                "Astronaute", "Capitaine de bateau", "Pirate", "Chevalier", "Magicien",
                "Clown", "Jongleur", "Dompteur de lions", "Acrobate", "DJ",
                "Chef d'orchestre", "Danseuse étoile", "Photographe", "Journaliste", "Présentateur météo",
                "Avocat", "Juge", "Professeur", "Bibliothécaire", "Coiffeur",
                "Mannequin", "Footballeur", "Arbitre", "Influenceur", "Détective",
                "Espion", "Archéologue", "Coach sportif", "Moniteur de ski", "Maître-nageur",
                "Livreur de pizza", "Caissier", "Mécanicien", "Ramoneur", "Apiculteur",
                "Berger", "Pêcheur", "Bûcheron", "Cascadeur", "Sculpteur",
            )
        ),
        Category(
            "lieux", "Lieux", "🗼", listOf(
                "Tour Eiffel", "Arc de Triomphe", "Mont-Saint-Michel", "Château de Versailles", "Le Louvre",
                "Notre-Dame de Paris", "Statue de la Liberté", "Grande Muraille de Chine", "Pyramides d'Égypte", "Colisée",
                "Tour de Pise", "Big Ben", "Taj Mahal", "Machu Picchu", "Stonehenge",
                "Disneyland", "Hollywood", "Las Vegas", "New York", "Venise",
                "Tokyo", "Marseille", "Pôle Nord", "Désert du Sahara", "Forêt amazonienne",
                "Mont Everest", "Chutes du Niagara", "Titanic", "La Lune", "Planète Mars",
                "Triangle des Bermudes", "Boulangerie", "Hôpital", "Bibliothèque", "Aéroport",
                "Piscine", "Cinéma", "Boîte de nuit", "Supermarché", "Zoo",
                "Cirque", "Musée", "Prison", "Cimetière", "Camping",
                "Station de ski", "Phare", "Volcan", "Île déserte", "Château fort",
                "Grotte", "Fête foraine", "Salle de sport", "Plage", "Igloo",
            )
        ),
    )
}
