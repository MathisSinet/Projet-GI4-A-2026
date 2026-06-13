/**
 * This file resets the user database and creates a test user population.
 * It does not modify users.json directly, it uses the normal database API.
 */

package fr.flowly;

import fr.flowly.user.InvalidPasswordException;
import fr.flowly.user.Manager;
import fr.flowly.user.ManagerType;
import fr.flowly.user.Tourist;
import fr.flowly.user.UserDatabase;
import fr.flowly.user.UsernameExistsException;

/**
 * Class to populate the user database
 */
public class PopulateDB {
    /**
     * Main entry point of the database population script
     * @param args args
     */
    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   FLOWLY TEST DATABASE RESET SCRIPT     ");
        System.out.println("=========================================");

        UserDatabase db = new UserDatabase();
        db.getTourists().clear();
        db.getManagers().clear();
        db.getTouristMap().clear();
        db.getManagerMap().clear();
        db.updateAccount();
        System.out.println("Existing user accounts cleared.");

        try {
            createTourist(db, 1, "tourist1", "Tourist1!A", "tourist1@example.com");
            createTourist(db, 2, "tourist2", "Tourist2!A", "tourist2@example.com");
            createTourist(db, 3, "historyFan", "History1!A", "historyfan@example.com");

            createManager(db, 1, "kyotoCityOffice", "Manager1!A", "manager1@example.com", ManagerType.MUNICIPALITY);
            createManager(db, 2, "gionMarket", "Manager2!A", "manager2@example.com", ManagerType.MERCHANTS);
            createManager(db, 3, "culturalTrust", "Manager3!A", "manager3@example.com", ManagerType.CULTURAL);
            createManager(db, 4, "heritageShrines", "Manager4!A", "manager4@example.com", ManagerType.CULTURAL);
            createManager(db, 5, "urbanMerchants", "Manager5!A", "manager5@example.com", ManagerType.MERCHANTS);
            createManager(db, 6, "shrinePreservation", "Manager6!A", "manager6@example.com", ManagerType.CULTURAL);
            createManager(db, 7, "cityCulture", "Manager7!A", "manager7@example.com", ManagerType.CULTURAL);
            createManager(db, 8, "estateServices", "Manager8!A", "manager8@example.com", ManagerType.RECREATION);
            createManager(db, 9, "templeCommunity", "Manager9!A", "manager9@example.com", ManagerType.MUNICIPALITY);
            createManager(db, 10, "natureRetreats", "Manager10!A", "manager10@example.com", ManagerType.RECREATION);
            createManager(db, 11, "forestLodges", "Manager11!A", "manager11@example.com", ManagerType.RECREATION);
            createManager(db, 12, "shoppingDistrict", "Manager12!A", "manager12@example.com", ManagerType.MERCHANTS);
            createManager(db, 13, "recreationPark", "Manager13!A", "manager13@example.com", ManagerType.RECREATION);
            createManager(db, 14, "mountainResort", "Manager14!A", "manager14@example.com", ManagerType.RECREATION);
            createManager(db, 15, "artsCenter", "Manager15!A", "manager15@example.com", ManagerType.CULTURAL);
            createManager(db, 16, "riverfrontCity", "Manager16!A", "manager16@example.com", ManagerType.MUNICIPALITY);
            createManager(db, 17, "campgroundOps", "Manager17!A", "manager17@example.com", ManagerType.RECREATION);
            createManager(db, 18, "mountainShrine", "Manager18!A", "manager18@example.com", ManagerType.CULTURAL);

            System.out.println("Test users and managers created.");

            int historyTouristId = 3;
            db.addHistoryForTourist(historyTouristId, 1);
            db.addHistoryForTourist(historyTouristId, 3);
            db.addHistoryForTourist(historyTouristId, 5);
            db.addHistoryForTourist(historyTouristId, 10);
            db.addHistoryForTourist(historyTouristId, 15);
            System.out.println("History populated for tourist 'historyFan'.");

        } catch (InvalidPasswordException | UsernameExistsException e) {
            System.err.println("Error while initializing test database: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        System.out.println("=========================================");
        System.out.println("   USER DATABASE RESET AND POPULATION COMPLETE   ");
        System.out.println("=========================================");
        System.out.println("You can now run the application and use the test accounts.");
    }

    private static void createTourist(UserDatabase db, int id, String username, String password, String email)
            throws InvalidPasswordException, UsernameExistsException {
        Tourist tourist = new Tourist(id, username, password, email);
        db.addTourist(tourist);
    }

    private static void createManager(UserDatabase db, int id, String username, String password, String email, ManagerType type)
            throws InvalidPasswordException, UsernameExistsException {
        Manager manager = new Manager(id, username, password, email, type);
        db.addManager(manager);
    }
}
