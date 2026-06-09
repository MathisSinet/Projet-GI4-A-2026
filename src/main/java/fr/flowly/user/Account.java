package fr.flowly.user;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

/**
 * Classe abstraite représentant un compte utilisateur dans l'application Flowly.
 * Elle centralise les informations communes (ID, nom d'utilisateur, email) ainsi que 
 * la logique de sécurité (hachage du mot de passe avec Argon2 et authentification).
 */
public abstract class Account {
	/**
     * Encodeur Argon2 partagé par toutes les instances pour hacher et vérifier les mots de passe.
     */
	private static final Argon2PasswordEncoder HASH = new Argon2PasswordEncoder(16, 32, 1, 60000, 5);
    protected int id;
    protected String username;
    protected String pwd; 
    protected String email;
    
    /**
     * Constructeur par défaut nécessaire pour la désérialisation JSON (Gson).
     */
    public Account() { }
    
    /**
     * Constructeur principal d'un compte utilisateur.
     * *@param id L'identifiant unique du compte.
     * @param username Le nom d'utilisateur.
     * @param pwd Le mot de passe en clair (sera automatiquement haché).
     * @param email L'adresse email de l'utilisateur.
     * @throws InvalidPasswordException 
     */
    public Account(int id, String username, String pwd, String email) throws InvalidPasswordException{
    	this.id = id;
        this.username = username;
        setPwd(pwd);
        this.email = email;
    }
    
    /**
     * Affiche la carte de l'application pour l'utilisateur.
     * (Méthode destinée à être implémentée ou redéfinie dans les classes filles).
     */
    public void viewMap() { }
    
    /**
     * Recherche un point d'intérêt spécifique sur la carte à partir de son nom.
     * * @param name Le nom du point d'intérêt recherché.
     */
    public void SearchPoints(String name) { System.out.println("recherche" + name + "...");}
    
    /**
     * Récupère l'identifiant unique de l'utilisateur.
     * * @return L'identifiant (ID) du compte.
     */
    public int getId() { return id; }
    
    /**
     * Récupère le nom d'utilisateur (pseudo) du compte.
     * * @return Le nom d'utilisateur.
     */
    public String getUsername() { return username; }
    
    /**
     * Met à jour le nom d'utilisateur du compte.
     * * @param username Le nouveau nom d'utilisateur.
     */
    public void setUsername(String username) { this.username=username;}
    
    /**
     * Récupère l'adresse email associée au compte.
     * * @return L'adresse email.
     */
    public String getEmail() { return email; }
    
    /**
     * Met à jour l'adresse email associée au compte.
     * * @param email La nouvelle adresse email.
     */
    public void setEmail(String email) { this.email = email; }
    

    /**
     * Vérifie la robustesse du mot de passe en clair, le hache avec Argon2, 
     * puis le stocke dans l'attribut du compte.
     * * @param pwd Le mot de passe en clair.
     * @throws InvalidPasswordException Si le mot de passe ne respecte pas les critères de sécurité.
     */
    public void setPwd(String pwd) throws InvalidPasswordException { 
        if(!validPwd(pwd)) {
            throw new InvalidPasswordException("Le mot de passe doit contenir 8 caractères, une maj, une min, un chiffre et un caractère spécial.");
        }
        this.pwd = HASH.encode(pwd); 
    }
    
    /**
     * Tente de connecter l'utilisateur en vérifiant la correspondance du pseudonyme
     * et du mot de passe fourni.
     * * @param username Le nom d'utilisateur tenté (insensible à la casse).
     * @param pwd Le mot de passe en clair à vérifier.
     * @return true si les identifiants sont corrects, false sinon.
     */
    public boolean login(String username, String pwd) {
    	return this.username.equalsIgnoreCase(username) && HASH.matches(pwd, this.pwd);
    }
    
    /**
     * Déconnecte l'utilisateur de l'application et affiche un message de confirmation.
     */
    public void logout() { System.out.println(username + " déconnection"); }
        
    /**
     * Vérifie si le mot de passe respecte les critères de sécurité de l'application via une expression régulière.
     * Critères : Au moins 8 caractères, un chiffre, une minuscule, une majuscule et un caractère spécial.
     * * @param password Le mot de passe à valider.
     * @return true si le mot de passe est robuste, false sinon.
     */
    public boolean validPwd(String password) {
    	String pattern = "^.*(?=.{8,})(?=..*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$";
    	return password.matches(pattern);
    }
    
    /**
     * Modifie le mot de passe de l'utilisateur après avoir validé l'ancien.
     * * @param oldPwd L'ancien mot de passe en clair pour vérification.
     * @param newPwd Le nouveau mot de passe souhaité.
     * @throws Exception Si l'ancien mot de passe est incorrect.
     * @throws InvalidPasswordException Si le nouveau mot de passe n'est pas assez robuste.
     */
    public void changePwd(String oldPwd, String newPwd) throws Exception,InvalidPasswordException {
        //On vérifie l'ancien mot de passe
        if(!HASH.matches(oldPwd, this.pwd)) {
            throw new Exception("L'ancien mot de passe est incorrect !");
        }
        setPwd(newPwd);
        System.out.println("Mot de passe modifié avec succès !");
    }
    
    /**
     * Détermine si deux comptes sont identiques en se basant strictement sur leur identifiant (ID).
     * * @param obj L'objet à comparer avec ce compte.
     * @return true si les IDs sont identiques, false sinon.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Account other = (Account) obj;
        return this.id == other.id; 
    }
    
    /**
     * Génère un code de hachage pour ce compte.
     * * @return Le code de hachage du compte.
     */
    @Override
    public int hashCode() {
        return java.util.Objects.hash(id);
    }

}