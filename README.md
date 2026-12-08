# SNOWRIDE
Projet Java (ECE ING2, Groupe 1) : gestion d'un domaine skiable en mode console.

Équipe : Capucine Labaume—Portejoie, Emma Cremont, Margaux Penel, Princesse Wakpi Djeugue.

# Ce que fait l'application
Usagers : consulter les pistes et remontées ouvertes, chercher un itinéraire ou un parcours de glisse.
Gestionnaires : ouvrir ou fermer une piste ou une remontée, étudier les conséquences d'une fermeture.
Le domaine est un graphe orienté : intersections = sommets, pistes et remontées = arcs.

# Algorithmes
BFS, Dijkstra, DFS avec retour en arrière, Ford-Fulkerson (extension).

# Organisation (MVC)
src
├── model        données et calculs
├── view         affichage console
└── controller   saisies et gestion des erreurs

# Données
Le domaine est chargé depuis un fichier texte (intersections, remontées, pistes).

# Lancer le projet
Ouvrir le dossier dans IntelliJ, puis exécuter la classe Main.
