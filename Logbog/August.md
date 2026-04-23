In this week we have worked a lot on the height curve parser.
The first performance improvement was made by adding a boundary box to the heightcurves.
Because of this we could check hc.getBBox.contains(point) before running pointInPolygon.
This made the HCparsing of Bornholm go from around 30 seconds to 11 seconds.

The second improvement was the adding og Grids. Right now the map is split into a grid of
512x512. Each cell in the grid contains a list of heightCurves whose bounding boxes overlap that cell.
The GridIndex class has a query method, which takes a representative coordinate of a heightcurve
which then computes which cell in the grid that point belongs to. It then returns all other heightcurves stored in that cell.
This enabled us to make a list of candidates and only run our internal for-loop on this candidates list.
This made the HCParsing of Bornholm go from 11 seconds to around 9 seconds.

The third improvement was a better pointInPolygon checker. We added a FastPolygon class. Instead of storing the polygon
as a list of coordinates we can convert it to raw arrays with precomputed math.

Instead of this:
List<Coordinate>
lon, lat
lon, lat
lon, lat

we have this:
double xs[]    // all x-coordinates
double ys[]    // all y-coordinates
double slopes[]
double minY[]
double maxY[]

They are only built once during parsing and then reused.

This allows a fast vertical reject because of minY, maxY.
computation of xIntersect is much faster because of slopes[]
And x's and y's are stored in prebuilt arrays.

This third improvement made the HCParsing of Bornholm go from 9 seconds to 1,5 seconds.
with only the first and third improvement the parsing of Bornholm takes 3 seconds, so the grid is also very helpful. 


17/04
HC relations
To fix the HeightCurve relations we based the parent-child relations to be decided by area size instead of heights. 
Now, when a Heightcurve is enclosed by a larger heightcurve, the current curve will choose the smallest height curve 
that encloses the current heightcurve, instead of basing it on the heights.

Weighted routes
The route calculation now bases the weights of the ways based on the distance divided by the speed limit.
This is done by checking whether the way has a maxspeed tag. If the tag is not null and is DK:urban, maxSpeed is set to
50 kmh, otherwise it is set to the numeric value.
If maxSpeed is null, which is often is, the maxSpeed is set to the defaultspeed of that way-type.

One-way checking
After the weight calculation, we check the ways oneway-tag. 
If the tag=-1, this means that the road can only be driven in the reverse direction of how the nodes are ordered in the
array, so we add an edge from w-v (backwards).
If the tag=yes, the road is oneway can only be driven in the order of the nodes in the array, so we add an edge from
v-w(forwards). 
Otherwise the road is not one-way and we add both edges v-w and w-v. 


Dijkstra algorithm notes-------
Data structures
Three array/structures are maintained
- DistTo[] is an array containing storing the best known travel time from the source node to every node. They are all
initialized to infinity, except for the source which is set to 0. 
- edgeTo[] is an array of Directed edges. It has one edge for each node in the graph. Each slot contains the best edge
used to arrive at the given node. As dijkstra runs, it overwrites slots whenever a better edge is found. 
After the algorithm is run, the reverse of edgeTo[] is the shortest path. 
- pq is a minimum-priority queue of state-objects. This gives us the unvisited node with the lowest current
distance first.

State class-----
A helper class containing a node v and the current distance dist. The compareTo method makes the priority queue order
states by travel time (shortest first).

Main loop----
While there are nodes to process, the state with the shortest travel time is polled from the pq. If the states
travel time is longer than already found, we skip it. Otherwise we relax all outgoing edges from this node. 

Relaxation----
for each outgoing edge v -> w, we check if going through v to w gives a shorter path than currently known. If it does
we update distTo[] with the new, shorter distance. We then add the edge to edgeTo[] so we can use it later. Then
we add a new State for w to the pq with updated distance. 

Path reconstruction---

The edge weight = distance / speedKmh, so distTo[v] represents the fastest traveltime to v.

A* notes -----------------------------------------
Much of A* works in the same way as Dijkstra, but there is a difference in how the algorithm prioritizes which node to
explore next. The difference is in how nodes are extracted from the priority queue.
In the State.compareTo() method, A* uses Double.compareTo(this.dist + this.h, that.dist + that.h).
A* adds an h for the node, which is the heuristic - the Euclidian distance in meters divided by maxSpeedKmh. 

This changes the ordering of the nodes pulled from the PQ - nodes that look more promising (closer to target) gets
pulled from the PQ first. The target will probably be reached with fewer expanded nodes. 