package fr.flowly.user;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public abstract class Account {
	
	private static final Argon2PasswordEncoder HASH = new Argon2PasswordEncoder(16, 32, 1, 60000, 5);
	
    protected int id;
    protected String username;
    protected String pwd; 
    protected String email;
    
    public Account() { }
   
    public Account(int id, String username, String pwd, String email){
    	this.id = id;
        this.username = username;
        setPwd(pwd);
        this.email = email;
    }
    
    public void viewMap() { }

    public void SearchPoints(String name) { System.out.println("recherche" + name + "...");}
    
    public int getId() { return id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username=username;}
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public void setPwd(String pwd){ 
    	if(!validPwd(pwd)) {throw new RuntimeException("Mot de passe invalide !");}
    	this.pwd = HASH.encode(pwd); 
    }
    
    public boolean login(String username, String pwd) {
    	return this.username.equalsIgnoreCase(username) && HASH.matches(pwd, this.pwd);
    }
    
    public void logout() { System.out.println(username + " déconnection"); }
        
    public boolean validPwd(String password) {
    	/*Un mdp doit contenir au moins une fois un chiffre,une lettre minuscule,une lettre majuscule, 
    	 *un caractère spécial, aucun espace blanc n’est autorisé et au moins 8 caractères
    	 */
    	String pattern = "^.*(?=.{8,})(?=..*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).*$";
    	return password.matches(pattern);
    }
    
    public void changePwd(String oldPwd, String newPwd) throws Exception {
        //On vérifie l'ancien mot de passe
        if(!HASH.matches(oldPwd, this.pwd)) {
            throw new Exception("L'ancien mot de passe est incorrect !");
        }
        //On vérifie les critères du nouveau mot de passe
        if (!validPwd(newPwd)){
            throw new IllegalArgumentException("Le nouveau mot de passe doit respecter tous les critères !");
        }	
        setPwd(newPwd);
        System.out.println("Mot de passe modifié avec succès !");
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Account other = (Account) obj;
        return this.id == other.id; 
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id);
    }

}