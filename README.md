<h1 align='center'>
  <img src="logo.png" alt="Flowly Logo" width="120"/><br>
  🫧 Flowly 🫧
</h1>

<p align='center'>
  <strong>Your bubble in the chaos in Kyoto.</strong>
</p>

<p align='center'>
  <a>
    <img alt="Windows" src="https://img.shields.io/badge/Windows-0078D4?style=for-the-badge&logo=windows&logoColor=white">
    <img alt="LINUX" src="https://img.shields.io/badge/Ubuntu--Linux-E95420?style=for-the-badge&logo=ubuntu&logoColor=white">
    <img alt="Java" src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">  
    <img alt="JavaFX" src="https://img.shields.io/badge/JavaFX-%23FF0000.svg?style=for-the-badge&logo=java&logoColor=white">    
    <img alt="Gluon" src="https://img.shields.io/badge/Gluon_Maps-243A5E?style=for-the-badge&logo=googlemaps&logoColor=white">
    <img alt="Maven" src="https://img.shields.io/badge/Apache_Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white">    
  </a>
</p>

---

## 🌟 What is Flowly?

Kyoto is beautiful, but its most iconic temples are suffocating under mass tourism. **Flowly** is a real-time eco-smart platform built to solve this exact problem. Designed as an interactive urban supervisor, Flowly bridges the gap between frustrated travelers looking for peace and local city managers trying to preserve their neighborhoods.

By modeling the city using a dual framework of mathematical **Voronoi cells and Delaunay triangulations**, **Flowly** transforms raw geographic data and interconnected site networks into dynamic, color-coded live capacity bubbles. It gives tourists the power to bypass overcrowded traps while providing merchants and municipal supervisors with tools to monitor live safety thresholds and balance the city’s eco-system.

---

## ✨ Core Features

### 🗺️ Dynamic Voronoi Heatmaps
No more guessing if the Golden Pavilion is packed. Flowly computes real-time tourist density using Gluon Maps:
* 🟢 **Green (Safe)**: Open spaces, breathe easy. (Occupancy < 50%)
* 🟠 **Orange (Warning)**: Getting crowded. Consider checking out local hidden gems instead! (Occupancy 50% - 79%)
* 🔴 **Red (Critical)**: Maximum capacity reached. (80%+)

### 👤 Dual-Profile Architecture
* **For Tourists**: Sign up or not to look up locations via the smart search bar, track your personal travel history, and save your favorite peaceful spots.
* **For Shop & Site Managers**: Register your business, monitor live local traffic metrics, update your address/category, and set safety thresholds to protect your site.

### 🎨 Intuitive & Responsive UI
Built completely combining native **JavaFX with Gluon Maps** for smooth map embedding and responsive layouts. Includes interactive hover popups, dynamic error flash triggers for missing search queries, and a streamlined UX to jump between authentication screens and map views seamlessly.

---
## 📱 Application Interface

Flowly is split into three main tabs accessible from the bottom navigation bar:

### 🏠 Home View (`map_city.fxml`)
The center core of Flowly. Features an interactive **Gluon Map view overlayed with dynamic Voronoi heat cells**. You can zoom, pan around Kyoto, hover over bubbles to view a real-time metrics popup, and use the smart search engine to center directly on specific coordinates.

### 🌍 Explore View (`explore.fxml`)
The custom destination engine. Don't know where to go? Use the **advanced filtration settings** to narrow down your next stop by capacity, region, or attraction type. It will display the perfect uncrowded spot matching your exact filters so you can avoid long tourist lines.

### 🔑 User Profile View (`user_profile.fxml`)
Your personalized dashboard. Review your **entire travel history** to look back at previously consulted spots. You can also monitor your personal favorite locations, custom preferences, and manage account session data on the fly.

---
## 🛠️ Quick Start

Ready to run the simulation? Follow these simple steps.

### Prerequisites
Make sure your machine has a Java Development Kit (JDK 17 or higher) and Maven installed.

### 1. Clone & Navigate
```bash
git clone [https://github.com/MathisSinet/Projet-GI4-A-2026.git](https://github.com/MathisSinet/Projet-GI4-A-2026.git)
cd Projet-GI4-A-2026
```

### 2. Compile
```bash
mvn clean compile
```
### 3. Lauch the Flowly App
```bash
mvn clean javafx:run (On restricted environments, you can run ./mvnw clean javafx:run instead)
```
## 👥 Meet the Team

Made with ❤️, 🫧 and clean code in Cergy-Pontoise, France.

<a href="https://github.com/MathisSinet/Projet-GI4-A-2026/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=FLG95/Projet-GI4-A-2026" alt="View Team Members"/>
</a>
