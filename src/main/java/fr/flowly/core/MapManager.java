package fr.flowly.core;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import fr.flowly.geometry.*;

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
    private List<TouristPoint> tourists;
    /**
     * Delaunay triangulation of the map
     */
    private List<DelaunayTriangle> triangles;
    
    /**
     * Cache of the number of tourists for each cell
     */
    private final Map<Integer, Integer> touristCountCache;

    /**
     * Bottom left corner of the map
     */
    private final Point corner;
    /**
     * Size of the map
     */
    private final Point size;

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
        this.tourists = new ArrayList<>();
        this.triangles = new ArrayList<>();
        this.touristCountCache = new HashMap<>();
        this.corner = corner;
        this.size = size;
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
    public void calculateDelaunayAndVoronoi() {
        DelaunayBWGen delaunayGenerator = new DelaunayBWGen(sites.values());
        triangles = delaunayGenerator.getTriangles();
        VoronoiGenerator voronoiGenerator = new VoronoiGenerator(sites.values(), triangles, corner, size);
        for (VoronoiSite site: sites.values()) {
            site.setCell(new VoronoiCell(site, voronoiGenerator.getPolygons().get(site)));
        }
        associateTouristsToSites();
    }

    /**
     * Associates tourists to the correct sites
     */
    public void associateTouristsToSites() {
        for (TouristPoint t : tourists) {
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
        
        String[] categoriesDefault = {"LOCAL CRAFTS", "MUSEUM", "MONUMENT"};

        for (String line: lines.subList(1, lines.size())) {
            String[] splits = line.split(",");
            try {
                int id = Integer.parseInt(splits[0]);
                double x = Double.parseDouble(splits[1]);
                double y = Double.parseDouble(splits[2]);
                String name = splits[3];
                int maxCapacity = Integer.parseInt(splits[4]);
                int managerId = Integer.parseInt(splits[5]);
                
                String category;
                boolean isFree;
                
                if(splits.length >= 8) {
                	category = splits[6].trim().toUpperCase();
                	isFree = Boolean.parseBoolean(splits[7].trim());
                } else {
                	category = categoriesDefault[id % categoriesDefault.length];
                	isFree = (id % 2 == 0);
                }
                
                getSites().put(id, new VoronoiSite (
                		id,
                		name,
                		x,
                		y,
                		maxCapacity,
                		managerId,
                		category,
                		isFree
                	));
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
            double randomX = corner.getX() + Math.random() * size.getX();
            double randomY = corner.getY() + Math.random() * size.getY();
            int nextId = tourists.size() + 1;
            tourists.add(new TouristPoint(nextId, randomX, randomY));
        }
        associateTouristsToSites(); 
    }

    /**
     * Adds a site to the map
     * @param site site to add
     */
    public void addSite(VoronoiSite site) {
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
        if (getSites().containsKey(siteId)) {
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
     * Returns the tourists points in the map
     * @return tourist points in the map
     */
    public List<TouristPoint> getTourists() { 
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
    
    
    public boolean isSiteMatchingFilters(VoronoiSite site, String foulePref, String interetPref, String prixPref, double maxDist) {
    	
    	if (!interetPref.equals("ANY") && site.getCategory() != null) {
    		if (!site.getCategory().trim().equalsIgnoreCase(interetPref.trim())){
    			return false;
    			
    		}
    		return false;
    	}
    	
    	if (!prixPref.equals("ANY")) {
    		boolean wantFree = prixPref.equalsIgnoreCase("FREE");
    		if (site.isFree() !=wantFree) {
    			return false;
    		}
    	}
    	
    	if(!foulePref.equals("ANY")) {
    		int currentTourists = getTouristCountForCell(site.getId());
    		double ratio = (double) currentTourists / site.getMaxCapacity();
    		
    		if (foulePref.equalsIgnoreCase("CALM") && ratio > 0.35) return false;
    		if (foulePref.equalsIgnoreCase("NORMAL") && (ratio <= 0.35 || ratio > 0.75)) return false;
    		if (foulePref.equalsIgnoreCase("CROWDED") && ratio <= 0.75) return false;
    	}
    	
    	Point kyotoCenter = new Point(135.7681, 35.0116);
    	double distanceMeters = site.distance(kyotoCenter) * 111000;
    	
    	if(distanceMeters > (maxDist * 25)) {
    		return false; 
    	}
    	
    	return true;
    }
    
    
    
    
    
}