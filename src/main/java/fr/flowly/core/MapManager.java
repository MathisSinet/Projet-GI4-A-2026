package fr.flowly.core;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import fr.flowly.geometry.*;
import fr.flowly.user.ManagerType;
import fr.flowly.user.Tourist;
import fr.flowly.user.UserDatabase;

/**
 * Class that manages the map
 */
public class MapManager {
    /**
     * Voronoi (tourist) sites of the map
     */
    private final Map<Integer, VoronoiSite> sites;
    /**
     * Tourists (user points) in the map
     */
    private final Map<Integer, TouristPoint> tourists;
    /**
     * Delaunay triangulation of the map
     */
    private List<DelaunayTriangle> triangles;
    
    /**
     * Voronoi sites of the map filtered based on user's preferences
     */
    private Map<Integer, VoronoiSite> filteredSites;
    /**
     * Delaunay triangulation of the map with sites filtered based on user's preferences
     */
    private List<DelaunayTriangle> filteredTriangles;

    /**
     * Cache of the number of tourists for each cell
     */
    private final Map<Integer, Integer> touristCountCache;

    /**
     * Crowd filter
     */
    private CrowdOption crowdFilter;
    /**
     * Site type filter
     */
    private ManagerType siteTypeFilter;
    /**
     * Price filter
     */
    private PriceOption priceFilter;

    /**
     * Bottom left corner of the map
     */
    private final Point corner;
    /**
     * Size of the map
     */
    private final Point size;

    /**
     * Number of tourists generated randomly present in the map
     */
    private int randomTouristCount;

    /**
     * Returns the bottom left corner of the map
     * @return bottom left corner of the map
     */
    public Point getCorner() {
        return corner;
    }

    /**
     * Returns the size of the map as a vector
     * @return size of the map
     */
    public Point getSize() {
        return size;
    }

    /**
     * Creates a new instance of the map manager
     * @param corner bottom left corner of the map
     * @param size size of the map
     */
    public MapManager(Point corner, Point size) {
        this.sites = new HashMap<>();
        this.tourists = new HashMap<>();
        this.triangles = new ArrayList<>();
        this.touristCountCache = new HashMap<>();
        this.filteredSites = sites;
        this.filteredTriangles = triangles;
        this.corner = corner;
        this.size = size;
        this.crowdFilter = CrowdOption.ANY;
        this.siteTypeFilter = ManagerType.ANY;
        this.priceFilter = PriceOption.ANY;
        this.randomTouristCount = 0;
    }

    /**
     * Invalidates the tourist count cache
     */
    private void invalidateTouristCountCache() {
        touristCountCache.clear();
    }

    /**
     * Recomputes the Delaunay-Voronoi diagrams
     */
    private void calculateDelaunayAndVoronoi() {
        final DelaunayBWGen delaunayGenerator = new DelaunayBWGen(sites.values());
        triangles = delaunayGenerator.getTriangles();
        filteredTriangles = triangles;
        final VoronoiGenerator voronoiGenerator = new VoronoiGenerator(sites.values(), triangles, corner, size);
        for (VoronoiSite site: sites.values()) {
            site.setCell(new VoronoiCell(site, voronoiGenerator.getPolygons().get(site)));
        }
        associateTouristsToSites();
    }

    /**
     * Computes the filtered sites based on the filters and the Delaunay-Voronoi diagram for them
     * @param db User database (for Manager types)
     */
    private void calculateFilteredDV(UserDatabase db) {
        filteredSites = new HashMap<>();
        for (Integer siteId: sites.keySet()) {
            VoronoiSite site = sites.get(siteId);
            if (isSiteMatchingFilters(site, db)) {
                filteredSites.put(siteId, site.clone());
            }
        }

        final DelaunayBWGen delaunayGenerator = new DelaunayBWGen(filteredSites.values());
        filteredTriangles = delaunayGenerator.getTriangles();
        final VoronoiGenerator voronoiGenerator = new VoronoiGenerator(filteredSites.values(), filteredTriangles, corner, size);
        for (VoronoiSite site: filteredSites.values()) {
            site.setCell(new VoronoiCell(site, voronoiGenerator.getPolygons().get(site)));
        }
    }

    /**
     * Associates a tourist to its closest site
     * @param touristId id of the tourist
     */
    private void associateTouristToSite(int touristId) {
        if (tourists.containsKey(touristId)) {
            TouristPoint t = tourists.get(touristId);
            VoronoiSite closest = null;
            double minDistance = Double.MAX_VALUE;
            
            for (VoronoiSite s : sites.values()) {

                double dist = t.distance(s);
                if (dist < minDistance) {
                    minDistance = dist;
                    closest = s;
                }
            }
            t.setClosestSite(closest);
        }   
    }

    /**
     * Associates tourists to their closest sites
     */
    private void associateTouristsToSites() {
        for (TouristPoint t : tourists.values()) {
            VoronoiSite closest = null;
            double minDistance = Double.MAX_VALUE;
            
            for (VoronoiSite s : sites.values()) {

                double dist = t.distance(s);
                if (dist < minDistance) {
                    minDistance = dist;
                    closest = s;
                }
            }
            t.setClosestSite(closest);
        }
        invalidateTouristCountCache();
    }

    /**
     * Imports tourists in bulk from a CSV file
     * CSV file format should be:
     * <p>id,x,y,name,maxCapacity,managerId,isFree</p>
     * <p>isFree is optional, 1 if free, defaults to false</p>
     * @param path csv file path
     * @throws java.io.IOException if an error occurs when opening the file
     */
    public void bulkImportSites(String path) throws java.io.IOException {
        List<String> lines = Files.readAllLines(Paths.get(path));

        for (String line: lines.subList(1, lines.size())) {
            String[] splits = line.split(",");
            try {
                int id = Integer.parseInt(splits[0]);
                double x = Double.parseDouble(splits[1]);
                double y = Double.parseDouble(splits[2]);
                String name = splits[3];
                int maxCapacity = Integer.parseInt(splits[4]);
                int managerId = Integer.parseInt(splits[5]);
                boolean isFree = splits.length >= 7 
                    ? "1".equals(splits[6])
                    : false;

                VoronoiSite site = new VoronoiSite (
                    id,
                    name,
                    x,
                    y,
                    maxCapacity,
                    managerId,
                    isFree
                );
                
                if (inBounds(site)) {
                    getSites().put(id, site);
                }
            }
            
            catch (ArrayIndexOutOfBoundsException e) {
                System.err.println("Could not parse line: " + line);
                continue;
            }
            catch (NumberFormatException e) {
                System.err.println("Could not parse line: " + line);
                continue;
            }
        }

        calculateDelaunayAndVoronoi();
    }

    /**
     * Adds random tourists to the map for testing purposes
     * @param quantity number of tourists to add
     */
    public void addRandomTourists(int quantity) {
        for (int i = 0; i < quantity; i++) {
            int nextId =  - randomTouristCount - i - 1;
            tourists.put(nextId, new TouristPoint(nextId, getRandomX(), getRandomY()));
        }
        randomTouristCount += quantity;
        associateTouristsToSites(); 
    }

    /**
     * Returns the count of randomly added tourists in the map
     * @return the count of randomly added tourists in the map
     */
    public int getRandomTouristCount() {
        return randomTouristCount;
    }

    /**
     * Sets the number of randomly added tourists of the map
     * @param count new number of randomly added tourists
     */
    public void setRandomTouristCount(int count) {
        count = Math.max(count, 0);
        if (count < randomTouristCount) {
            for (int i = count + 1; i <= randomTouristCount; i++) {
                tourists.remove(-i);
            }
            randomTouristCount = count;
            associateTouristsToSites();
        }
        if (count > randomTouristCount) {
            addRandomTourists(count - randomTouristCount);
        }
    }

    /**
     * Adds a tourist to the map
     * @param tourist tourist to add to the map
     */
    public void addTourist(Tourist tourist) {
        tourists.put(tourist.getId(), new TouristPoint(tourist.getId(), getRandomX(), getRandomY()));
        associateTouristToSite(tourist.getId());
    }

    /**
     * Adds tourists to the map
     * @param tourists tourists to add to the map
     */
    public void addTourists(Collection<Tourist> tourists) {
        for (Tourist tourist: tourists) {
            addTourist(tourist);
        }
    }

    /**
     * Moves a tourist
     * @param id id of the tourist
     * @param newX new x coordinate (longitude) of the tourist
     * @param newY new y coordinate (latitude) of the tourist
     */
    public void moveTourist(int id, double newX, double newY) {
        if (tourists.containsKey(id)) {
            TouristPoint t = tourists.get(id);
            t.setX(newX);
            t.setY(newY);
            associateTouristToSite(id);
        }
    }

    /**
     * Adds a site to the map
     * @param site site to add
     */
    public void addSite(VoronoiSite site) {
        if (!inBounds(site)) return;
        this.sites.put(site.getId(), site);
        calculateDelaunayAndVoronoi();
    }

    /**
     * Removes a site from the map
     * @param siteId id of the site to remove
     */
    public void removeSite(int siteId) {
        getSites().remove(siteId);
        calculateDelaunayAndVoronoi();
    }

    /**
     * Moves a site (technical requirement)
     * @param siteId id of the site to move
     * @param newX new x coordinate (longitude) of the site
     * @param newY new y coordinate (latitude) of the site
     */
    public void moveSite(int siteId, double newX, double newY) {
        if (getSites().containsKey(siteId) && inBounds(new Point(newX, newY))) {
            VoronoiSite s = getSites().get(siteId);
            s.setX(newX);
            s.setY(newY);
            calculateDelaunayAndVoronoi();
        }
    }


    /**
     * Returns the map of Voronoi sites of the map, indexed by id
     * @return map of Voronoi sites of the map
     */
    public Map<Integer, VoronoiSite> getSites() { 
    	return sites; 
    }

    /**
     * Returns the map of filtered Voronoi sites of the map, indexed by id
     * @return map of filtered Voronoi sites of the map
     */
    public Map<Integer, VoronoiSite> getFilteredSites() {
        return filteredSites;
    }
    
    /**
     * Returns the tourist points in the map
     * @return tourist points in the map
     */
    public Collection<TouristPoint> getTourists() { 
    	return tourists.values(); 
    }

    /**
     * Returns the map of tourist points in the map, indexed by id
     * @return the map of tourist points in the map
     */
    public Map<Integer, TouristPoint> getTouristMap() {
        return tourists;
    }
    
    /**
     * Returns the Delaunay triangles of the map
     * @return Delaunay triangles of the map
     */
    public List<DelaunayTriangle> getTriangles() { 
    	return triangles; 
    }

    /**
     * Returns the filtered Delaunay triangles of the map
     * @return the filtered Delaunay triangles of the map
     */
    public List<DelaunayTriangle> getFilteredTriangles() {
    	return filteredTriangles; 
    }

    /**
     * Minimum x coordinate of the map
     * @return the minimum x coordinate of the map
     */
    public double getMinX() {
        return corner.getX();
    }

    /**
     * Maximum x coordinate of the map
     * @return the maximum x coordinate of the map
     */
    public double getMaxX() {
        return getMinX() + size.getX();
    }

    /**
     * Minimum y coordinate of the map
     * @return the minimum y coordinate of the map
     */
    public double getMinY() {
        return corner.getY();
    }

    /**
     * Maximum y coordinate of the map
     * @return the maximum y coordinate of the map
     */
    public double getMaxY() {
        return getMinY() + size.getY();
    }

    /**
     * Returns the number of tourists in the cell of the site with the given id
     * @param siteId id of the site
     * @return number of tourists in the cell
     */
    public int getTouristCountForCell(int siteId) {
        if (!sites.containsKey(siteId)) {
            return 0;
        }
        if (!touristCountCache.containsKey(siteId)) {
            touristCountCache.put(siteId, sites.get(siteId).getCell().getTouristCount(getTourists()));
        }
        return touristCountCache.get(siteId);
    }

    /**
     * Returns the occupancy for the cell with the given site id.
     * Occupancy is a positive number, ratio between the number of tourists in the cell
     * and the cell's capacity
     * @param siteId id of the site
     * @return occupancy of the cell
     */
    public double getOccupancyForCell(int siteId) {
        return getTouristCountForCell(siteId) / getSites().get(siteId).getMaxCapacity();
    }

    /**
     * Returns the imbalance of a Delaunay triangle.
     * It is defined here as the standard deviation of the occupancy of each vertex
     * @param triangle Delaunay triangle
     * @return imbalance of the triangle
     */
    public double getTriangleImbalance(DelaunayTriangle triangle) {
        double v1 = getOccupancyForCell(triangle.getP1().getId());
        double v2 = getOccupancyForCell(triangle.getP2().getId());
        double v3 = getOccupancyForCell(triangle.getP3().getId());
        double m = (v1 + v2 + v3) / 3.;
        return Math.sqrt(
            ((v1-m)*(v1-m) + (v2-m)*(v2-m) + (v3-m)*(v3-m)) / 3.
        );
    }

    /**
     * Returns the manager type of the given site
     * @param siteId id of the site
     * @param db User database
     * @return the manager type of the given site, or ManagerType.ANY if it cannot be determined
     */
    public ManagerType getManagerTypeForSite(int siteId, UserDatabase db) {
        int managerId = getSites().get(siteId).getManagerId();
        if (db.getManagerMap().containsKey(managerId)) {
            return db.getManagerMap().get(managerId).getType();
        }
        else return ManagerType.ANY;
    }
    
    /**
     * Sets the filters
     * @param crowdFilter crowd filter
     * @param siteTypeFilter site type filter
     * @param priceFilter price filter
     * @param db user database
     */
    public void setFilters(CrowdOption crowdFilter, ManagerType siteTypeFilter, PriceOption priceFilter, UserDatabase db) {
        this.crowdFilter = crowdFilter;
        this.siteTypeFilter = siteTypeFilter;
        this.priceFilter = priceFilter;
        calculateFilteredDV(db);
    }

    /**
     * Resets the filters
     */
    public void resetFilters() {
        crowdFilter = CrowdOption.ANY;
        siteTypeFilter = ManagerType.ANY;
        priceFilter = PriceOption.ANY;
        filteredSites = sites;
        filteredTriangles = triangles;
    }
    
    /**
     * Returns true if the given site matches the filters currently in use
     * @param site Voronoi site
     * @param db user database
     * @return true if the given site matches the filters
     */
    private boolean isSiteMatchingFilters(VoronoiSite site, UserDatabase db) {
    	if (crowdFilter != CrowdOption.ANY) {
            final double occupancy = getOccupancyForCell(site.getId());
            if (
                crowdFilter == CrowdOption.CALM && occupancy >= 0.5
                || crowdFilter == CrowdOption.NORMAL && (occupancy < 0.5 || occupancy >= 0.8)
                || crowdFilter == CrowdOption.CROWDED && occupancy < 0.8
            ) {
                return false;
            }
        }

        if (priceFilter == PriceOption.FREE && !site.isSiteFree()) {
            return false;
        }

        if (siteTypeFilter != ManagerType.ANY && getManagerTypeForSite(site.getId(), db) != siteTypeFilter) {
            return false;
        }
    	
    	return true;
    }

    /**
     * Returns a random x coordinate inside the map
     * @return a random x coordinate inside the map
     */
    private double getRandomX() {
        return corner.getX() + Math.random() * size.getX();
    }

    /**
     * Returns a random y coordinate inside the map
     * @return a random y coordinate inside the map
     */
    private double getRandomY() {
        return corner.getY() + Math.random() * size.getY();
    }

    /**
     * Returns true if the given point is inside the bounds of the map
     * @param point point to test
     * @return true if the point is in bounds
     */
    public boolean inBounds(Point point) {
        return point.getX() >= getMinX() && point.getX() <= getMaxX()
            && point.getY() >= getMinY() && point.getY() <= getMaxY();
    }
}