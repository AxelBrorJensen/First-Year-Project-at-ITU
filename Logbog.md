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

Overordnet:









Rendering:




Parsing:
OsmParser:


HcParser:
Coordinate:
HeightCurve
HeightCurveData




Benchmarking:




Testing:
Første ParserTest er lavet og tester en lille osm-fil. Den tester at ingen exceptions kastes, validerer resultatet ved 
at assertNotNull, tjekker at der er 2 nodes og en way, tjekker id på way, og tjekker tags. 