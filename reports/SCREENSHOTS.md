# Guide des captures pour les deux rapports

Les deux rapports sont autonomes : `technical-report/main.tex` et `security-audit/main.tex`. Dans Overleaf, créez un projet pour chaque rapport, téléversez son `main.tex`, puis créez un dossier `figures/` et déposez les images portant exactement les noms ci-dessous. Compilez avec **pdfLaTeX**. Chaque emplacement est déjà dans un environnement LaTeX `figure[H]` ; le rapport compile même si l'image n'a pas encore été ajoutée.

Utilisez l'application Folio sur `http://127.0.0.1:8080/` avec les comptes fictifs `alice/alice123`, `bob/bob123` et `admin/admin123`. Pour les captures HTTP, ouvrez l'onglet **Réseau** du navigateur ou Burp Repeater. Masquez la valeur des JWT et tout mot de passe visible avant d'insérer l'image. Gardez l'URL, le compte utilisé et le code HTTP visibles quand ils constituent la preuve.

## Rapport technique — `technical-report/figures/`

| Fichier | Capture à prendre |
| --- | --- |
| `t01-architecture.png` | Dessinez dans diagrams.net quatre blocs : navigateur Folio, filtre Spring Security/JWT, contrôleurs API Spring Boot, PostgreSQL. Reliez-les par HTTPS/HTTP local, appels REST et JDBC/JPA. Exportez le diagramme en PNG. |
| `t02-login.png` | Déconnectez-vous et capturez la page de connexion Folio. Ne laissez pas de mot de passe saisi. |
| `t03-documents.png` | Connectez-vous en Alice. Ouvrez **My documents** et capturez la liste avec le compte Alice visible dans la barre latérale. |
| `t04-detail.png` | Ouvrez un document ordinaire d'Alice et capturez son titre, son contenu et le panneau **Details**. |
| `t05-burp-idor.png` | Dans Burp Community, mettez le proxy sur un port libre, par exemple `127.0.0.1:8081` (l'application utilise déjà 8080). Connectez-vous en Alice ; dans Repeater, rejouez le `GET /api/resources/{id}` d'un document de Bob avec le JWT d'Alice. Capturez la requête et la réponse HTTP 200, JWT masqué. |
| `t06-zap-passif.png` | Dans ZAP, ciblez uniquement `http://127.0.0.1:8080`, parcourez l'application puis ouvrez l'onglet des alertes passives. Capturez l'URL cible, les alertes et leur gravité. |
| `t07-zap-actif.png` | Lancez le scan actif ZAP sur la cible locale. Attendez sa fin et capturez le bilan avec les alertes pertinentes. Vérifiez manuellement chaque alerte citée dans le texte. |
| `t08-semgrep.png` | Exécutez Semgrep sur `src/main/java` et `src/main/resources/static`. Capturez la sortie montrant le nom de la règle, le fichier et la ligne d'un résultat examiné. |
| `t09-schemathesis.png` | Lancez Schemathesis contre `http://127.0.0.1:8080/v3/api-docs`, avec un JWT de test pour les routes protégées. Capturez le récapitulatif des cas exécutés et des erreurs confirmées. |
| `t10-validation-apres.png` | Après une correction, rejouez exactement le même scénario offensif et capturez la réponse corrigée. Le plus lisible est l'IDOR d'Alice vers Bob : HTTP 403/404 et aucun contenu. |

## Rapport d'audit — `security-audit/figures/`

| Fichier | Capture à prendre |
| --- | --- |
| `a01-idor-avant.png` | Bob ouvre son document et utilise **Copy link**. Alice se connecte puis ouvre ce lien. Capturez l'URL du document de Bob, le compte Alice et le contenu visible. Dans Réseau/Burp, ajoutez si possible le `GET` HTTP 200. |
| `a01-idor-apres.png` | Après contrôle d'accès au niveau de l'objet, refaites l'opération avec Alice et capturez le refus HTTP 403 ou 404. |
| `a02-admin-avant.png` | Connectez-vous en Alice. Entrez directement `http://127.0.0.1:8080/admin/users` dans la barre d'adresse. Capturez le compte Alice et la page **People** chargée ; l'API donne HTTP 200. |
| `a02-admin-apres.png` | Après ajout du contrôle `ROLE_ADMIN`, capturez le HTTP 403 avec Alice, puis vérifiez le HTTP 200 avec Admin. |
| `a03-sqli-avant.png` | Connectez-vous en Alice. Dans la recherche supérieure, saisissez `x%' OR 1=1 -- ` et validez. Capturez le texte recherché et une ligne de Bob dans les résultats. |
| `a03-sqli-apres.png` | Après paramétrage SQL, relancez exactement la même recherche et capturez l'absence de document de Bob. |
| `a04-xss-avant.png` | Alice crée un document au titre normal avec `<img src=x onerror=alert(1)>` dans **Content**. Admin ouvre **All documents** puis ce document. Capturez la boîte d'alerte et le contexte de la page. |
| `a04-xss-apres.png` | Après encodage du contenu, ouvrez le même document avec Admin et capturez le texte inerte, sans boîte d'alerte. |
| `a05-login-avant.png` | Déconnectez-vous. Soumettez douze fois le formulaire avec `alice` et un mauvais mot de passe. Dans Réseau/Burp, filtrez `POST /api/auth/login`, capturez les douze réponses HTTP 401, puis une connexion correcte. |
| `a05-login-apres.png` | Après ajout d'une limitation, répétez l'essai et capturez le seuil atteint : HTTP 429, délai ou verrouillage temporaire selon votre correction. |

## Avant la remise

1. Remplacez sur les pages de garde les champs du groupe, de la filière et de l'encadrant.
2. Complétez les cases rouges du rapport technique avec les versions, dates, comptes d'alertes et exports réellement obtenus avec Burp, ZAP, Semgrep et Schemathesis.
3. Complétez les résultats « après correction » uniquement après avoir modifié et retesté l'application.
4. Chargez les PNG dans les dossiers `figures/` des projets Overleaf. Le nom de chaque fichier doit correspondre au nom appelé dans `main.tex`.
