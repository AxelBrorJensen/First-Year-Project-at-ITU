Dagbog
Uge 0
I denne uge startede vi på del 1 af vores “Code of conduct”.
Vi brugte skabelonen der var givet til os. Der var fokus på mødetider, vores ambitionsniveau, hvor hårdt vi vil arbejde, og så hvad planen er for de første to uger.
Dagbogen blev skrevet i overleaf.

Uge 1

Vi havde et TA møde der handlede om gruppens samarbejde med Ta’en- Det vil sige hvad han regnede med at kunne hjælpe med, hvad vi kunne spørge ham om, og så nogle råd til hvordan vi kunne starte på vores projektforløb. Gruppen brugte ikke alt del allokerede tid, da der ikke var så mange spørgsmål, og stor enighed om hvad de næste opgaver skulle være.

Vi afsluttede og afleverede vores  “Code of conduct”. Det der manglede var del 2 som handlede om vores samarbejde med vores TA, og om hvor og hvordan vi ville mødes.

Gruppen fik styr på vores git repository, så vi kunne dele filerne rundt til alle medlemmerne.
Der var nogle problemer til at starte med, angående synlige filer, når repositoryet blev cloned, men de blev løst. Vi bruger template filerne til hvordan hele vores program starter med at være opbygget, og så kan vi selv bygge videre på det.


Uge 2

General:
In this week we divided the group so that each group member had a part they were responsible for. Such as Benchmarking/Testing, Parsing and Rendering etc. We also decided to host a meeting online every Tuesday where we could discuss problems we had and also to share each other's code and see our progress.
We focused on starting with getting our Parsers to work. We got the OsmParser running fairly quickly, which led to us being able to test and benchmark it. From there we proceeded to make a renderer which could process the data from the parsing-class and handle it. At the end of the week we got the map running with the Osm-file, though it still has a lot of room for improvement. This also led to us being able to test the system better.
For the coming week we wish to look more into optimizing and improving our current system, but also to look closer into the Heighcurve’s. Since we haven’t been able to get it running yet.
We have also decided to keep a running log during the week. And examine it properly at the end of the week.
Overall, we’re quite satisfied with our current progress, getting the map running etc., but we're also very driven and motivated to keep working and progress in the overall project.


Rendering:
The OsmModels were added, and filled out. They consist of Member, OsmElement, OsmNode, OsmRelation and OsmWay. Member creates a Member and has two methods called getElement and getRole, which are currently not being used.
OsmElement is an abstract class that gives every Element a fixed id.
It has a method that returns the id.
OsmNode is a class extending OsmElement that gives every node an id inherited from OsmElement, and a fixed latitude and longitude.
OsmRelation also extends OsmElement, and inherits its id from its superclass.
It also adds fixed members and tags. OsmRelations has four methods, getMembers and getTags return, tags and members. setMembers and setTags assigns members and tags.
The last class in OsmModels is OsmWay, and dictates how ways are rendered. It accepts an id from the super class OsmElements as all the other classes in OsmModels, and then a list of nodes and a HashMap of tags. OsmWay contains the method ‘Draw’, which draws ways.
OsmWays also controls how ways are drawn, and that they are scaled to match the curvature of the earth. Additionally if they are closed they are categorised as a polygon.

MapRenderer is the actual rendering class. It controls how and when different osm data is rendered onto the chosen map. It looks for tags when reading the parsed data, and determines how to handle it. It draws a background as a base when running the program. It handles untagged elements, so that elements that are not categorised are also drawn on the map.



Parsing:
FileParser
FileParser is the abstract super class of HcParser and OsmParser. This superclass is used for common parsing methods like getattribute, which is used in all of its sub classes. The getattribute method returns an attribute based of a line and a given key.

We have also decided to make all of our parser’s to read from the files as a getResourceAsStream, this makes the overall architecture more readable.

OsmParser: We’ve been working on getting the OsmParser to assign the proper attributes to each “element”. We have also added a new class called ParserResults, where each of the parsed nodes, ways and relations gets added to a list, which we used for testing.


HcParser (HeightCurve): For the coming week we wish to get the HC-Parser to function properly so that it can be rendered in our MapRenderer, since it is not able to at the moment.
We have also started to look more on how the HC-Parser should be able to check whether or not a point or a polygon is inside one another, which would help us very much later on, regarding rising sea levels and route finding


Parsing:
OsmParser:


HcParser:
Coordinate:
HeightCurve
HeightCurveData


Coordinate:
Coordinate is a class that consists of two parameters, latitude and longitude. This class is used to store these two coordinates and consists of two getter methods getLat() and getLon().

HeightCurve
The heightcurve class is not entirely finished yet, but already contains the essentials for a heightcurve. It doesn't contain any logic, drawing or submerging methods yet. A heightcurve consists of an id, a height, a list of coordinates for the curve, a list of children and a boolean submerged. The current methods of heightcurve is getter methods for each of its parameters.

HeightCurveData
HightCurveData is a class that includes all of the parsed height curve data from a .hc file, parsed through HcParser. This class consists of a min and max latitude, a min and max longitude, a heightcurve sea, which is the root of all the heightcurves, and at last a list of all heightcurves parsed in the HcParser.

Benchmarking:
We started preparing the foundation for benchmarking our system. Because the OSM files has a lot of data, performance will become important when rendering the map and parsing the data. To support future benchmarking we added a simple Timer class, which can measure execution time using System.nanoTime(). This will be used to measure the performance of different parts of the system.


Testing:
During this week we focused on ensuring that the basic functionality of the system works. Testing has therefore mainly been done through manual testing.
We also verified that the OsmParser correctly reads nodes, ways and relations from the OSM files. This was done by printing the number of parsed nodes and ways in the terminal.
We also tested the MapRenderer by rendering the parsed data and confirming that the map appears on the screen. This helped verify that the parsing results are mostly passed to the rendering system correctly.


