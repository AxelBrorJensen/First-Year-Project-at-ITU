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
