package fr.gamecenter.faussaire

/** Mots faciles à dessiner, rangés par catégorie. */
object Words {
    val CATEGORIES: Map<String, List<String>> = linkedMapOf(
        "Animaux" to listOf(
            "Girafe", "Éléphant", "Serpent", "Pieuvre", "Escargot", "Kangourou", "Pingouin", "Requin", "Papillon",
            "Tortue", "Crocodile", "Hérisson", "Lapin", "Chameau", "Araignée", "Hibou", "Baleine", "Flamant rose",
            "Crabe", "Zèbre", "Coccinelle", "Paon", "Chauve-souris", "Poulpe", "Licorne",
        ),
        "Nourriture" to listOf(
            "Pizza", "Banane", "Croissant", "Hamburger", "Glace", "Ananas", "Baguette", "Fraise", "Gâteau",
            "Spaghettis", "Œuf au plat", "Carotte", "Pastèque", "Sushi", "Frites", "Poire", "Raisin", "Champignon",
            "Hot-dog", "Crêpe", "Fromage", "Citron", "Brocoli", "Popcorn", "Cerise",
        ),
        "Objets" to listOf(
            "Parapluie", "Lunettes", "Ciseaux", "Ampoule", "Bougie", "Clé", "Réveil", "Téléphone", "Guitare",
            "Chaussure", "Chapeau", "Valise", "Marteau", "Brosse à dents", "Échelle", "Cadenas", "Balance",
            "Ballon", "Appareil photo", "Couronne", "Loupe", "Trompette", "Boussole", "Sablier", "Peigne",
        ),
        "Lieux" to listOf(
            "Plage", "Château", "Pyramide", "Igloo", "Phare", "Volcan", "Tour Eiffel", "Île déserte", "Cirque",
            "Église", "Montagne", "Désert", "Cabane", "Pont", "Moulin", "Gratte-ciel", "Grotte", "Ferme",
            "Piscine", "Tente", "Stade", "Gare", "Cimetière", "Jardin", "Port",
        ),
        "Transports" to listOf(
            "Vélo", "Avion", "Fusée", "Bateau", "Hélicoptère", "Train", "Montgolfière", "Trottinette", "Sous-marin",
            "Tracteur", "Moto", "Camion de pompiers", "Skateboard", "Voilier", "Bus", "Ambulance", "Téléphérique",
            "Calèche", "Kayak", "Planche de surf", "Parachute", "Taxi", "Tank", "Soucoupe volante", "Luge",
        ),
        "Métiers" to listOf(
            "Pompier", "Cuisinier", "Pirate", "Astronaute", "Médecin", "Magicien", "Policier", "Jardinier",
            "Peintre", "Plongeur", "Chevalier", "Clown", "Facteur", "Coiffeur", "Boulanger", "Agriculteur",
            "Professeur", "Dentiste", "Pilote", "Sorcière", "Roi", "Footballeur", "Musicien", "Photographe", "Cowboy",
        ),
        "Nature" to listOf(
            "Arc-en-ciel", "Soleil", "Nuage", "Éclair", "Arbre", "Fleur", "Cactus", "Lune", "Étoile filante",
            "Cascade", "Tornade", "Flocon", "Feuille", "Palmier", "Champignon", "Rivière", "Vague", "Rocher",
            "Sapin", "Tournesol", "Planète", "Pomme de pin", "Iceberg", "Bonhomme de neige", "Coquillage",
        ),
    )
}
