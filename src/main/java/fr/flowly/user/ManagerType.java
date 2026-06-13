package fr.flowly.user;

/**
 * Enumeration defining the different organization or entity types
 * Manager type also defines site type
 */
public enum ManagerType {
    /**
     * Manager from the municipality or another public body
     */
    MUNICIPALITY,
    /**
     * Merchant
     */
    MERCHANTS,
    /**
     * Manager for recreational places
     */
    RECREATION,
    /**
     * Manager for cultural places
     */
    CULTURAL,
    /**
     * Any (default for filter)
     */
    ANY
}
