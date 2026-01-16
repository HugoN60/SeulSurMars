import extensions.CSVFile;
import extensions.File;

class SeulSurMars extends Program {

    final String[] COCKPIT = chargerCockpit(); 
   
    // Array 2D
    final int NBCOLONNE = 81;
    final int NBLIGNE = 25;
    final int LONGUEURTERMINAL = 41;
    final int TERMINALSTART = 5;
    final int TERMINALEND = 21;
    final int TAILLEJAUGE = 14;

    //Difficulté
    final int FACILE = 1;
    final int MOYEN = 2;
    final int DIFFICILE = 3;

    //Matieres 
    final int FUEL = 0;
    final int O2 = 1;
    final int COM = 2;

    //Score
    final int SCOREMAT = 7;
    final int SCOREMAX = 21;

    final String REGLE = "Bienvenue dans seul sur Mars. R2M2, votre intelligence artificielle a subi une éruption solaire et ne sait plus rien. Vous devez la réentraîner pour faire décoller votre vaisseau. Il vous faudra pour cela, remplir les barres de FUEL, O2 et COM. Mais attention, si une barre atteint 0 vous resterez coincé sur la planète rouge !";

    Joueur player;
    int load = 0;

    //------------------------------------TYPE--------------------------------------------------

    //______QUESTION
    Question newQuestion(String enonce, String bonChoix, String mauvaisChoix1, String mauvaisChoix2, String indice) {
        Question question = new Question();
        question.enonce = enonce;
        question.choix = new String[] {bonChoix, mauvaisChoix1, mauvaisChoix2};
        question.indice = indice;
        return question;
    }

    Question newQuestion(String enonce, String bonChoix, String mauvaisChoix1, String mauvaisChoix2, String indice, int score) {
        Question question = new Question();
        question.enonce = enonce;
        question.choix = new String[] {bonChoix, mauvaisChoix1, mauvaisChoix2};
        question.indice = indice;
        question.score = score;
        return question;
    }

   void test_newQuestion(){
        Question test = new Question();
        test.enonce = "Enonce";
        test.choix = new String[] {"Bon choix", "Premier mauvais choix", "Second mauvais choix"};
        test.indice = "Indice";
        Question question = newQuestion("Enonce", "Bon choix", "Premier mauvais choix", "Second mauvais choix", "Indice");
        assertEquals(test.enonce, question.enonce);
        assertArrayEquals(test.choix, question.choix);
        assertEquals(test.indice, question.indice);
    }

    String toString(Question question) {
        return ("Enoncé: " + question.enonce + " | Bon choix: " + question.choix[0] + " | Mauvais choix: " + question.choix[1] + " et " + 
                question.choix[2] + " | Indice: " + question.indice);
    }

    void test_QuestiontoString() {
        Question q = new Question();
        q.enonce = "Enonce";
        q.choix = new String[] {"Bon choix", "Premier mauvais choix", "Second mauvais choix"};
        q.indice = "Indice";

        String phrase = "Enoncé: Enonce | Bon choix: Bon choix | Mauvais choix: Premier mauvais choix et Second mauvais choix | Indice: Indice";
        assertEquals(phrase, toString(q));
    }

    //______JOUEUR 
    Joueur newJoueur(String nom, int difficulte, Question[][] question) {
        Joueur joueur = new Joueur();
        joueur.nom = nom;
        joueur.difficulte = difficulte;
        joueur.question = question;

        return joueur;
    }

    void test_newJoueur() {
        Joueur test = new Joueur();
        test.nom = "Allan Turing";
        test.difficulte = 1;

        Question q = newQuestion("", "", "", "", "");
        Question[][] question = new Question[][] {{q}};

        test.question = question;

        Joueur joueur = newJoueur("Allan Turing", 1, question);

        assertEquals(test.nom, joueur.nom);
        assertEquals(test.difficulte, joueur.difficulte);
        assertArrayEquals(test.question, joueur.question);
    }

    String toString(Joueur joueur) {
        return "Le joueur " + joueur.nom + " est en mode " + afficherDifficulte(joueur);
    }
    
    void test_JoueurtoString() {
        String test = "Le joueur John von Neumann est en mode facile";
        Joueur joueur = newJoueur("John von Neumann", 1, null);

        assertEquals(test, toString(joueur));
    }


    //------------------------------------FONCTION--------------------------------------------------
    //-----__Utile__------
    void clear() {
        /*
        Equivalent de CTRL+L
        */
        print("\033[H\033[2J");
    }

    String afficherDifficulte(Joueur joueur) {
        /*
        Renvoie les String "facile, "moyen", "difficile" en fonction de joueur.difficulte
        */
        if (joueur.difficulte == 1) {
            return "facile";
        }
        else if (joueur.difficulte == 2) {
            return "moyen";
        }
        else if (joueur.difficulte == 3) {
            return "difficile";
        }
        return "Pas de difficulté séléctionée";
    }

    String[] deepCopy(String[] tab) {
        /*
        Renvoie une copie d'un tableau de String
        */
        String[] copy = new String[length(tab)];
        for(int i = 0; i < length(copy); i++) {
            copy[i] = tab[i];
        }
        return copy;
    }

    void shuffle(String[] tab, int nbMelange) {
        /*
        Mélange un tableau de String, nbMelange correspond au nombre de mélange effectuer
        */
        for(int i = 0; i < nbMelange; i++) { //Mélange du tableau
                int alea1 = random(0, length(tab)-1); //On prend deux case aleatoires
                int alea2 = random(0, length(tab)-1);

                String temp = tab[alea1]; //On interverti les deux cases
                tab[alea1] = tab[alea2];
                tab[alea2] = temp;
            }
    }

    int min(int a, int b, int c) {
        /*
        Renvoi le nombre le plus petit entre a, b et c
        */ 
        if(a <= c && a <= b) {
            return a;
        }
        else if(b <= c && b <= a) {
            return b;
        }
        return c;
    } 

    void print(Question[][] tab) {
        for(int i = 0; i < length(tab, 1); i++) {
            for(int j = 0; j < length(tab[i]); j++) {
                println(toString(tab[i][j]));
            }
        }
    }

    int pow(int nb, int puissance) {
        /*
        Calcul la puissance d'un int
        */
        if(puissance == 0) {
            return 1;
        }
        int nombre = nb;
        for(int i = 1; i < puissance; i++) {
            nombre = nombre*nb;
        }
        return nombre;
    }

    double round(double nb, int decimal) {
        /*
        Renvoie le nombre arondi à la decimale près 
        */
        nb = nb * pow(10, decimal); 
        nb = (int) nb;    
        nb = (double) nb / pow(10, decimal);

        return nb;
    }

    Boolean couleurValide(String couleur) {
        /*
        Verifie si une chaine est bien adapte au format couleur 
        soit 123456789
        */
        if (couleur != null && length(couleur) == 9) {
            for(int i = 0; i < 9; i++) {
                if(charAt(couleur, i) > '9' || charAt(couleur, i) < '0') {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    int toInt(String nb) {
        /*
        Transforme un String en int à condition qu'il soit positif, sinon renvoi -1
        */
        int result = 0;
        for(int i = 0; i < length(nb); i++) {
            if(charAt(nb, i) < '0' || charAt(nb, i) > '9') {
                return -1;
            }
        }
        for(int i = length(nb) - 1; i >= 0; i--) {
            result += (charAt(nb, i) - '0') * pow(10, length(nb)-i-1);
        }
        return result;
    }

    void test_toInt() {
        assertEquals(150, toInt("150"));
        assertEquals(-1, toInt("12c"));
    }

    String[] questionToCSV(Question question) {
        String[] result = new String[] {question.enonce, question.choix[0], question.choix[1], question.choix[2], question.indice, "" + question.score};
        return result;
    }

    //-----__Propre au jeu__------

    void  loading(int load, String phrase) {
        /*
        Affiche la barre de chargement plus une phrase
        */
        println(); println(); println();
        println("               ╔══════════════════════════════════════════════════╗");
        print  ("               ║");   
        for(int barre = 0; barre < 50; barre++) {
            if(load/2 >= barre) {
                print(GREEN + "░" + RESET);
            } else {
                print(" ");
            }
        }
        println("║");
        println("               ╚══════════════════════════════════════════════════╝");
        println("               "+phrase);
        sleep(60);
    }

    String[] chargerCockpit() {
        /*
        Retourne un tableau de string, chaque case contient une ligne du cockpit
        */
        File fichier = newFile("ascii-art.txt");
        String[] output = new String[NBLIGNE];
        for(int li = 0; li < length(output); li++) {
            output[li] = readLine(fichier);
        }
        return output;
    }

    //*Affichage dans le terminal*
    void printDans(String phrase, String terminal, int ligne, String couleur) {
        /*
        Pour gérer l'affichage ligne par ligne
        */
        int indice = 0;
        for(int col = 0; col < length(terminal); col++) {
            if (col > 16 && col < 58 && indice < length(phrase)) {
                if(couleur != null) {
                    print(RED);
                }
                print(charAt(phrase, indice));
                indice += 1;
                print(RESET);
            } else if (player != null && (col == 62 || col == 63) && jauge(player.question[0], ligne)) {
                //Pemiere jauge
                print(YELLOW + '░' + RESET);
            } else if (player != null && (col == 68 || col == 69) && jauge(player.question[1], ligne)) {
                //Deuxieme jauge
                print(GREEN + '░' + RESET);
            } else if (player != null && (col == 73 || col == 74) && jauge(player.question[2], ligne)) {
                //Troisieme jauge
                print(PURPLE + '░' + RESET);
            } else {
                print(charAt(terminal, col));
            }
            
        }
        println("");
    }

    boolean jauge(Question[] question, int indLigne) {
        /*
        Retourne true si le score du tableau de question est assez élevé pour afficher la jauge
        */
       return (getScore(question) > (TAILLEJAUGE -7 - indLigne) && indLigne < 15) ;
    }

    void afficher(String phrase) {
        /*
        Permet d'afficher une phrase dans le *terminal*
        */
        int nbLigne = length(phrase)/LONGUEURTERMINAL;
        int indiceLigne = 0;
        for(int li = 0; li < length(COCKPIT); li++) {
            if (li > 5 && li < 20 && indiceLigne < nbLigne) {  // Quand on est dans le terminal et qu'il y a encore des lignes completes
                printDans(substring(phrase, indiceLigne*LONGUEURTERMINAL, (indiceLigne*LONGUEURTERMINAL)+LONGUEURTERMINAL), COCKPIT[li], li-5, null);
                indiceLigne ++;
            } else if (li > 5 && li < 20 && indiceLigne == nbLigne) {  // Pour afficher la derniere ligne incoomplete
                printDans(substring(phrase, indiceLigne*LONGUEURTERMINAL, length(phrase)), COCKPIT[li], li-5, null);
                indiceLigne ++;
            } else if (li > TERMINALSTART && li < TERMINALEND) {
                //Permet de gérer les jauges meme quand il n'y a rien à écrire
                printDans("", COCKPIT[li], li-5, null); 
            } else {
                println(COCKPIT[li]);
            }
        }
    }

    void afficher(Question question) {
        /*
        Permet d'afficher une question dans le *terminal*, l'enoncé est affiché comme une phrase, de plus les choix sont affichés
        et numérotés
        */
        int nbLigne = length(question.enonce)/LONGUEURTERMINAL;
        int indiceLigne = 0;
        for(int li = 0; li < length(COCKPIT); li++) {
            //9 car une question ne fera jamais plus de 4(9-5) ligne, si c'est le cas elle ne s'affichera pas en entier
            if (li > TERMINALSTART && li < 9 && indiceLigne < nbLigne) {  // Quand on est dans le terminal et que il y a encore des lignes complete
                printDans(substring(question.enonce, indiceLigne*LONGUEURTERMINAL, (indiceLigne*LONGUEURTERMINAL)+LONGUEURTERMINAL), COCKPIT[li], li-5, null); //5 la hauteur au dessus du terminal
                indiceLigne ++;
            } else if (li > TERMINALSTART && li < 9 && indiceLigne == nbLigne) {  // Pour afficher la derniere ligne incomplete
                printDans(substring(question.enonce, indiceLigne*LONGUEURTERMINAL, length(question.enonce)), COCKPIT[li], li-5, null);
                indiceLigne ++;
            } else if (li == 11 && question.choix[0] != null) { //A la 11eme ligne on affiche le premier choix
                String couleur = null;
                if(question.decouvert[0]) {
                    couleur = "notnull";
                }
                printDans("1) " + question.choix[0], COCKPIT[li], li-5, couleur);

            } else if (li == 13 && question.choix[1] != null){
                String couleur = null;
                if (question.decouvert[1]) {
                    couleur = "notnull";
                }
                printDans("2) " + question.choix[1], COCKPIT[li], li-5, couleur);

            } else if (li == 15 && question.choix[2] != null){
                String couleur = null;
                if (question.decouvert[2]) {
                    couleur = "notnull";
                }
                printDans("3) " + question.choix[2], COCKPIT[li], li-5, couleur);
            } else if (li > TERMINALSTART && li < TERMINALEND){
                //Permet de gérer les jauges meme quand il n'y a rien a ecrire
                printDans("", COCKPIT[li], li-5, null);            
            } else {
                println(COCKPIT[li]);
            }

        }
    }

    boolean isIn(int nb, Question question) {
        /*
        Retourne true si nb est une reponse possible a question, sinon false
        */
       if (nb >= 0 && nb < length(question.choix) && question.decouvert[nb] == false) { //Si la proposition est dans le tableau et n'est pas découverte
            return true;
       }
       return false;
    }

    int demanderChoix(Question question) {
        /*
        Renvoie 1, 2 ou 3
        */
        //Pour les choix (difficulté, etc..)
        afficher(question);
        String rep;
        do {
            rep = readString();
        } while(length(rep) != 1 || (charAt(rep, 0) > '3' || charAt(rep, 0) < '1'));
        return ((int) (charAt(rep, 0)-'0'));
    }

    int demanderQuestion(Question question) {
        /*
        Renvoie le score à la question
        */
        String[] reponseTemp = deepCopy(question.choix); //On sauvegarde le tableau de base
        shuffle(question.choix, 5);
        Question menu = newQuestion("Que souhaitez vous faire ?", "Sauvegarder", "Régles", "Continuer", "");
        int score = 0;
        double time = getTime();
        String enonce = question.enonce;
        question.score = 0; //Pour reset le score des questions deja posées
        while(true) { //Tourne jusqu'au return
            clear();
            afficher(question);
            String choix;
            do {
                println("Choisissez la bonne réponse(1, 2 ou 3) - Tapez 'M' pour le menu");
                choix = readString(); //Read String pour eviter tout plantage
                if(equals(choix, "m") || equals(choix, "M")) {
                    clear();
                    int me = demander(menu);
                    if (me == 1) {
                        save();
                    }
                    else if (me == 2) {
                        clear();
                        afficher(REGLE);
                        println("Appuyez sur une touche pour continuer");
                        String wait = readString();
                    }
                    clear();
                    afficher(question);
                }
            } while(length(choix) != 1 || (charAt(choix, 0) >= '9' || charAt(choix, 0) <= '0') || !isIn(((int) charAt(choix, 0)-'0'-1), question)); //La string doit etre un charactere , et un nombre dans les propositions
            //      unique caractere                  est un nombre                              ce nombre est dans les propositions  ((int) charAt(choix, 1)-'0') transofrme '1' en 0

            int choixValide = (int) charAt(choix, 0)-'0'-1; //Si la saisie est bonne on le transforme en un index 
            if (equals(question.choix[choixValide], reponseTemp[0])) { //Si bonne reponse (la premiere du tableau initial)
                score += 1; 
                question.choix = deepCopy(reponseTemp); //On remet les choix dans leur ordre initial 
                for(int i = 0; i < 3; i++) {
                    question.decouvert[i] = false;
                }
                //Malus s'il a mis trop de temps à répondre 
                if(player.difficulte == 2 || player.difficulte == 3) {
                    println("Diff: " + player.difficulte);
                    int temp = -1;
                    if (player.difficulte == 2) {
                        temp = 15000;
                    } else {
                        temp = 5000;
                    }
                    println(getTime() - time);
                    if(getTime() - time > temp && score > 0) {
                        score = 0;
                        clear();
                        afficher("Tu as mis trop de temps a répondre ");
                        sleep(2000);
                    }
                }
                question.enonce = enonce;
                return score;
            }
            score -= 1;
            question.enonce = question.enonce + " " + question.indice; //Affiche l'indice quand il se trompe
            question.decouvert[choixValide] = true;
        }
    }

    int demanderhors(Question question) {
        /*
        Demande une question hors du cockpit
        */
        println(question.enonce);
        for(int i = 0; i < 3; i++) {
            if (question.choix[i] != null) {
                println("" + (i+1) + ") " + question.choix[i]);
            }
        } 
        String rep;
        do {
            rep = readString();
        } while(length(rep) != 1 || (charAt(rep, 0) > '3' || charAt(rep, 0) < '1') && question.choix[(charAt(rep, 0)-'0')] != null);
        return ((int) (charAt(rep, 0)-'0'));
    }

    int demander(Question question) {
        /*
        Renvoie 1, 2 ou 3 si c'est un choix , si c'est une question renvoi son score 
        */
        if(equals(question.indice, "")) { //Pour les choix (difficulté, etc..)
            return demanderChoix(question);
        }
        else{ //Pour les vrais questions
            return demanderQuestion(question);
        }
    }

    Question[] loadQuestion(CSVFile csv) {
        Question[] questions = new Question[rowCount(csv)-1]; // -1 pour skipe la premiere colonne
        for(int idx = 1; idx < rowCount(csv); idx++) {
            //Pour s'assurer que la ligne est bien conforme (evite les crash)
            if(columnCount(csv, idx) == 5) {
                if (getCell(csv, idx, 0) != null && getCell(csv, idx, 1) != null && getCell(csv, idx, 2) != null && getCell(csv, idx, 3) != null && getCell(csv, idx, 4) != null) {
                    questions[idx - 1] = newQuestion(getCell(csv, idx, 0), getCell(csv, idx, 1), getCell(csv, idx, 2), getCell(csv, idx, 3), getCell(csv, idx, 4));
                }
            } else if (columnCount(csv, idx) == 6) {
                if (getCell(csv, idx, 0) != null && getCell(csv, idx, 1) != null && getCell(csv, idx, 2) != null && getCell(csv, idx, 3) != null && getCell(csv, idx, 4) != null && getCell(csv, idx, 5) != null) { 
                    //Transforme le score en int meme si il est négatif
                    int score = charAt(getCell(csv, idx, 5), 0) - '0';
                    if(charAt(getCell(csv, idx, 5), 0) == '-') {
                        score = 0 - (charAt(getCell(csv, idx, 5), 1) - '0');
                    }
                    questions[idx - 1] = newQuestion(getCell(csv, idx, 0), getCell(csv, idx, 1), getCell(csv, idx, 2), getCell(csv, idx, 3), getCell(csv, idx, 4), score);
                }
            }
        }
        return questions;
    }

    Question[][] chargerQuestion(String fuelcsv, String o2csv, String comcsv) {
        /*
        Créer un tableau de qestion
        */
        clear();
        loading(load, "Téléchargement de " + fuelcsv);
        CSVFile fuel = loadCSV(fuelcsv);
        load+=10;
        
        clear();
        loading(load, "Téléchargement de " + o2csv);
        CSVFile o2 = loadCSV(o2csv);
        load+=10;

        clear();
        loading(load, "Téléchargement de " + comcsv);
        CSVFile com = loadCSV(comcsv);
        load+=10;
    
        Question[][] questions = new Question[3][];
        clear();
        loading(load, "Préparation des questions pour fuel");
        questions[0] = loadQuestion(fuel);
        load+=20;

        clear();
        loading(load, "Préparation des questions pour o2");
        questions[1] = loadQuestion(o2);
        load+=20;

        clear();
        loading(load, "Préparation des questions pour com");
        questions[2] = loadQuestion(com);
        load+=20;

        return questions;
    }


    void save() {
        /*
        Sauvegarde trois fichier csv 
        */
        String[] titres = new String[] {"Question", "Bonne réponse", "Mauvaise réponse 1", "Mauvais réponse 2", "indice", "score"};
        
        //------------------------------------------
        //Sauvegarde des questions de la barre de fuel
        String[][] fuel = new String[length(player.question[FUEL])][6];
        fuel[0] = titres;
        for (int idx = 1; idx < length(player.question[FUEL]); idx++) {
            fuel[idx] = questionToCSV(player.question[FUEL][idx]);
        }
        String filename = "save/" + player.difficulte + player.nom + "-fuel.csv";
        saveCSV(fuel, filename);

        //------------------------------------------
        //Sauvegarde des questions de la barre de O2
        String[][] o2 = new String[length(player.question[O2])][6];
        o2[0] = titres;
        for (int idx = 1; idx < length(player.question[O2]); idx++) {
            o2[idx] = questionToCSV(player.question[O2][idx]);
        }
        filename = "save/" + player.difficulte + player.nom + "-o2.csv";
        saveCSV(o2, filename);
        
        //-------------------------------------------
        //Sauvegarde des questions de la barre de com
        String[][] com = new String[length(player.question[COM])][6];
        com[0] = titres;
        for (int idx = 1; idx < length(player.question[COM]); idx++) {
            com[idx] = questionToCSV(player.question[COM][idx]);
        }
        filename = "save/" + player.difficulte + player.nom + "-com.csv";
        saveCSV(com, filename);
    }


    Joueur debutPartie() {
        /*
        Charge ou initialise une partie
        */
        println("Bonjour j'ai oublié ton prénom pourrais-tu me le rappeler ?");
        String nom = readString();
        String[] parties = getAllFilesFromDirectory("./save");
        //tant qu'il n'existe pas de partie avec la variable nom
        for(int i = 0; i < length(parties); i++) {
            if(equals(substring(parties[i], 1, length(nom)+1), nom))  {
                Question chargerPartie = newQuestion("Une partie au nom de "+nom+" existe déjà, que veux tu faire ?", "Charger Partie", "Donner un autre prénom", null, "");
                int choix = demanderhors(chargerPartie);
                if(choix == 1) {
                    return chargerPartie(nom, charAt(parties[i], 0));
                } else {
                    return debutPartie();
                }
            }
        }
        return nouveauJoueur(nom);
    }


    Joueur chargerPartie(String nom, char diff) {
        Question[][] questions = chargerQuestion("save/" + diff + nom + "-fuel.csv", "save/" + diff + nom + "-o2.csv", "save/" + diff + nom + "-com.csv");
        clear();
        loading(load, "Chargement du joueur");
        Joueur joueur = newJoueur(nom, diff-'0', questions);
        load += 10;

        clear();
        loading(load, "Chargement terminé !");
        return joueur;
    }


    Joueur nouveauJoueur(String nom) {
        /*
        Initialise une partie / un joueur
        */ 
        Question choixDiff = newQuestion(nom + " quelle difficulté souhaites-tu choisir ?", "Facile (Pas de temps)", "Normale (15sc pour répondre)", "Difficile (5sc pour répondre)", "");
        int difficulte = demanderhors(choixDiff);
        Question[][] questions = chargerQuestion("question/" + nvCSV("fuel"), "question/" + nvCSV("o2"), "question/" + nvCSV("com"));
        clear();
        loading(load, "Création du joueur");
        Joueur joueur = newJoueur(nom, difficulte, questions);
        load += 10;
        clear();
        loading(load, "Chargement terminé !");
        sleep(90);
        scenario(nom);
        return joueur;
    }

    void scenario(String nom) {
        clear();
        afficher("Bonjour " + nom + ", je m'appelle R2M2, je suis ton intelligence artificielle.");
        println("Appuyez sur ↵ pour continuer");
        String wait = readString();
        clear();
        afficher("Malheureusement, une éruption solaire a déréglé mes paramétres.");
        println("Appuyez sur ↵ pour continuer");
        wait = readString();
        clear();
        afficher("Je ne pourrai donc pas t'aider dans ta mission. Il va falloir faire le plein d'énérgie tout seul.");
        println("Appuyez sur ↵ pour continuer");
        wait = readString();
        clear();
        afficher("Pour savoir où tu en es, tu peux regarder les jauges à droite.");
        println("Appuyez sur ↵ pour continuer");
        wait = readString();
        clear();
        afficher("Bonne chance petit astronaute !");
        println("Appuyez sur ↵ pour continuer");
        wait = readString();
    }

    String nvCSV(String name) {
        /*
        Demander quel csv utiliser dans la matiere name 
        */
        println("");
        println("Quel CSV voulez-vous utiliser pour le " + name);
        String[] fichiers = getAllFilesFromDirectory("question/");
        String[] csv = nettoyer(fichiers, ".csv");
        for(int i = 0; i < length(csv); i++) {
                print(i + ") " + csv[i] + "       ");
        }
        println("");
        print("Entrez le numéro du csv: ");
        String input = readString();
        int ipt = toInt(input);
        while(length(input) == 0 || ipt < 0 || ipt >= length(csv)) {
                println("Fichier non disponible. Selectionnez un fichier valide:");
                input = readString();
                ipt = toInt(input);
        }
        return csv[ipt];
    }

    String[] nettoyer(String[] tab, String ext) {
        /*
        Renvoi un tableau avec uniquement les fichiers du bon type
        */
        int compteur = 0;
        for (int i = 0; i < length(tab); i++) {   
            if(equals(ext, substring(tab[i], length(tab[i])-length(ext), length(tab[i])))) {
                compteur ++;
            }
        }
        String[] resultat = new String[compteur];
        int indice = 0;
        for(int i = 0; i < length(tab); i++) {
            if(equals(ext, substring(tab[i], length(tab[i])-length(ext), length(tab[i])))) {
                resultat[indice] = tab[i];
                indice++;
            }
        }
        return resultat;
    }

    boolean in(String n, String[] tab) {
        /*
        Renvoie true si une string est dans un tableau de string
        */
        for(int i = 0; i < length(tab); i++) {
            if(equals(n, tab[i])) {
                return true;
            }
        }
        return false;
    }

    int getScore(Question[] tab) {
        /*
        Donne le score total d'un tableau de question
        */
        int pts = 0;
        for(int i = 0; i < length(tab); i++) {
            pts = pts + tab[i].score; 
        }
        return pts;
    }

    boolean gagner(Joueur joueur) {
        /*
        Retourne true si le joueur a gagné = toute les barres sont remplies
        */
        int score = 0;
        for(int i = 0; i < length(joueur.question); i++) { //Regarde ler score des trois matieres
            score = score + getScore(joueur.question[i]); 
        }
        return (score >= SCOREMAX);
    }

    boolean perdu(Joueur joueur) {
        /*
        Retourne true si le joueur a perdu = une barre est vide
        */
       for(int i = 0; i < length(joueur.question, 1); i++) { //Regarde ler score des trois matieres 
            if(getScore(joueur.question[i]) <= -7) {
                return true;
            }
       }
       return false;
    }

    boolean fini(Joueur joueur) {
        /*
        Return true si le joueur a gagné ou perdu, ce qui veut dire que la partie est finie
        */
        return gagner(joueur) || perdu(joueur);
    }

    Question choisirQuestion(Joueur joueur) {
        /*
        Séléctione une question aléatoirement d'un joueur
        */
        int matieres = random(0,2);
        while(getScore(joueur.question[matieres]) >= SCOREMAT) { //Pour ne pas prendre une matiere ou on a deja gagner
            matieres = random(0,2);
        }
        int nbPossibles = 0;
        for(int i = 0; i < length(joueur.question[matieres]); i++) {
            if (joueur.question[matieres][i].score < 1) {
                nbPossibles++;
            }
        }

        int idxQuestion = random(0, nbPossibles);
        for(int i = 0; i < length(joueur.question[matieres]); i++) {
            if (idxQuestion == 0 && joueur.question[matieres][i].score < 1) {
                return joueur.question[matieres][i];
            }
            else if (joueur.question[matieres][i].score < 1 ){
                idxQuestion--;
            }
        }
        return joueur.question[matieres][idxQuestion]; //Au cas ou 
    }


    void algorithm() {
        player = debutPartie();
        sleep(500);
        while(!fini(player)) {
            Question question = choisirQuestion(player);
            clear();
            question.score = demander(question);
        }
        clear();
        if(perdu(player)) {
            afficher("Tu as perdu on n'a plus d'energie. On décollera un autre jour");
        } else {
            afficher("Génial on est plein d'énergie on va pouvoir décoller !!!");
        }
    }
    
}

