# JavaEE

## Configuration de l'assistant IA

L'assistant IA de MalinAssur utilise l'API Gemini pour répondre aux questions des clients concernant leurs contrats, leurs garanties et leurs sinistres.

Pour utiliser l'assistant, il faut configurer la clé API communiquée en privé.

### Configuration sous Windows

1. Rechercher « Modifier les variables d'environnement pour votre compte » dans le menu Démarrer.
2. Dans les variables utilisateur, cliquer sur « Nouvelle ».
3. Renseigner les champs suivants :
   - Nom de la variable : `GEMINI_API_KEY`
   - Valeur de la variable : la clé API communiquée.
4. Valider puis redémarrer Eclipse et Tomcat.

L'assistant est ensuite accessible depuis l'espace client de MalinAssur.

La clé API ne doit pas être ajoutée au code source ni publiée sur GitHub.
