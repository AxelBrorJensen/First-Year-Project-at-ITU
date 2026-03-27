**DataStructures:**

Added a new data structure called "KDTree" or "K Dimensional Tree" which contains k orthogal axes or any number of dimensions.
The KDTree is incorperated in the app class, where it is used to return the nearest OsmNode that is also in the roadnetwork.
In practice, the KDTree is given a list of OsmNodes, transformed used in KDNode objects which includes the left, and right nodes as additional parameters.
When building the tree you start with a Root point which starts at the X-axis. The children of the root compares and assigns them to a side of the root.
After that it recursively either compares and inserts each next OsmNode by the Y-axis or the X-axi, creating the following structure

(TODO: Make real sketch of the data structure, this one is pasted from the internet)
![img.png](img.png)
To get the OsmNode closest to the mouse location when pressed, we perform a search inside the Tree. The search recurvsivly descends the "good" side of the Tree,
and during so tracks which node is the best candidate. For each node we conclude the best using euclidean distance squared. After exploring the good side
we check if its possible for the closest point to lie across the split. If so, we also check the "bad" side.


**UI:**

We have added additional elements to the UI aswell as used CSS styles to make it more interesting and colorfull. The current UI looks like this.
![img_1.png](img_1.png)
There are currently three checkbuttons each with a unique function. Show hover label, shows a hover label beside mouse. If Show lat lon is off then it
shows the current hovered heightcurves height and Id. If show lat lon is on then it shows the latitude and longitude of the mouse location.

Show height curves renders the entire HeightCurve map as filled polygon, rather than dashed contours on top of the OsmMap.

The waterlevel slider can be used to increase and decrease the water level. 

The Route button is a toggle button that enters routemode. During routemode the user picks two points on the map, and the program computes a route between the two
OsmNodes. The Clear button next to it clears the drewn route.

Additionally there is a non-writable textbox in the UI. This textbox is used to display relevant text information for the user. For example the waterlevel,
the NodeId's of the two selected nodes for routefinding or displaying if a route is possible.
This terminal can be used for debugging but might make it to the final product because of its utility and value.

**FINDING HEIGHTCURVES**

To find the relevant heightcurve, at the position of the cursor a new method has been added to HcRenderer right now called getCurveOnCoordinate. 
The method is a recursive method called from app with sea as the root heightcurve. The first the method checks is whether it is the point from the mouse coordinates
is in the current heightcurves polygon. Afterwards it checks for every child of the heightcurve, whether the point is inside the childs polygon.
From here it recursively checks all relevant children until the deepest layer heightcurve in the tree is reached. When the deepest is found it backtracks all the way to the root, returning the heightcurve that is deepest.

**HcParser:**

HcParser now also reads node references and stores them in the relevant heightcurve.