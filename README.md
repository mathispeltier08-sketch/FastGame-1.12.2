# FastGame

FastGame est un mod Forge pour Minecraft 1.12.2. En cassant une bûche ou un minerai,
il casse aussi les blocs adjacents du même arbre ou du même filon. Les fissures
apparaissent sur les autres blocs pendant le minage.

- Les bûches et minerais supplémentaires sont récoltés avec le butin et la fortune
  de l'outil, puis ajoutés directement à l'inventaire. Si l'inventaire est plein,
  le reste est déposé aux pieds du joueur.
- Pour replanter un arbre vanilla, le joueur doit avoir une pousse du bon type dans
  son inventaire. Elle est consommée et plantée à la base de l'arbre.
- Accroupissez-vous pour désactiver l'effet. Le bloc visé est alors cassé normalement.
- Les groupes sont limités à 256 blocs pour éviter les récoltes accidentelles trop
  importantes. Les arbres personnalisés non dérivés de `BlockLog` ne sont pas inclus.
- Le minage en chaîne ne concerne que les bûches et minerais naturels. FastGame mémorise
  les blocs concernés posés par un joueur depuis l'installation de cette version et
  conserve ces marques dans la sauvegarde; les feuilles ne sont jamais cassées. Les blocs
  posés avant l'installation de cette version ne peuvent pas être distingués des blocs
  naturels dans Minecraft 1.12.2.
- Forge vérifie les mises à jour de FastGame au lancement du client et du serveur.
  Quand une nouvelle version est publiée, son statut est affiché par Forge et le lien
  vers les releases permet de la télécharger. Le mod ne peut pas se remplacer à chaud :
  redémarrez Minecraft ou le serveur après avoir installé la nouvelle version.

Pour publier une version, mettez à jour les promotions `latest` et `recommended` dans
`src/main/resources/update.json` en même temps que `version` dans `build.gradle`, puis
publiez la release. Le manifeste est lu depuis la branche de distribution du dépôt.

## Compilation

Installez un JDK 8, puis lancez `gradlew build` (Windows : `gradlew.bat build`).
Le mod compilé se trouve dans `build/libs/FastGame-<version>.jar`.
