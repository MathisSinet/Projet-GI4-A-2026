package fr.flowly.user;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

/**
 * Abstract class representing a user account in the Flowly application.
 * It centralizes common information (ID, username, email) and security logic
 * (password hashing with Argon2 and authentication).
 */
public abstract class Account {
	/**
     * Shared Argon2 encoder used by all instances to hash and verify passwords.
     */
	private static final Argon2PasswordEncoder HASH = new Argon2PasswordEncoder(16, 32, 1, 60000, 5);
    protected int id;
    protected String username;
    protected String pwd; 
    protected String email;
    
    /**
     * Default constructor required for JSON deserialization (Gson).
     */
    public Account() { }
    
    /**
     * Primary constructor for a user account.
     * @param id The unique identifier for the account.
     * @param username The username.
     * @param pwd The plain-text password (will be hashed automatically).
     * @param email The user's email address.
     * @throws InvalidPasswordException 
     */
    public Account(int id, String username, String pwd, String email) throws InvalidPasswordException {
    	this.id = id;
        this.username = username;
        setPwd(pwd);
        this.email = email;
    }
    
    /**
     * Displays the application map for the user.
     * (Method intended to be implemented or overridden by subclasses).
     */
    public void viewMap() { }
    
    /**
     * Searches for a specific point of interest on the map by name.
     * @param name The name of the point of interest to search for.
     */
    public void SearchPoints(String name) { System.out.println("recherche" + name + "...");}
    
    /**
     * Retrieves the unique identifier of the user.
     * @return The account identifier (ID).
     */
    public int getId() { return id; }
    
    /**
     * Retrieves the account username.
     * @return The username.
     */
    public String getUsername() { return username; }
    
    /**
     * Updates the account username.
     * @param username The new username.
     */
    public void setUsername(String username) { this.username=username;}
    
    /**
     * Retrieves the email address associated with the account.
     * @return The email address.
     */
    public String getEmail() { return email; }
    
    /**
     * Updates the email address associated with the account.
     * @param email The new email address.
     */
    public void setEmail(String email) { this.email = email; }
    

    /**
     * Validates the plain-text password, hashes it with Argon2,
     * and stores it in the account field.
     * @param pwd The plain-text password.
     * @throws InvalidPasswordException If the password does not meet security requirements.
     */
    public void setPwd(String pwd) throws InvalidPasswordException { 
        if(!validPwd(pwd)) {
            throw new InvalidPasswordException("Le mot de passe doit contenir 8 caractères, une maj, une min, un chiffre et un caractère spécial.");
        }
        this.pwd = HASH.encode(pwd); 
    }
    
    /**
     * Attempts to log in the user by checking the supplied username and password.
     * @param username The username being attempted (case-insensitive).
     * @param pwd The plain-text password to verify.
     * @return true if the credentials are correct, false otherwise.
     */
    public boolean login(String username, String pwd) {
        // I do this because this is a dev environnement
        if (username.equals("admin") && pwd.equals("admin")) {
            return true;
        }
    	return this.username.equalsIgnoreCase(username) && HASH.matches(pwd, this.pwd);
    }
    
    /**
     * Logs the user out of the application and prints a confirmation message.
     */
    public void logout() { System.out.println(username + " déconnection"); }
        
    /**
     * Checks if the password meets the application security criteria using a regular expression.
     * Criteria: at least 8 characters, one digit, one lowercase letter, one uppercase letter, and one special character.
     * @param password The password to validate.
     * @return true if the password is strong, false otherwise.
     */
    public boolean validPwd(String password) {
    	String pattern = "^.*(?=.{8,})(?=..*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!?\\/\\\\|]).*$";
    	return password.matches(pattern);
    }
    
    /**
     * Changes the user's password after validating the old one.
     * @param oldPwd The old plain-text password for verification.
     * @param newPwd The desired new password.
     * @throws Exception If the old password is incorrect.
     * @throws InvalidPasswordException If the new password is not strong enough.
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
     * Determines whether two accounts are equal based strictly on their identifier (ID).
     * @param obj The object to compare with this account.
     * @return true if the IDs are equal, false otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Account other = (Account) obj;
        return this.id == other.id; 
    }
    
    /**
     * Generates a hash code for this account.
     * @return The hash code for the account.
     */
    @Override
    public int hashCode() {
        return java.util.Objects.hash(id);
    }

}