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
    
    private Map<Integer, VoronoiSite> filteredSites;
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
        final VoronoiGenerator voronoiGenerator = new VoronoiGenerator(sites.values(), triangles, corner, size);
        for (VoronoiSite site: sites.values()) {
            site.setCell(new VoronoiCell(site, voronoiGenerator.getPolygons().get(site)));
        }
        associateTouristsToSites();
    }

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
     * Associates tourists to the correct sites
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
     * <p>id,x,y,name,maxCapacity,managerId</p>
     * @param path File path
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

    public int getRandomTouristCount() {
        return randomTouristCount;
    }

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

    public void addTourist(Tourist tourist) {
        tourists.put(tourist.getId(), new TouristPoint(tourist.getId(), getRandomX(), getRandomY()));
        associateTouristToSite(tourist.getId());
    }

    public void addTourists(Collection<Tourist> tourists) {
        for (Tourist tourist: tourists) {
            addTourist(tourist);
        }
    }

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
     * @param newX new x coordinate of the site
     * @param newY new y coordinate of the site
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

    public Map<Integer, VoronoiSite> getFilteredSites() {
        return filteredSites;
    }
    
    /**
     * Returns the tourists points in the map
     * @return tourist points in the map
     */
    public Collection<TouristPoint> getTourists() { 
    	return tourists.values(); 
    }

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

    public double getOccupancyForCell(int siteId) {
        return getTouristCountForCell(siteId) / getSites().get(siteId).getMaxCapacity();
    }

    public double getTriangleImbalance(DelaunayTriangle triangle) {
        double v1 = getOccupancyForCell(triangle.getP1().getId());
        double v2 = getOccupancyForCell(triangle.getP2().getId());
        double v3 = getOccupancyForCell(triangle.getP3().getId());
        double m = (v1 + v2 + v3) / 3.;
        return Math.sqrt(
            ((v1-m)*(v1-m) + (v2-m)*(v2-m) + (v3-m)*(v3-m)) / 3.
        );
    }

    public ManagerType getManagerTypeForSite(int siteId, UserDatabase db) {
        int managerId = getSites().get(siteId).getManagerId();
        if (db.getManagerMap().containsKey(managerId)) {
            return db.getManagerMap().get(managerId).getType();
        }
        else return ManagerType.ANY;
    }
    
    public void setFilters(CrowdOption crowdFilter, ManagerType siteTypeFilter, PriceOption priceFilter, UserDatabase db) {
        this.crowdFilter = crowdFilter;
        this.siteTypeFilter = siteTypeFilter;
        this.priceFilter = priceFilter;
        calculateFilteredDV(db);
    }

    public void resetFilters() {
        crowdFilter = CrowdOption.ANY;
        siteTypeFilter = ManagerType.ANY;
        priceFilter = PriceOption.ANY;
        filteredSites = sites;
        filteredTriangles = triangles;
    }
    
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

    private double getRandomX() {
        return corner.getX() + Math.random() * size.getX();
    }

    private double getRandomY() {
        return corner.getY() + Math.random() * size.getY();
    }

    public boolean inBounds(Point point) {
        return point.getX() >= getMinX() && point.getX() <= getMaxX()
            && point.getY() >= getMinY() && point.getY() <= getMaxY();
    }
}