# Group No. 2 - README

This program was developed as part of the course **First Year Project: Navigating Map of Denmark under Changing Sea Levels** in Spring 2026.

The application is an interactive map program showing selected Danish islands, including Bornholm, Tunø, and Samsø. It allows users to explore how changing sea levels affect the landscape and routefinding.

## Features

- Interactive map of selected Danish islands
- Adjustable sea level
- Routefinding between locations
- Routefinding under changing sea levels
- Hover labels showing location data, including latitude, longitude, and height
- Dropdown menu for selecting different maps
- Option to display the map using height curve (`.hc`) data
- Query window settings
- Option to remove contour lines
- Resizable application window
- Visualization of data structures, including KDTree and QuadTree

## How to Run the Program

The project can be run through IntelliJ by running the `Main` class.

By default, the program starts with the Bornholm map.

Alternatively, it can be run from the terminal using Maven:

```bash
mvn exec:java -Dexec.mainClass="dk.itu.Main"
```

## Basic Usage
1. Start the application.
2. Select a map from the dropdown menu.
3. Adjust the sea level using the sea level control.
4. Click on the map to choose route points.
5. Use the routefinding feature to calculate a route.
6. Enable or disable visual options such as contour lines, height curves, KDTree, and QuadTree visualization.

## Technologies Used
- Java
- Maven
- IntelliJ IDEA
